"""Épreuve de scripts/g2_nr.py (non-régression croisée, porte P2 de la charte d'orchestration).

Tout est construit dans un répertoire temporaire déclaré comme %LOCALAPPDATA% : aucun référentiel de campagne n'est lu, aucune JVM n'est
lancée (le lancement est éprouvé avec un faux processus Java et un faux outil de verrou). Le test échoue si la lecture des décisions
compte les enfants des objets racines dans la numérotation « /i », désigne la politique par sa position, oublie les valeurs par défaut
qu'EMF n'écrit pas, range la stabilité ou un verdict ajouté parmi les écarts essentiels (ou l'inverse pour la politique), prend pour
« ordre seulement » un changement de valeur ou ignore une ligne en plus, donne « identique » malgré un écart JSON, accepte un run absent,
compare ou lance sans le verrou voulu, ne compresse pas le référentiel d'un run lancé, réemploie une étiquette, ou altère l'ensemble
standard.
Usage : python -I scripts/test_g2_nr.py [<chemin d'une version de g2_nr.py>]. Python standard (unittest).
"""
import gzip
import hashlib
import importlib.util
import json
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile
import unittest
from unittest import mock

HERE = pathlib.Path(__file__).resolve().parent
SCRIPT = pathlib.Path(sys.argv.pop(1)).resolve() if len(sys.argv) > 1 and sys.argv[1].endswith(".py") else HERE / "g2_nr.py"
TMP = pathlib.Path(tempfile.mkdtemp(prefix="test-g2-nr-"))
os.environ["LOCALAPPDATA"] = str(TMP)  # avant le chargement : g2_compresser fixe son répertoire à l'import


def _load():
    spec = importlib.util.spec_from_file_location("g2_nr_teste", SCRIPT)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


M = _load()
WORK = TMP / "cwmk-g2"
HOLDER = "atelier-e3"
HEAD = ('<?xml version="1.0" encoding="UTF-8"?>\n<xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" '
        'xmlns:reinjection="urn:reinjection">')
BASE = [
    {"name": "dec-s2-1-1@1", "cycle": "1", "policy": "theta2", "status": "rejected", "reason": "domainConflict", "stability": "0",
     "testV1e": "true", "candidateCount": "3", "justification": "/0 /1"},
    {"name": "dec-s2-1-1@2", "cycle": "2", "policy": "theta2", "status": "confirmed", "entryLevel": "metadata", "quality": "0.81",
     "stability": "2", "testV1": "true", "testV2": "true"},
    {"name": "dec-s6a-1-3@2", "cycle": "2", "policy": "theta-assertion", "status": "quarantined", "reason": "dataConflict",
     "entryLevel": "abox"},
    {"name": "dec-x@3", "cycle": "3", "policy": "theta-late"},
]


def vary(name, **changes):
    out = []
    for d in BASE:
        d = dict(d)
        if d["name"] == name:
            for k, v in changes.items():
                if v is None:
                    d.pop(k, None)
                else:
                    d[k] = v
        out.append(d)
    return out


def build(decisions=None, extra_front=0, governance=None):
    """Référentiel construit : une décision de gouvernance à deux enfants, des objets en tête (pour décaler les positions), deux
    politiques, les décisions, puis une politique placée après les décisions qui la citent."""
    decisions = BASE if decisions is None else decisions
    roots = [("GovernanceDecision", governance or {"name": "gd-1", "cycle": "1", "selected": "/0 /1"}, ["s1a", "s6a"])]
    roots += [("Note", {"name": f"note-{i}"}, []) for i in range(extra_front)]
    roots += [("ReinjectionPolicy", {"name": "theta2"}, []), ("ReinjectionPolicy", {"name": "theta-assertion"}, [])]
    roots += [("ReinjectionDecision", d, []) for d in decisions]
    roots.append(("ReinjectionPolicy", {"name": "theta-late"}, []))
    index = {a["name"]: i for i, (_, a, _) in enumerate(roots)}
    lines = [HEAD]
    for kind, a, children in roots:
        a = {k: (f"/{index[v]}" if k == "policy" else v) for k, v in a.items()}
        attrs = " ".join(f'{k}="{v}"' for k, v in a.items())
        if children:
            lines.append(f"  <reinjection:{kind} {attrs}>")
            lines += [f'    <strategies name="{c}"/>' for c in children]
            lines.append(f"  </reinjection:{kind}>")
        else:
            lines.append(f"  <reinjection:{kind} {attrs}/>")
    lines.append("</xmi:XMI>")
    return "\n".join(lines) + "\n"


def run_json(sha, q5=412, seconds=1.5, commit="ff49188" + "0" * 33):
    return {"metadata": {"gitCommit": commit, "gitWorkingTreeModified": False, "configuration": {"referentielSha256": sha}},
            "cycles": [{"cycle": 1, "Q1": {"consistent": True}, "size": 10, "seconds": seconds}], "summary": {"Q5": q5}}


def write_xmi(path, text, compressed=False):
    path.parent.mkdir(parents=True, exist_ok=True)
    data = text.encode("utf-8")
    if compressed:
        with open(path.with_name(path.name + ".gz"), "wb") as raw, gzip.GzipFile(filename="", mode="wb", fileobj=raw, mtime=0) as f:
            f.write(data)
    else:
        path.write_bytes(data)
    return hashlib.sha256(data).hexdigest()


def write_set(spec, runs, compressed=False, **json_changes):
    """Un jeu nommé par étiquette ou par « dossier|préfixe » : pour chaque run, son référentiel et sa sortie JSON."""
    folder, prefix = M.jeu(spec)
    for r, text in runs.items():
        nom = M.STANDARD[r]["nom"]
        sha = write_xmi(WORK / f"{prefix}-{r}" / f"{nom}.xmi", text, compressed)
        (folder / r).mkdir(parents=True, exist_ok=True)
        (folder / r / f"{nom}.json").write_text(json.dumps(run_json(sha, **json_changes)), encoding="utf-8")


def fake_tool(state):
    tool = TMP / f"verrou-{abs(hash(json.dumps(state, sort_keys=True)))}.py"
    tool.write_text(f"import json\nprint(json.dumps({state!r}))\n", encoding="utf-8")
    return tool


FREE = {"etat": "libre", "verrou": None}
CAMPAIGN = {"etat": "tenu", "verrou": {"par": "orchestrateur", "phase": "campagne", "jvm": 3, "pid": 1}}


def slot(holder=HOLDER, phase="creneau", jvm=3):
    return {"etat": "tenu", "verrou": {"par": holder, "phase": phase, "jvm": jvm, "pid": None}}


def cli(*args):
    p = subprocess.run([sys.executable, "-I", str(SCRIPT), *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                       errors="replace", env=dict(os.environ, LOCALAPPDATA=str(TMP)))
    return p.returncode, p.stdout + p.stderr


class Base(unittest.TestCase):
    def setUp(self):
        shutil.rmtree(TMP / "cwmk-g2", ignore_errors=True)
        WORK.mkdir(parents=True)
        self.xmi = WORK / "x" / "a.xmi"

    def decisions(self, text, compressed=False):
        write_xmi(self.xmi, text, compressed)
        return M.decisions(self.xmi)


class DecisionsTest(Base):
    def test_defaults_policy_by_name_and_root_numbering(self):
        d = self.decisions(build())
        self.assertEqual(len(d), 4)
        self.assertEqual(d["dec-x@3"]["status"], "tentative")
        self.assertEqual(d["dec-x@3"]["reason"], "accepted")
        self.assertEqual(d["dec-x@3"]["entryLevel"], "tbox")
        self.assertIsNone(d["dec-x@3"]["quality"])
        # « /i » numérote les objets racines seulement (les deux enfants de gd-1 ne comptent pas) ; politique citée avant sa définition
        self.assertEqual(d["dec-s2-1-1@1"]["policy"], "theta2")
        self.assertEqual(d["dec-s6a-1-3@2"]["policy"], "theta-assertion")
        self.assertEqual(d["dec-x@3"]["policy"], "theta-late")
        self.assertEqual(d["dec-s2-1-1@1"]["justification"], 2)
        self.assertEqual(d["dec-s2-1-1@1"]["candidateCount"], "3")
        self.assertEqual(d["dec-s2-1-1@2"]["testV2"], "true")

    def test_compressed_reads_the_same(self):
        self.assertEqual(self.decisions(build()), self.decisions(build(), compressed=True))

    def test_shifted_positions_are_not_a_policy_change(self):
        r = M.compare_decisions(self.decisions(build()), self.decisions(build(extra_front=3)))
        self.assertTrue(r["identiques"], r)

    def test_explicit_default_equals_implicit_default(self):
        explicit = vary("dec-x@3", status="tentative", reason="accepted", entryLevel="tbox")
        r = M.compare_decisions(self.decisions(build()), self.decisions(build(explicit)))
        self.assertTrue(r["identiques"], r)


class CompareDecisionsTest(Base):
    def compare(self, replay):
        return M.compare_decisions(self.decisions(build()), self.decisions(build(replay)))

    def test_missing_and_extra(self):
        r = self.compare([d for d in BASE if d["name"] != "dec-x@3"] + [dict(BASE[3], name="dec-y@3")])
        self.assertFalse(r["essentielsIdentiques"])
        self.assertEqual((r["nombreAbsentes"], r["nombreEnPlus"]), (1, 1))
        self.assertEqual((r["absentes"], r["enPlus"]), (["dec-x@3"], ["dec-y@3"]))

    def test_each_essential_field(self):
        for field, value in [("status", "rejected"), ("reason", "expired"), ("entryLevel", "metadata"), ("quality", "0.8"),
                             ("policy", "theta2")]:
            with self.subTest(field=field):
                r = self.compare(vary("dec-s6a-1-3@2", **{field: value}))
                self.assertFalse(r["essentielsIdentiques"])
                self.assertEqual(r["ecartsEssentiels"], {field: 1})
                self.assertEqual(r["exemples"][0]["decision"], "dec-s6a-1-3@2")

    def test_stability_is_reported_apart(self):
        r = self.compare(vary("dec-s2-1-1@1", stability="1"))
        self.assertTrue(r["essentielsIdentiques"])
        self.assertFalse(r["identiques"])
        self.assertEqual(r["ecartsDeStabilite"], {"domainConflict 0->1": 1})
        self.assertEqual(r["ecartsEssentiels"], {})

    def test_verdicts_added_versus_changed(self):
        r = self.compare(vary("dec-s2-1-1@1", testV1e="false", testV3="true"))
        self.assertTrue(r["essentielsIdentiques"])
        self.assertEqual(r["verdictsAjoutes"], {"testV3": 1})
        self.assertEqual(r["verdictsModifies"], {"testV1e": 1})
        r = self.compare(vary("dec-s2-1-1@2", testV2=None))
        self.assertEqual((r["verdictsAjoutes"], r["verdictsModifies"]), ({}, {"testV2": 1}))

    def test_candidates_and_justification(self):
        r = self.compare(vary("dec-s2-1-1@1", candidateCount="4", justification="/0 /1 /2"))
        self.assertTrue(r["essentielsIdentiques"])
        self.assertFalse(r["identiques"])
        self.assertEqual(r["autresEcarts"], {"candidateCount": 1, "justification": 1})


class CompareBytesTest(Base):
    def pair(self, a, b, compressed=False):
        x, y = WORK / "x" / "a.xmi", WORK / "y" / "b.xmi"
        write_xmi(x, a)
        write_xmi(y, b, compressed)
        return M.compare_bytes(x, y)

    def test_identical_even_if_compressed(self):
        self.assertTrue(self.pair(build(), build(), compressed=True)["identiquesALOctet"])

    def test_order_only(self):
        r = self.pair(build(), build(governance={"name": "gd-1", "cycle": "1", "selected": "/1 /0"}))
        self.assertFalse(r["identiquesALOctet"])
        self.assertEqual((r["ordreSeulement"], r["autresLignes"]), (1, 0))
        self.assertEqual(r["attributsDOrdreVariable"], {"selected": 1})

    def test_changed_value_is_not_order(self):
        r = self.pair(build(), build(governance={"name": "gd-1", "cycle": "1", "selected": "/0 /2"}))
        self.assertEqual((r["ordreSeulement"], r["autresLignes"]), (0, 1))

    def test_renamed_attribute_is_not_order(self):
        r = self.pair(build(), build(governance={"name": "gd-1", "cycle": "1", "rejected": "/1 /0"}))
        self.assertEqual((r["ordreSeulement"], r["autresLignes"]), (0, 1))

    def test_extra_line_counts(self):
        a = build()
        r = self.pair(a, a + "<!-- fin -->\n")
        self.assertFalse(r["identiquesALOctet"])
        self.assertEqual(r["autresLignes"], 1)
        self.assertEqual(r["lignes"][1], r["lignes"][0] + 1)


class CompareSetsTest(Base):
    def test_identical_and_folder_naming(self):
        old = f"{TMP / 'ancien'}|runs-ancien"
        write_set(old, {"e3": build(), "c2": build()})
        write_set("b", {"e3": build(), "c2": build()}, compressed=True)
        rows, ok = M.compare(old, "b", ["e3", "c2"])
        self.assertTrue(ok)
        self.assertEqual({r: v["statut"] for r, v in rows.items()}, {"e3": "identique", "c2": "identique"})

    def test_json_difference_keeps_decisions_identical(self):
        write_set("a", {"e3": build()})
        write_set("b", {"e3": build()}, q5=413, seconds=9.0)
        rows, ok = M.compare("a", "b", ["e3"])
        self.assertTrue(ok)
        self.assertEqual(rows["e3"]["statut"], "décisions identiques")
        self.assertEqual(rows["e3"]["json"]["ecarts"], 1)  # Q5 ; la durée est ignorée

    def test_secondary_difference_keeps_decisions_identical(self):
        write_set("a", {"e3": build()})
        write_set("b", {"e3": build(vary("dec-s2-1-1@1", stability="1"))})
        rows, ok = M.compare("a", "b", ["e3"])
        self.assertTrue(ok)
        self.assertEqual(rows["e3"]["statut"], "décisions identiques")

    def test_essential_difference(self):
        write_set("a", {"e3": build(), "c2": build()})
        write_set("b", {"e3": build(), "c2": build(vary("dec-x@3", status="confirmed"))})
        rows, ok = M.compare("a", "b", ["e3", "c2"])
        self.assertFalse(ok)
        self.assertEqual((rows["e3"]["statut"], rows["c2"]["statut"]), ("identique", "DIFFÉRENT"))

    def test_absent_run_fails(self):
        write_set("a", {"e3": build(), "m4": build()})
        write_set("b", {"e3": build()})
        rows, ok = M.compare("a", "b", ["e3", "m4"])
        self.assertFalse(ok)
        self.assertEqual(rows["m4"]["statut"], "absent")


class LockTest(unittest.TestCase):
    def test_may_launch(self):
        self.assertTrue(M.may_launch(slot(), HOLDER, 3))
        self.assertFalse(M.may_launch(slot(jvm=2), HOLDER, 3))
        self.assertFalse(M.may_launch(slot(phase="campagne"), HOLDER, 1))
        self.assertFalse(M.may_launch(slot(holder="orchestrateur"), HOLDER, 1))
        self.assertFalse(M.may_launch(slot(), "", 1))
        for state in (FREE, CAMPAIGN, {"etat": "périmé", "verrou": slot()["verrou"]}, {"etat": "JVM sans verrou"}, None):
            self.assertFalse(M.may_launch(state, HOLDER, 1), state)

    def test_may_compare(self):
        self.assertTrue(M.may_compare(FREE, HOLDER))
        self.assertTrue(M.may_compare(slot(jvm=1), HOLDER))
        for state in (CAMPAIGN, slot(holder="orchestrateur"), slot(phase="maintenance"), {"etat": "périmé", "verrou": slot()["verrou"]},
                      {"etat": "JVM sans verrou", "verrou": None}, None):
            self.assertFalse(M.may_compare(state, HOLDER), state)


class CommandLineTest(Base):
    def test_compare_exit_codes_and_output(self):
        write_set("a", {"e3": build(), "c2": build()})
        write_set("b", {"e3": build(), "c2": build()})
        write_set("c", {"e3": build(), "c2": build(vary("dec-x@3", reason="expired"))})
        out = TMP / "sortie.json"
        code, text = cli("comparer", "a", "b", "--seul", "e3,c2", "--par", HOLDER, "--verrou", fake_tool(FREE), "--sortie", out)
        self.assertEqual(code, 0, text)
        self.assertTrue(json.loads(out.read_text(encoding="utf-8"))["decisionsIdentiques"])
        code, text = cli("comparer", "a", "c", "--seul", "e3,c2", "--par", HOLDER, "--verrou", fake_tool(slot(jvm=1)))
        self.assertEqual(code, 1, text)
        self.assertIn("DIFFÉRENT", text)

    def test_compare_refused_without_the_lock(self):
        write_set("a", {"e3": build()})
        write_set("b", {"e3": build()})
        out = TMP / "refus.json"
        for tool in (fake_tool(CAMPAIGN), TMP / "absent.py"):
            code, text = cli("comparer", "a", "b", "--seul", "e3", "--par", HOLDER, "--verrou", tool, "--sortie", out)
            self.assertNotEqual(code, 0, text)
            self.assertIn("verrou", text)
            self.assertFalse(out.exists())


class LaunchTest(Base):
    def setUp(self):
        super().setUp()
        (WORK / "h2" / "S0-g0-w1").mkdir(parents=True)
        (WORK / "h2" / "S0-g0-w1" / "base.mv.db").write_bytes(b"h2")
        self.cp = TMP / "cp.txt"
        self.cp.write_text("classes;lib.jar\n", encoding="utf-8")
        self.calls = []

    def fake_java(self, wrong_sha=False):
        def call(cmd, **kwargs):
            self.calls.append(cmd)
            value = {a.split("=", 1)[0]: a.split("=", 1)[1] for a in cmd if a.startswith("-D") and "=" in a}
            self.assertEqual(cmd[cmd.index("-cp") + 1], "classes;lib.jar")
            nom = f"{value['-De3.scenario']}-{value['-De3.method']}-g0"
            sha = write_xmi(WORK / value["-De3.refDir"] / f"{nom}.xmi", build())
            pathlib.Path(value["-De3.out"], f"{nom}.json").write_text(json.dumps(run_json("0" * 64 if wrong_sha else sha)),
                                                                      encoding="utf-8")
            return 0
        return call

    def launch(self, state, label="L", runs=("e3", "m4"), wrong_sha=False):
        env = {"JAVA_HOME": str(TMP / "jdk"), "G2_CP": str(self.cp)}
        with mock.patch.dict(os.environ, env), mock.patch.object(M, "lock_state", lambda tool: state), \
                mock.patch.object(M.subprocess, "call", self.fake_java(wrong_sha)):
            M.launch(label, list(runs), 1, HOLDER, "outil")

    def test_launch_compresses_and_logs(self):
        self.launch(slot(jvm=1))
        for r, nom in (("e3", "S2-M4-g0"), ("m4", "S0-M4-g0")):
            self.assertTrue((WORK / f"runs-nr-L-{r}" / f"{nom}.xmi.gz").exists())
            self.assertFalse((WORK / f"runs-nr-L-{r}" / f"{nom}.xmi").exists())
        journal = (WORK / "nr" / "L" / "journal.txt").read_text(encoding="utf-8")
        self.assertEqual(journal.count("code 0"), 2, journal)
        self.assertEqual(journal.count("compressé"), 2, journal)
        m4 = next(c for c in self.calls if "-De3.method=M4" in c and "-De3.scenario=S0" in c)
        self.assertIn("-De3.dbSuffix=-w7", m4)
        self.assertTrue((WORK / "h2" / "S0-g0-w7" / "base.mv.db").exists())

    def test_wrong_fingerprint_is_reported(self):
        self.launch(slot(jvm=1), runs=("e3",), wrong_sha=True)
        journal = (WORK / "nr" / "L" / "journal.txt").read_text(encoding="utf-8")
        self.assertIn("code 1", journal)
        self.assertIn("compression refusée", journal)
        self.assertTrue((WORK / "runs-nr-L-e3" / "S2-M4-g0.xmi").exists())

    def test_refused_without_the_lock_or_on_a_used_label(self):
        for state in (FREE, CAMPAIGN, slot(holder="orchestrateur")):
            with self.assertRaises(SystemExit):
                self.launch(state)
        self.assertEqual(self.calls, [])
        self.assertFalse((WORK / "nr" / "L").exists())
        (WORK / "runs-nr-L-m4").mkdir()
        with self.assertRaises(SystemExit):
            self.launch(slot(jvm=1))
        self.assertEqual(self.calls, [])

    def test_standard_set(self):
        props = {r: " ".join(s["props"]) for r, s in M.STANDARD.items()}
        self.assertEqual(sorted(M.STANDARD), ["c2", "c2v1", "e2g2", "e3", "m4"])
        self.assertEqual(props["e3"], "")
        self.assertEqual((M.STANDARD["e3"]["scenario"], M.STANDARD["e3"]["method"]), ("S2", "M4"))
        self.assertIn("-Dg2.lots=C,O,Q,B ", props["e2g2"] + " ")
        self.assertIn("-Doracle.openlletTimeoutMs=30000", props["e2g2"])
        self.assertNotIn("-De3.cycles=8", props["e2g2"])
        self.assertIn("-Dg2.lots=C,O,Q,B,R,A,D,M", props["c2"])
        self.assertIn("-Dg2.lots=C,O,Q,B ", props["c2v1"] + " ")
        self.assertIn("-Dg2.lots=C,O,Q,B,G,V,R,A,D,M", props["m4"])
        for r in ("c2", "c2v1", "m4"):
            for p in ("-Doracle.single=true", "-Dg2.ontologie=v2", "-De3.cycles=8", "-Dg2.lastCycle=8", "-Dg2.traces=true"):
                self.assertIn(p, props[r], r)
        self.assertEqual({r: (s["scenario"], s["method"]) for r, s in M.STANDARD.items() if r != "e3"},
                         {"e2g2": ("S0", "M0"), "c2": ("S0", "M0"), "c2v1": ("S0", "M0"), "m4": ("S0", "M4")})


def tearDownModule():
    shutil.rmtree(TMP, ignore_errors=True)


if __name__ == "__main__":
    unittest.main()
