"""Épreuve du contrôle avant lancement (scripts/g2_preflight.py) sur un dépôt git construit dans un dossier temporaire : partant d'un
état où tout est vert, chaque cas fausse un seul point et vérifie qu'il passe au rouge (ou en avertissement). Aucun accès au vrai dépôt
ni à la machine (sondes remplacées). Usage : python -I scripts/test_g2_preflight.py. Python standard (unittest) et git.
"""
import importlib.util
import os
import pathlib
import subprocess
import tempfile
import time
import unittest

SPEC = importlib.util.spec_from_file_location("preflight", pathlib.Path(__file__).resolve().parent / "g2_preflight.py")
P = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(P)
for k in ("GIT_AUTHOR_NAME", "GIT_COMMITTER_NAME"):
    os.environ[k] = "test"
for k in ("GIT_AUTHOR_EMAIL", "GIT_COMMITTER_EMAIL"):
    os.environ[k] = "test@example.org"


def run(cwd, *args):
    subprocess.run(["git", *args], cwd=cwd, check=True, capture_output=True)


class PreflightTest(unittest.TestCase):

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        base = pathlib.Path(self.tmp.name)
        self.top, self.proj, self.local = base / "top", base / "top" / "proj", base / "local"
        for rel, text in {"modules/m/src/main/java/a/A.java": "class A {}", "modules/m/src/main/resources/r.txt": "r",
                          "models/cwm/cwm.ecore": "<cwm/>", "config/g2.json": "{}", "pom.xml": "<project/>",
                          "docs/crit.md": "Critères. Gelé le 08/11/2026.", "scripts/verdict.py": "print()"}.items():
            f = self.proj / rel
            f.parent.mkdir(parents=True, exist_ok=True)
            f.write_text(text, encoding="utf-8")
        (self.top / ".gitignore").write_text("target/\n", encoding="utf-8")
        run(self.top, "init", "-q")
        run(self.top, "add", "-A")
        run(self.top, "commit", "-q", "-m", "c1")
        run(self.top, "tag", "E1-final")
        self.sha = subprocess.run(["git", "rev-parse", "HEAD"], cwd=self.top, capture_output=True, text=True).stdout.strip()
        self.build()
        (self.local / "cwmk-e3" / "h2" / "S0").mkdir(parents=True)
        jdk = base / "jdk" / "bin"
        jdk.mkdir(parents=True)
        (jdk / ("java.exe" if os.name == "nt" else "java")).write_text("", encoding="utf-8")
        self.cfg = dict(code=self.sha, criteria=("docs/crit.md", self.sha, "Gelé le"), scripts=["scripts/verdict.py"], disk=5,
                        data=["cwmk-e3/h2/S0"])
        self.probes = {"verrou": (0, None, []), "ram": 8.0, "disque": 20.0, "local": self.local,
                       "env": {"JAVA_HOME": str(base / "jdk"), "G2_CP": str(self.proj / "modules/m/target/classes")}}

    def tearDown(self):
        self.tmp.cleanup()

    def build(self):
        """Classes et ressources « compilées », plus récentes que leurs sources."""
        later = time.time() + 5
        for src, out in (("src/main/java/a/A.java", "target/classes/a/A.class"), ("src/main/resources/r.txt", "target/classes/r.txt")):
            f = self.proj / "modules/m" / out
            f.parent.mkdir(parents=True, exist_ok=True)
            f.write_text("x", encoding="utf-8")
            os.utime(f, (later, later))

    def commit(self, rel, text=None):
        f = self.proj / rel
        if text is None:
            f.unlink()
        else:
            f.parent.mkdir(parents=True, exist_ok=True)
            f.write_text(text, encoding="utf-8")
        run(self.top, "add", "-A")
        run(self.top, "commit", "-q", "-m", f"modifie {rel}")

    def failing(self, ram_min=6.0):
        points = P.check(self.proj, "E3G2", self.cfg, self.probes, ram_min)
        return sorted(p["id"] for p in points if p["bloquant"] and not p["ok"]), points

    def test_all_green(self):
        self.assertEqual(self.failing()[0], [])

    def test_untracked_file_dirties_the_tree_but_results_do_not(self):
        (self.proj / "results").mkdir()
        (self.proj / "results" / "run.json").write_text("{}", encoding="utf-8")
        self.assertEqual(self.failing()[0], [])
        (self.proj / "brouillon.txt").write_text("x", encoding="utf-8")
        self.assertEqual(self.failing()[0], ["arbre_propre"])

    def test_code_change_since_freeze(self):
        self.commit("modules/m/src/main/java/a/B.java", "class B {}")
        self.build()
        (self.proj / "modules/m/target/classes/a/B.class").write_text("x", encoding="utf-8")
        later = time.time() + 5
        os.utime(self.proj / "modules/m/target/classes/a/B.class", (later, later))
        self.assertEqual(self.failing()[0], ["code_gele"])

    def test_cwm_metamodel_must_stay_as_in_e1(self):
        self.commit("models/cwm/cwm.ecore", "<cwm modifie='1'/>")
        self.assertEqual(self.failing()[0], ["code_gele", "cwm_intact"])

    def test_criteria_marker_and_freeze(self):
        self.commit("docs/crit.md", "Critères, non gelés.")
        self.assertEqual(self.failing()[0], ["criteres_geles"])

    def test_criteria_unchanged_but_without_the_freeze_mark(self):
        # Fichier identique au commit du gel, mais la marque attendue n'y est pas : le gel n'est pas écrit.
        self.cfg["criteria"] = ("docs/crit.md", self.sha, "Section 4 gelée le")
        self.assertEqual(self.failing()[0], ["criteres_geles"])

    def test_criteria_changed_after_freeze(self):
        self.commit("docs/crit.md", "Critères. Gelé le 08/11/2026. Ajout après le gel.")
        self.assertEqual(self.failing()[0], ["criteres_geles"])

    def test_verdict_script_missing_or_untracked(self):
        self.commit("scripts/verdict.py")
        self.assertEqual(self.failing()[0], ["scripts_verdict"])

    def test_untracked_verdict_script_is_not_enough(self):
        self.cfg["scripts"].append("scripts/nouveau.py")
        (self.proj / "scripts/nouveau.py").write_text("x", encoding="utf-8")
        self.assertEqual(self.failing()[0], ["arbre_propre", "scripts_verdict"])

    def test_source_newer_than_its_class(self):
        f = self.proj / "modules/m/src/main/java/a/A.java"
        later = time.time() + 60
        os.utime(f, (later, later))
        self.assertEqual(self.failing()[0], ["classes_a_jour"])

    def test_missing_resource_copy(self):
        (self.proj / "modules/m/target/classes/r.txt").unlink()
        self.assertEqual(self.failing()[0], ["classes_a_jour"])

    def test_missing_data(self):
        self.cfg["data"].append("cwmk-g2/h2/S2-g15")
        self.assertEqual(self.failing()[0], ["donnees"])

    def test_machine_not_free(self):
        self.probes["verrou"] = (1, {"par": "Solutions E4"}, [])
        self.assertEqual(self.failing()[0], ["machine_libre"])
        self.probes["verrou"] = (3, None, [4242])
        self.assertEqual(self.failing()[0], ["machine_libre"])

    def test_disk_and_ram_thresholds(self):
        self.probes["disque"], self.probes["ram"] = 4.9, 5.9
        self.assertEqual(self.failing()[0], ["disque", "ram"])

    def test_java_and_classpath(self):
        self.probes["env"]["G2_CP"] += os.pathsep + str(self.proj / "absent")
        self.assertEqual(self.failing()[0], ["java"])
        self.probes["env"] = {}
        self.assertEqual(self.failing()[0], ["java"])

    def test_inner_worktree_blocks_unless_ignored(self):
        run(self.top, "branch", "atelier")
        run(self.top, "worktree", "add", "-q", str(self.proj / "atelier"), "atelier")
        self.assertEqual(self.failing()[0], ["arbre_propre", "worktrees_internes"])
        with open(self.top / ".git" / "info" / "exclude", "a", encoding="utf-8") as f:
            f.write("/proj/atelier/\n")
        failing, points = self.failing()
        self.assertEqual(failing, [])
        self.assertIn("worktrees_internes_ignores", [p["id"] for p in points if not p["ok"] and not p["bloquant"]])

    def test_campaign_table_is_consistent(self):
        required = {"code", "criteria", "scripts", "disk", "data"}
        for name, cfg in P.CAMPAIGNS.items():
            self.assertTrue(required <= set(cfg) <= required | {"code_paths"}, name)
            self.assertEqual(cfg["code"] is None, name.endswith("-blanc"), name)
        self.assertIn("scripts/g2_verdict_e3g2.py", P.CAMPAIGNS["E3G2"]["scripts"])

    def test_inference_campaign_entry(self):
        cfg = P.CAMPAIGNS["E2G2v2-I"]
        self.assertEqual(cfg["code"], "ff49188")
        self.assertEqual(cfg["criteria"], ("docs/G2-criteres-inference.md", "3e56565", "Gelés le"))
        self.assertEqual(cfg["scripts"], ["scripts/g2_inference.py", "scripts/g2_bayes.py"])
        self.assertEqual(sorted(cfg["data"]), sorted([f"cwmk-g2/h2/S2-g{g}" for g in range(10, 15)]
                                                     + [f"cwmk-g2/data/S2-g{g}" for g in range(10, 15)]))
        for excluded in ("modules/audit", "modules/mutation", "modules/experiments-e4", "config/mutations-e4g2.json"):
            self.assertIn(f":(exclude){excluded}", cfg["code_paths"])
        for kept in ("modules", "models", "config", "pom.xml"):
            self.assertIn(kept, cfg["code_paths"])

    def test_h2b_campaign_entries(self):
        for name in ("E2G2v2-H2B", "E2G2v2-S0-H2B"):
            cfg = P.CAMPAIGNS[name]
            self.assertEqual(cfg["code"], "66cc550")
            self.assertEqual(cfg["criteria"], ("docs/G2-criteres-H2B.md", "7e9dd04", "Gelés le"))
            self.assertIn("results/G2/rapport-H2B/generer_h2b.py", cfg["scripts"])
        self.assertEqual(sorted(P.CAMPAIGNS["E2G2v2-H2B"]["data"]), sorted([f"cwmk-g2/h2/S2-g{g}" for g in range(10, 15)]
                                                                         + [f"cwmk-g2/data/S2-g{g}" for g in range(10, 15)]))
        self.assertEqual(P.CAMPAIGNS["E2G2v2-S0-H2B"]["data"], ["cwmk-e3/h2/S0-g0-w1"])

    def test_code_paths_exclusions(self):
        # Une modification d'un module exclu après le gel ne rougit pas code_gele ; celle d'un module retenu, si.
        self.commit("modules/audit/notes.txt", "audit d'E4G2")
        self.assertEqual(self.failing()[0], ["code_gele"])
        self.cfg["code_paths"] = ["modules", ":(exclude)modules/audit", "models", "config", "pom.xml"]
        self.assertEqual(self.failing()[0], [])
        self.commit("modules/m/notes.txt", "module retenu")
        self.assertEqual(self.failing()[0], ["code_gele"])


if __name__ == "__main__":
    unittest.main(verbosity=1)
