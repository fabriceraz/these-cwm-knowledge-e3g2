"""Épreuves du lanceur unique (scripts/lancer.py) : catalogue, comparateurs de sorties, explications.

Chaque comparateur qui déclare deux sorties équivalentes est mis en face de témoins altérés qu'il doit refuser.
Usage : python -I scripts/test_lancer.py ; Python standard.
"""
import importlib.util
import json
import os
import pathlib
import re
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
spec = importlib.util.spec_from_file_location("lancer", HERE / "lancer.py")
L = importlib.util.module_from_spec(spec)
spec.loader.exec_module(L)

HEAD = (b'<?xml version="1.0" encoding="UTF-8"?>\n<xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" '
        b'xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:o="urn:o" xmlns:m="urn:m">\n'
        b'  <o:Ontology name="cas">\n')
# Même modèle dans deux ordres : noms numérotés dans l'ordre d'itération, références par position, horodatage différent.
XMI_A = HEAD + b"""    <element xsi:type="o:AtomicClass" name="A"/>
    <element xsi:type="o:AtomicClass" name="B"/>
    <element xsi:type="o:Intersection" name="ce2-Intersection" operand="/0/@element.0 /0/@element.1"/>
    <element xsi:type="o:SubClassOf" name="ax3-SubClassOf" subClass="/0/@element.2" superClass="/0/@element.0"/>
    <element xsi:type="o:Restriction" name="ce4-Restriction">
      <facet name="facet5" facet="minInclusive"><value name="lit6" lexicalForm="0"/></facet>
    </element>
  </o:Ontology>
  <m:Trace name="trace1-R1" inputs="/0/@element.0" outputs="/0/@element.3" timestamp="2026-10-25T09:53:23+03:00"/>
</xmi:XMI>
"""
XMI_B = HEAD + b"""    <element xsi:type="o:Restriction" name="ce0-Restriction">
      <facet name="facet1" facet="minInclusive"><value name="lit2" lexicalForm="0"/></facet>
    </element>
    <element xsi:type="o:SubClassOf" name="ax1-SubClassOf" subClass="/0/@element.4" superClass="/0/@element.3"/>
    <element xsi:type="o:AtomicClass" name="B"/>
    <element xsi:type="o:AtomicClass" name="A"/>
    <element xsi:type="o:Intersection" name="ce9-Intersection" operand="/0/@element.2 /0/@element.3"/>
  </o:Ontology>
  <m:Trace name="trace1-R1" inputs="/0/@element.3" outputs="/0/@element.1" timestamp="2026-11-23T16:39:57+03:00"/>
</xmi:XMI>
"""


class Catalogue(unittest.TestCase):
    def test_every_file_of_the_catalogue_exists(self):
        missing = [str(f) for e in L.CATALOGUE.values() for f in L.files_of(e) if not f.exists()]
        self.assertEqual(missing, [])

    def test_level2_indices_point_to_runnable_steps(self):
        for key, (_, _, steps, n2) in L.CATALOGUE.items():
            for i in n2 or []:
                self.assertTrue(any(k in steps[i] for k in ("java", "py", "run")), key)

    def test_dependent_tests_are_played_after_their_launcher(self):
        for test, where in L.DEPENDENT_TESTS.items():
            entry = where.split()[0]
            played = [L.CATALOGUE[entry][2][i].get("py") for i in L.CATALOGUE[entry][3]]
            self.assertIn(test, played)

    def test_e4_launchers_carry_the_audit_option(self):
        step = L.CATALOGUE["e4.1"][2][0]
        self.assertIn("-De4.auditTraces=true", step["props"])
        self.assertIn("-Dg2.traces=true", L.CATALOGUE["g2-e4g2.e41"][2][0]["props"])


class Xmi(unittest.TestCase):
    def check(self, a, b):
        return L.compare_text("models/generated/x.xmi", a, b)[0]

    def test_same_model_in_another_order(self):
        self.assertEqual(self.check(XMI_A, XMI_B), "même modèle, éléments dans un autre ordre")

    def test_altered_models_are_refused(self):
        altered = {
            "référence": XMI_B.replace(b'superClass="/0/@element.3"', b'superClass="/0/@element.2"'),
            "nom": XMI_B.replace(b'name="A"', b'name="C"'),
            "axiome retiré": XMI_B.replace(b'    <element xsi:type="o:SubClassOf" name="ax1-SubClassOf" subClass="/0/@element.4" '
                                           b'superClass="/0/@element.3"/>\n', b''),
            "facette": XMI_B.replace(b'facet="minInclusive"', b'facet="maxInclusive"'),
            "littéral": XMI_B.replace(b'lexicalForm="0"', b'lexicalForm="1"'),
            "trace": XMI_B.replace(b'outputs="/0/@element.1"', b'outputs="/0/@element.4"'),
        }
        for what, bad in altered.items():
            self.assertNotEqual(bad, XMI_B, what)
            self.assertEqual(self.check(XMI_A, bad), "diffère", what)


class Texts(unittest.TestCase):
    def test_csv_timing_columns_are_ignored_and_only_them(self):
        a = b"form,k,hermitMs,sqlMs\ni,1,451.2,783.1\nii,2,65.2,561.0\n"
        b = b"form,k,hermitMs,sqlMs\ni,1,1010.9,812.0\nii,2,172.1,886.6\n"
        self.assertEqual(L.compare_text("results/x.csv", a, b)[0], "identique hors temps mesurés")
        self.assertEqual(L.compare_text("results/x.csv", a, b.replace(b"ii,2", b"ii,3"))[0], "diffère")

    def test_commit_line_and_line_order(self):
        self.assertEqual(L.compare_text("r.md", b"x\nau commit `bd88020`\n", b"x\nau commit `9f9d3c0`\n")[0],
                         "diffère par le numéro de commit seulement")
        self.assertEqual(L.compare_text("r.csv", b"h\n1\n2\n", b"h\n2\n1\n")[0], "mêmes lignes dans un autre ordre")
        self.assertEqual(L.compare_text("r.csv", b"h\n1\n2\n", b"h\n2\n3\n")[0], "diffère")


class Json(unittest.TestCase):
    def verdict(self, a, b):
        return L.compare_json(json.dumps(a).encode(), json.dumps(b).encode())

    def test_environment_and_timing_are_kept_apart_from_content(self):
        a = {"metadata": {"gitWorkingTreeModified": False, "configuration": {"h2File": "C:/a"}},
             "consistencyByReasoner": {"0": [75, 37059047600, 1004683200]}, "summary": {"Q5governanceShare": 0.08, "n": 3}}
        b = {"metadata": {"gitWorkingTreeModified": True, "configuration": {"h2File": "C:/b"}},
             "consistencyByReasoner": {"0": [75, 41000000000, 990000000]}, "summary": {"Q5governanceShare": 0.09, "n": 3}}
        v, parts = self.verdict(a, b)
        self.assertEqual(v, "identique hors environnement et temps")
        self.assertEqual(parts["contenu"], [])
        b["consistencyByReasoner"]["0"][0] = 76  # le nombre d'appels est du contenu
        self.assertEqual(self.verdict(a, b)[0], "diffère")
        b["consistencyByReasoner"]["0"][0], b["summary"]["n"] = 75, 4
        self.assertEqual(self.verdict(a, b)[1]["contenu"], ["/summary/n"])

    def test_input_fingerprints_only(self):
        v, _ = self.verdict({"entrees": {"DEVIATIONS-G2.md": "aa"}, "x": 1}, {"entrees": {"DEVIATIONS-G2.md": "bb"}, "x": 1})
        self.assertEqual(v, "sorties identiques, empreintes d'entrée changées")
        v, _ = self.verdict({"entrees": {"D.md": "aa"}, "x": 1}, {"entrees": {"D.md": "bb"}, "x": 2})
        self.assertEqual(v, "diffère")


class Explanations(unittest.TestCase):
    def test_every_explanation_cites_a_reference(self):
        for _, _, text in L.EXPLANATIONS + L.STEP_EXPLANATIONS:
            self.assertRegex(text, r"\b([0-9a-f]{7}|D[0-9-]+\d|E4-final)\b", text)

    def test_explanation_requires_all_content_paths_to_match(self):
        pattern = next(p for f, p, _ in L.EXPLANATIONS if "E1\\.9" in f)
        self.assertRegex("/reasonerReplays[0]/roundTripHermit", pattern)
        self.assertNotRegex("/properties/P1/holds", pattern)


def gitignore_regex(pattern):
    """Motif de sparse-checkout (syntaxe gitignore, ancré) en expression régulière : « ** » tout, « * » sans barre oblique."""
    out = re.escape(pattern).replace(r"\*\*", "\0").replace(r"\*", "[^/]*").replace("\0", ".*")
    return re.compile(out + "$")


class Versions(unittest.TestCase):
    STEPS_WITHOUT_OUTPUT = lambda self, s: "note" in s or s.get("py") in L.DEPENDENT_TESTS

    def test_the_four_campaigns_and_the_original_e4_have_witnesses(self):
        wanted = {k for k, v in L.CATALOGUE.items() if v[0] in ("E1", "E2G2v2", "E3G2", "E4G2")} | {"e4.1", "e4.2", "e4.3", "e4.4"}
        self.assertEqual(wanted - set(L.TEMOINS), set())

    def test_one_witness_per_step_and_none_only_without_output(self):
        for key, ws in L.TEMOINS.items():
            steps = L.CATALOGUE[key][2]
            self.assertEqual(len(ws), len(steps), key)
            for s, w in zip(steps, ws):
                self.assertEqual(w is None, self.STEPS_WITHOUT_OUTPUT(s), f"{key} {L.step_label(s)}")

    def test_witnesses_are_committed(self):
        files = [p for ws in L.TEMOINS.values() for w in ws if w for p in ([w] if isinstance(w, str) else w)]
        blobs = L.head_blobs([p for p in files if not p.endswith("/")])
        self.assertEqual([p for p, b in blobs.items() if b is None], [])
        self.assertEqual([p for p in files if p.endswith("/") and not L.head_listing(p)], [])

    def test_e1_steps_are_frozen_at_the_e1_results_commit(self):
        # CLAUDE.md : « résultats au commit b5bdc08 » ; l'étiquette E1-final est posée sur d76337a, qui n'ajoute que des documents.
        for key, ws in L.TEMOINS.items():
            if L.CATALOGUE[key][0] == "E1" and key != "e1.rapport":
                for w in ws:
                    self.assertEqual(L.witness_info(w)["version"], "b5bdc08", key)

    def test_recorded_commit(self):
        rc = L.recorded_commit
        self.assertEqual(rc("a.json", b'{"metadata": {"gitCommit": "b5bdc0876", "gitWorkingTreeModified": true}}'), ("b5bdc0876", True))
        self.assertEqual(rc("m.json", b'{"commit": "efde2f8", "arbre": []}'), ("efde2f8", False))
        self.assertEqual(rc("m.json", b'{"commit": "a4fa78b", "arbre": "?? scripts/x.py"}'), ("a4fa78b", True))
        self.assertEqual(rc("m.json", b'{"commit": "ffffff", "arbre": false}'), (None, None))  # six chiffres : pas un commit
        self.assertEqual(rc("m.json", b'{"commit_des_sorties": "b5bdc08"}'), (None, None))
        self.assertEqual(rc("r.md", b"# Inventaire\n- Commit : `b5bdc08`\n"), ("b5bdc08", None))
        # La liste des commits des sorties lues n'est pas le commit du générateur.
        self.assertEqual(rc("r.md", b"Commit de chaque sortie : E1.1 `b5bdc08` ; E1.2 `b5bdc08`.\n"), (None, None))

    def test_two_versions_give_no_frozen_version(self):
        info = L.witness_info(["results/G2/E4G2-mutations-partie1.json", "results/G2/E4G2-mutations-partie2.json"])
        self.assertEqual(sorted(info["versions"]), ["88199cc", "edd6ffb"])
        self.assertIsNone(info["version"])

    def test_campaign_steps_are_dated_but_not_replayed(self):
        groups, skipped = L.frozen_plan([("g2-e4g2.mutations", 1), ("g2-e4g2.e41", 2), ("e1.7", 0), ("g2-e3g2", 4)])
        self.assertEqual([s.get("version") for s in skipped], ["88199cc", None])
        self.assertIn("dossiers des campagnes", skipped[0]["raison"])
        self.assertIn("épreuve", skipped[1]["raison"])
        self.assertEqual([full[:7] for full in groups], ["b5bdc08", "efde2f8"])  # E1.7, et le générateur du rapport d'E3G2

    def test_a_light_worktree_is_only_for_level_2(self):
        self.assertTrue(L.is_light([("e1.7", 0, None), ("g2-e4g2.e41", 0, None)]))
        self.assertFalse(L.is_light([("e1.7", 0, None), ("g2-e3g2", 4, None)]))  # un générateur lit les sorties de results/

    def test_a_stopped_step_is_not_a_success(self):
        ok = {"statut": "ok"}
        self.assertEqual(L.group_status([ok, ok]), "joué")
        for bad in ([ok, {"statut": "arrêté"}], [ok, {"statut": "non joué"}], [{"statut": "échec"}], []):
            self.assertEqual(L.group_status(bad), "partiel")
        good = {"versions": [{"statut": "joué", "comparaison": [], "ouladModifies": []}], "nonFigees": []}
        self.assertTrue(L.frozen_ok(good))
        for change in ({"statut": "partiel"}, {"statut": "non joué : espace disque insuffisant"}, {"ouladModifies": ["vle.csv"]},
                       {"comparaison": [{"verdict": "diffère", "explication": None}]}):
            self.assertFalse(L.frozen_ok({"versions": [{**good["versions"][0], **change}], "nonFigees": []}), change)
        self.assertFalse(L.frozen_ok({"versions": [], "nonFigees": []}))

    def test_merged_reports_keep_the_last_play_and_name_the_incomplete_ones(self):
        step = lambda e, st, **k: {"entree": e, "etape": e.upper(), "statut": st, **k}
        rep = lambda steps, files: {"versions": [{"version": "b5bdc08", "etiquettes": [], "statut": "joué", "etapes": steps,
                                                  "comparaison": [{"fichier": f, "verdict": v} for f, v in files]}], "nonFigees": []}
        first = rep([step("e1.1", "ok"), step("e1.2", "arrêté", fin="0.23 Go libres")], [("a", "diffère")])
        second = rep([step("e1.1", "ok"), step("e1.2", "ok")], [("a", "identique"), ("b", "identique")])
        versions, _, incomplete = L.merge_frozen([("r1", first), ("r2", second)])
        v = versions["b5bdc08"]
        self.assertEqual(L.group_status(list(v["steps"].values())), "joué")
        self.assertEqual({k: c["verdict"] for k, c in v["files"].items()}, {"a": "identique", "b": "identique"})
        # Le premier rapport disait « joué » : il est nommé incomplet quand même, et sa sortie qui différait est nommée aussi.
        self.assertEqual([(x["rapport"], x["reussies"], x["etapes"]) for x in incomplete], [("r1", 1, 2), ("r1", 1, 2)])
        self.assertIn("identiques au jeu suivant : a", incomplete[1]["cause"])
        # Un jeu suivant qui ne joue pas une étape n'efface pas son résultat ; un échec, si.
        for st, want in (("non joué", "joué"), ("échec", "partiel")):
            versions, _, _ = L.merge_frozen([("r2", second), ("r3", rep([step("e1.2", st)], []))])
            self.assertEqual(L.group_status(list(versions["b5bdc08"]["steps"].values())), want)

    def test_a_version_dropped_by_a_corrected_witness_is_named(self):
        rep = lambda v, verdict: {"versions": [{"version": v, "etiquettes": [], "statut": "joué", "comparaison":
                                                [{"fichier": "a", "verdict": verdict}],
                                                "etapes": [{"entree": "e1.rapport", "etape": "g", "statut": "ok"}]}], "nonFigees": []}
        versions, _, incomplete = L.merge_frozen([("r1", rep("65da548", "diffère")), ("r2", rep("d76337a", "identique"))])
        self.assertEqual(list(versions), ["d76337a"])
        self.assertIn("1 sorties y différaient", incomplete[0]["cause"])

    def test_witness_without_commit_changes_at_every_run(self):
        # Le témoin du rapport d'E1 est daté comme les autres sorties de la même exécution (chiffres.tex), au gel d'E1.
        infos = [L.witness_info(w) for w in L.TEMOINS["e1.rapport"][:2]]
        self.assertEqual([i["version"] for i in infos], ["d76337a", "d76337a"])
        self.assertEqual(infos[1]["sources"], ["versé"])

    def test_manifest_fingerprints_are_admitted_only_for_dated_outputs(self):
        def verdict(paths, target):
            comp = [{"fichier": "m.json", "verdict": "diffère", "detail": {"contenu": paths}}]
            comp += [{"fichier": "s.json", "verdict": target, "detail": ""}] if target else []
            return L.settle_manifests(comp)[0]["verdict"]
        dated = "identique hors environnement et temps"
        self.assertEqual(verdict(["/sorties/s.json"], dated), L.DATED)
        for paths, target in ((["/sorties/s.json"], "diffère"), (["/sorties/s.json"], "identique"), (["/sorties/s.json"], None),
                              (["/sorties/s.json", "/macros"], dated), (["/entrees/s.json"], dated), ([], dated)):
            self.assertEqual(verdict(paths, target), "diffère", (paths, target))

    def test_a_full_disk_stops_the_step(self):
        code, _, _, stopped, _ = L.run_process([sys.executable, "-c", "import time; time.sleep(60)"], L.ROOT, dict(os.environ), 1 << 60)
        self.assertIsNotNone(stopped)
        self.assertNotEqual(code, 0)

    def test_level2_steps_group_by_version(self):
        groups, skipped = L.frozen_plan(L.frozen_selection(["e1.*", "g2-e3g2-run", "g2-e2g2v2-run", "g2-e4g2.e41", "e4.1"]))
        sizes = {full[:7]: len(items) for full, items in groups.items()}
        self.assertEqual(sizes, {"b5bdc08": 10, "ed67ec6": 1, "66cc550": 1, "ff49188": 1, "13aab65": 1})
        self.assertEqual(len(skipped), 1)

    def test_explanations_of_code_changes_do_not_cover_a_frozen_version(self):
        old = json.dumps({"knowledgeEcoreSha256": "aa"}).encode()
        new = json.dumps({"knowledgeEcoreSha256": "bb"}).encode()
        self.assertIsNotNone(L.classify("results/E1.1-conservativite.json", old, new)["explication"])
        self.assertIsNone(L.classify("results/E1.1-conservativite.json", old, new, L.FROZEN_EXPLANATIONS)["explication"])

    def test_light_worktree_keeps_the_inputs_of_e3run(self):
        regexes = [gitignore_regex(p) for p in L.FIGEES_EXCLUES]
        for kept in L.FIGEES_ENTREES_RUN + ["results/E1.1-conservativite.json", "config/gouvernance-e3.json"]:
            self.assertFalse(any(r.match(kept) for r in regexes), kept)
        for dropped in ["results/G2/E3G2/M4/S0-M4-g0.json", "results/E3/E3.3/x.json", "results/E2/E2.4/y.csv"]:
            self.assertTrue(any(r.match(dropped) for r in regexes), dropped)

    def test_written_files_skip_build_and_git(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            for rel in ("target/a.class", ".git/HEAD", "modules/m/target/b.class", "results/E1.1.json", "old.txt"):
                (root / rel).parent.mkdir(parents=True, exist_ok=True)
                (root / rel).write_text("x")
            os.utime(root / "old.txt", (1, 1))
            self.assertEqual([p.relative_to(root).as_posix() for p in L.written_since(root, 1000)], ["results/E1.1.json"])

    def test_campaign_folders_and_the_repository_are_refused(self):
        with self.assertRaises(SystemExit):
            L.check_dirs((L.REAL_LOCAL / "cwmk-g2" / "x").resolve(), pathlib.Path(tempfile.gettempdir()).resolve())
        with self.assertRaises(SystemExit):
            L.check_dirs(pathlib.Path(tempfile.gettempdir()).resolve(), (L.ROOT / "figees").resolve())

    def test_disk_need_follows_the_heaviest_step(self):
        e1 = L.frozen_need(L.CATALOGUE["e1.1"][2])
        s0 = L.frozen_need(L.CATALOGUE["g2-e3g2-run"][2])
        s2 = L.frozen_need(L.CATALOGUE["g2-e2g2v2-run"][2])
        self.assertLess(e1, s2)
        self.assertLess(s0, s2)
        # E1.2 construit la base d'OULAD : plus de 4 Go passagers.
        self.assertGreater(L.frozen_need(L.CATALOGUE["e1.2"][2]), 4 * L.GO)
        self.assertAlmostEqual(s2, L.BESOIN["arbre"] + L.BESOIN["S2"] + L.BESOIN["marge"])


# Exécuté à la place d'un script : ses arguments sont analysés par son propre argparse, puis le processus s'arrête, code 77, avant que le
# corps du script ne tourne.
PROBE = """
import argparse, os, runpy, sys
parse = argparse.ArgumentParser.parse_args
def stop(self, args=None, namespace=None):
    parse(self, args, namespace)
    os._exit(77)
argparse.ArgumentParser.parse_args = stop
sys.path.insert(0, os.path.dirname(os.path.abspath(sys.argv[1])))
sys.argv = sys.argv[1:]
runpy.run_path(sys.argv[0], run_name="__main__")
"""


def catalogue_scripts():
    """Scripts des quatre campagnes. Ceux d'E4 d'origine (e4.1 à e4.4) ne s'importent plus tous sur la version courante (le rejoueur a
    changé, b1e8227) : ils ne sont pas sondés."""
    for key in (k for k in L.TEMOINS if L.CATALOGUE[k][0] in ("E1", "E2G2v2", "E3G2", "E4G2")):
        for i, s in enumerate(L.CATALOGUE[key][2]):
            if "py" in s:
                yield key, i, s, L.script_path(s).read_text(encoding="utf-8")


def probe(step, args):
    with tempfile.TemporaryDirectory() as d:
        f = pathlib.Path(d) / "sonde.py"
        f.write_text(PROBE, encoding="utf-8")
        env = {**os.environ, "LOCALAPPDATA": d, "PYTHONDONTWRITEBYTECODE": "1"}
        return subprocess.run([sys.executable, str(f), str(L.script_path(step)), *args], cwd=L.ROOT, env=env, capture_output=True,
                              text=True, encoding="utf-8", errors="replace", timeout=120, stdin=subprocess.DEVNULL)


def mandatory(source, name):
    """Nombre d'arguments « <…> » obligatoires que donne la ligne d'usage d'un script sans argparse."""
    m = re.search(r"python -I scripts/" + re.escape(name) + r"([^\n;.,]*(?:\.(?=json|xmi|txt)[^\n;,]*)?)", source)
    text = m.group(1) if m else ""
    while re.search(r"\[[^\[\]]*\]", text):
        text = re.sub(r"\[[^\[\]]*\]", "", text)
    return len(re.findall(r"<[^<>]+>(?:[=:]<[^<>]+>)*", text))


class Arguments(unittest.TestCase):
    def test_argparse_scripts_accept_the_arguments_of_the_catalogue(self):
        played = 0
        for key, i, s, src in catalogue_scripts():
            if "add_argument(" in src:
                p = probe(s, L.expand_args(s["args"], L.ROOT, dict(os.environ)))
                self.assertEqual(p.returncode, 77, f"{key}[{i}] {s['py']} : {p.stderr[-300:]}")
                played += 1
        self.assertGreater(played, 15)

    def test_the_probe_refuses_missing_arguments(self):
        for script in ("scripts/g2_e46_exercice.py", "scripts/g2_q4v.py", "scripts/g2_campagne.py", "scripts/g2_e4_audit.py"):
            self.assertEqual(probe(L.PY(script), []).returncode, 2, script)

    def test_modes_and_positional_arguments_of_the_other_scripts(self):
        modes = 0
        for key, i, s, src in catalogue_scripts():
            if "add_argument(" in src:
                continue
            m = re.search(r"argv\[1\] not in \(([^)]*)\)", src)
            if m:
                modes += 1
                self.assertTrue(s["args"] and f'"{s["args"][0]}"' in m.group(1), f"{key}[{i}] {s['py']} {s['args']}")
            elif "sys.argv" in src:
                name = pathlib.PurePosixPath(s["py"]).name
                optional_root = re.search(r"if len\((?:sys\.)?argv\) > 1|if args else|sys\.argv\[1:\]\] or", src)
                if not optional_root:
                    self.assertGreaterEqual(len(s["args"]), mandatory(src, name), f"{key}[{i}] {s['py']} {s['args']}")
        self.assertGreaterEqual(modes, 5)

    def test_usage_lines_count_mandatory_arguments(self):
        self.assertEqual(mandatory("Usage : python -I scripts/a.py <x> <y> [config.json]\n", "a.py"), 2)
        self.assertEqual(mandatory("Usage : python -I scripts/a.py <racine> [--journal <j.txt>] [--p <c>]\n", "a.py"), 1)
        self.assertEqual(mandatory("Usage : python -I scripts/a.py [<racine>]\n", "a.py"), 0)
        self.assertEqual(mandatory("Usage : python -I scripts/a.py <s.json> <groupe>=<motif glob> [...] ; un motif\n", "a.py"), 2)

    def test_campaign_scripts_get_the_lock_they_ask_for(self):
        for key, i, s, src in catalogue_scripts():
            where = f"{key}[{i}] {s['py']}"
            if "verrou.take(" in src:
                self.assertEqual(s["lock"], "self", where)
            elif "{par}" in s["args"]:
                self.assertEqual(s["lock"], "held", where)
            if s["py"].endswith(("g2_e44_mutations.py", "g2_s8.py")) and ("2" in s["args"] or "lancer" in s["args"]):
                self.assertEqual(s["jvm"], 2, where)

    def test_scripts_that_read_a_classpath_receive_it(self):
        env = L.step_env(type("A", (), {"java_home": "J", "mvn": "M"})(), "CP")
        self.assertEqual((env["JAVA_HOME"], env["G2_CP"], env["E4_CP"]), ("J", "CP", "CP"))
        for script, wanted in (("scripts/g2_campagne.py", True), ("scripts/g2_e4_audit.py", True), ("scripts/g2_q4v.py", False)):
            self.assertEqual(L.needs_classpath(L.PY(script)), wanted, script)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    unittest.main()
