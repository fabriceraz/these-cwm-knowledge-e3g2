"""Épreuve de scripts/g2_illustration_ch5.py (rejeu de l'illustration du §5.6) sur un référentiel construit, au format XMI des
référentiels de la génération 2 (chemins « /i/@element.k », provenance contenue, valeurs étiquetées). Aucun référentiel de campagne
n'est lu, aucune JVM n'est lancée.

Le test échoue si le rendu de Manchester perd des parenthèses ou le « Thing » d'une cardinalité sans classe, si le tableau prend un
cycle hors de ceux retenus, si le statut d'un objet est lu après le dernier cycle retenu, si une action postérieure est comptée, si le
décompte des actions appliquées est donné pour sûr alors qu'un support a été retiré plus tard, si le motif d'une quarantaine ignore le
seuil de la politique, si k_a n'est pas le candidat de s2 rejeté pour conflit avec le domaine, si une valeur manquante (k_b, k_c) est
remplacée par une valeur, si les caractères de LaTeX ne sont pas protégés, si l'empreinte du référentiel n'est pas contrôlée, ou si la
lecture se fait sans le verrou voulu.
Usage : python -I scripts/test_g2_illustration_ch5.py [<chemin d'une version de g2_illustration_ch5.py>]. Python standard (unittest).
"""
import gzip
import hashlib
import importlib.util
import json
import pathlib
import re
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
SCRIPT = pathlib.Path(sys.argv.pop(1)).resolve() if len(sys.argv) > 1 and sys.argv[1].endswith(".py") else HERE / "g2_illustration_ch5.py"
SPEC = importlib.util.spec_from_file_location("g2_illustration_teste", SCRIPT)
G = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(G)
NS = "http://fianarantsoa.mg/these/education#"


def cls(i, name):
    return f'    <element xsi:type="ontology:AtomicClass" name="{name}" uri="{NS}{name}"/>'


def xmi(late_status="confirmed", late_reason="accepted", extra_s2=False):
    expert = ["  <ontology:Ontology name=\"expert\" uri=\"urn:expert\">", cls(0, "Programme"),
              f'    <element xsi:type="ontology:ObjectProperty" name="rattacheA" uri="{NS}rattacheA"/>', cls(2, "STEM"),
              cls(3, "SciencesSociales"), '    <element xsi:type="dL:DisjointClasses" name="b3" classes="/0/@element.2 /0/@element.3"/>',
              cls(5, "EtudiantActif"), f'    <element xsi:type="ontology:ObjectProperty" name="aPasse" uri="{NS}aPasse"/>',
              cls(7, "EvaluationEchouee"), cls(8, "EnAbandon"), "  </ontology:Ontology>"]
    acquired = ["  <ontology:Ontology name=\"acquis\" uri=\"urn:acquis\">",
                '    <element xsi:type="dL:CardinalityRestriction" kind="max" cardinality="1" onProperty="/0/@element.1"/>',
                '    <element xsi:type="dL:SubClassOf" name="ka" subClass="/0/@element.0" superClass="/1/@element.0"/>',
                cls(2, "EtudiantEnDifficulte"),
                '    <element xsi:type="dL:CardinalityRestriction" cardinality="2" onProperty="/0/@element.6" onClass="/0/@element.7"/>',
                '    <element xsi:type="dL:Intersection" operand="/0/@element.5 /1/@element.3"/>',
                '    <element xsi:type="dL:EquivalentClasses" name="kb" classes="/1/@element.2 /1/@element.4"/>',
                cls(6, "clics_s1_faible"), cls(7, "clics_s3_faible"),
                '    <element xsi:type="dL:Intersection" operand="/1/@element.6 /1/@element.7"/>',
                '    <element xsi:type="dL:SubClassOf" name="kc" subClass="/1/@element.8" superClass="/0/@element.8"/>',
                f'    <element xsi:type="ontology:Individual" name="Etudiant_x" uri="{NS}Etudiant_x"/>',
                '    <element xsi:type="dL:ClassAssertion" individual="/1/@element.10" type="/0/@element.8"/>',
                '    <element xsi:type="dL:SomeValuesFrom" onProperty="/0/@element.1" someValuesFrom="/0/@element.2"/>',
                '    <element xsi:type="dL:Complement" operand="/1/@element.12"/>',
                '    <element xsi:type="dL:SubClassOf" subClass="/0/@element.3" superClass="/1/@element.13"/>',
                "  </ontology:Ontology>"]
    models = [f'  <learning:SemanticDataMining name="{s}"/>' for s in ("s2", "s4a", "s1a", "s3", "s5", "s6a")]  # /2 à /7
    policies = ['  <reinjection:ReinjectionPolicy name="theta-logique" rejectThreshold="0.5" acceptThreshold="0.85"/>',  # /8
                '  <reinjection:ReinjectionPolicy name="theta-statistique" rejectThreshold="0.5" acceptThreshold="0.8"/>']  # /9

    def unit(name, cycle, model, content=None, kind=None, tag=None):
        attrs = f' content="{content}"' if content else ""
        attrs += f' kind="{kind}"' if kind else ""
        inner = f'    <provenance name="prov-{name}" cycle="{cycle}" strategy="{model}"/>'
        if tag:
            inner += f'\n    <taggedValue tag="reinjection:correspondence" value="{tag}"/>'
        return f'  <acquiredExplicit:AcquiredKnowledge name="{name}"{attrs}>\n{inner}\n  </acquiredExplicit:AcquiredKnowledge>'

    def decision(name, cycle, knowledge, policy, quality, stability, status="tentative", reason="quarantined", tests=(True,) * 4,
                 justification=None):
        attrs = f' cycle="{cycle}" quality="{quality}" stability="{stability}" knowledge="{knowledge}" policy="{policy}"'
        attrs += "" if status == "tentative" else f' status="{status}"'
        attrs += "" if reason == "accepted" else f' reason="{reason}"'
        for t, v in zip(("testV1e", "testV1", "testV2", "testV3"), tests):
            if v is not None:
                attrs += f' {t}="{str(v).lower()}"'
        body = f'\n    <taggedValue tag="reinjection:justification" value="{justification}"/>\n  ' if justification else ""
        return f'  <reinjection:ReinjectionDecision name="dec-{name}@{cycle}"{attrs}>{body}</reinjection:ReinjectionDecision>'

    roots = [*expert, *acquired, *models, *policies]
    roots += [unit("s2-1-1", 1, "/2", content="/1/@element.1"),  # /10
              decision("s2-1-1", 1, "/10", "/8", 1.0, 1, "rejected", "domainConflict", (False, False, True, True),
                       "Programme SubClassOf rattacheA max 1 Thing ; STEM DisjointWith SciencesSociales"),  # /11
              unit("s3-1-1", 1, "/5", kind="technical"),  # /12
              '  <learning:StatisticalDescriptor name="stat-s3-1-1" kind="selectivity" estimate="selectivite:W2-01:imd=0-10% = 0.108" unit="/12"/>',
              decision("s3-1-1", 1, "/12", "/9", 0.95, 1),  # /14
              unit("s5-1-1", 1, "/6", tag="decrit Module.code -&gt; urn:x#Module"),  # /15
              decision("s5-1-1", 1, "/15", "/8", 0.6, 1),  # /16
              '  <warehouseOperation:ChangeRequest name="cr1" changeDescription="réviser Programme"/>',  # /17
              # type « structure » non écrit : premier littéral d'ActionKind, valeur par défaut qu'EMF omet
              '  <reinjection:ReinjectionAction name="act1-structure" mode="proposed" support="/10" changeRequest="/17"/>',
              '  <reinjection:StrategyExecution name="execution-s2-1" cycle="1" model="/2"/>',  # /19
              decision("s3-1-1", 2, "/12", "/9", 0.96, 2, "confirmed", "accepted"),  # /20
              '  <reinjection:ReinjectionAction name="act2-statistics" kind="statistics" level="query" support="/12"/>',  # /21
              unit("s4a-2-1", 2, "/3", content="/1/@element.5"),  # /22
              decision("s4a-2-1", 2, "/22", "/8", 0.86, 1),  # /23
              decision("s2-1-1", 2, "/10", "/8", 1.0, 1, "rejected", "domainConflict", (None,) * 4),  # /24
              '  <reinjection:StrategyExecution name="execution-s1a-3" cycle="3" model="/4"/>',  # /25 : début du cycle 3
              # action créée au cycle 3, avant le premier objet de connaissance de ce cycle : seule l'exécution la date
              '  <reinjection:ReinjectionAction name="act3-statistics" kind="statistics" level="query" support="/12"/>',  # /26
              unit("s1a-3-1", 3, "/4", content="/1/@element.9"),  # /27
              decision("s1a-3-1", 3, "/27", "/8", 0.66, 1),  # /28
              decision("s3-1-1", 3, "/12", "/9", 0.97, 3, late_status, late_reason),  # /29
              unit("s6a-3-1", 3, "/7", content="/1/@element.11"),  # /30
              decision("s6a-3-1", 3, "/30", "/8", 0.9, 1)]  # /31
    if extra_s2:  # second candidat de s2, mieux classé que k_a mais non rejeté : ce n'est pas k_a
        roots += [unit("s2-1-0", 1, "/2", content="/1/@element.14"), decision("s2-1-0", 1, "/32", "/8", 1.0, 1)]
    head = ('<?xml version="1.0" encoding="UTF-8"?>\n<xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" '
            'xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:acquiredExplicit="urn:ae" xmlns:dL="urn:dl" '
            'xmlns:learning="urn:learning" xmlns:ontology="urn:ontology" xmlns:reinjection="urn:reinjection" '
            'xmlns:warehouseOperation="urn:wo">')
    return head + "\n" + "\n".join(roots) + "\n</xmi:XMI>\n"


def run_json(sha, sizes=((3, 0, 2, 3), (4, 1, 2, 1), (6, 1, 4, 2))):
    cycles = [{"cycle": t + 1, "size": {"objects": o, "confirmed": c, "tentative": te}, "reinjection": {"newObjects": n}}
              for t, (o, c, te, n) in enumerate(sizes)]
    return {"metadata": {"configuration": {"scenario": "S0", "method": "M0", "dataSeed": 0, "replica": 0, "referentielSha256": sha}},
            "cycles": cycles}


class Fixture(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.dir = pathlib.Path(self.tmp.name)

    def tearDown(self):
        self.tmp.cleanup()

    def write(self, text, compressed=False):
        data = text.encode("utf-8")
        path = self.dir / ("ref.xmi.gz" if compressed else "ref.xmi")
        if compressed:
            with open(path, "wb") as raw, gzip.GzipFile(filename="", mode="wb", fileobj=raw, mtime=0) as f:
                f.write(data)
        else:
            path.write_bytes(data)
        return path, hashlib.sha256(data).hexdigest()

    def extract(self, cycles=(1, 2), **kw):
        path, _ = self.write(xmi(**kw))
        return G.extract(G.Referential(path), list(cycles))


class RenderTest(Fixture):
    def test_manchester_rendering(self):
        path, _ = self.write(xmi())
        r = G.Renderer(G.Referential(path))
        self.assertEqual(r.axiom("/1/@element.1"), "Programme SubClassOf rattacheA max 1 Thing")
        self.assertEqual(r.axiom("/1/@element.5"), "EtudiantEnDifficulte EquivalentTo EtudiantActif and (aPasse min 2 EvaluationEchouee)")
        self.assertEqual(r.axiom("/1/@element.9"), "clics_s1_faible and clics_s3_faible SubClassOf EnAbandon")
        self.assertEqual(r.axiom("/1/@element.11"), "Etudiant_x Type EnAbandon")
        self.assertEqual(r.axiom("/1/@element.14"), "SciencesSociales SubClassOf not (rattacheA some STEM)")
        self.assertEqual(r.axiom("/0/@element.4"), "STEM DisjointWith SciencesSociales")
        self.assertEqual(r.content(["/1/@element.9", "/1/@element.1"]),
                         "Programme SubClassOf rattacheA max 1 Thing ; clics_s1_faible and clics_s3_faible SubClassOf EnAbandon")

    def test_compressed_reads_the_same(self):
        a, _ = self.write(xmi())
        b, _ = self.write(xmi(), compressed=True)
        self.assertEqual(G.extract(G.Referential(a), [1, 2]), G.extract(G.Referential(b), [1, 2]))


class ExtractTest(Fixture):
    def test_rows_of_the_retained_cycles(self):
        r = self.extract()
        rows = [(x["cycle"], x["id"]) for x in r["lignes"]]
        self.assertEqual(rows, [(1, "s2-1-1"), (1, "s3-1-1"), (1, "s5-1-1"), (2, "s2-1-1"), (2, "s3-1-1"), (2, "s4a-2-1")])
        first = r["lignes"][0]
        self.assertEqual((first["testV1e"], first["testV1"], first["status"], first["motif"]), (False, False, "rejected",
                                                                                                  "conflit avec le domaine"))
        motifs = {(x["cycle"], x["id"]): x["motif"] for x in r["lignes"]}
        self.assertEqual(motifs[(1, "s3-1-1")], "stabilité")  # 0,95 ≥ 0,80 (politique statistique)
        self.assertEqual(motifs[(1, "s5-1-1")], "qualité")  # 0,60 < 0,85
        self.assertEqual(motifs[(2, "s4a-2-1")], "stabilité")  # 0,86 ≥ 0,85
        self.assertEqual(motifs[(2, "s3-1-1")], "promotion")
        self.assertIsNone(r["lignes"][3]["testV1e"])  # réobservation sans tests
        families = {x["id"]: x["family"] for x in r["lignes"]}
        self.assertEqual(families, {"s2-1-1": "logique", "s3-1-1": "statistique", "s5-1-1": "correspondance", "s4a-2-1": "logique"})
        self.assertEqual(r["contenus"]["s3-1-1"], "statistique selectivite:W2-01:imd=0-10% = 0.108")
        self.assertEqual(r["contenus"]["s5-1-1"], "correspondance decrit Module.code -> urn:x#Module")

    def test_state_at_the_end_of_the_last_cycle(self):
        s = self.extract()["etat"]
        self.assertEqual(s["objets"], 4)
        self.assertEqual(s["parStatut"], {"confirmed": 1, "rejected": 1, "tentative": 2})
        self.assertEqual(s["decisions"], 6)
        self.assertEqual(s["confirmesAuDernierCycle"], ["s3-1-1"])
        # Sur les cycles 2 et 3, s3-1-1, confirmé dès le cycle 2, n'est pas un objet confirmé au dernier cycle : rien à retirer.
        self.assertEqual(self.extract((2, 3))["etat"]["confirmesAuDernierCycle"], [])
        self.assertEqual(s["parCycle"]["1"], {"objets": 3, "confirmes": 0, "tentative": 2, "rejetes": 1, "nouveaux": 3})

    def test_actions_are_dated_by_creation_order(self):
        s = self.extract()["etat"]
        self.assertEqual([a["name"] for a in s["actions"]], ["act1-structure", "act2-statistics"])
        self.assertEqual((s["actionsAppliquees"], s["actionsProposees"]), (1, 1))
        self.assertTrue(s["actionsAppliqueesSures"])
        self.assertEqual(s["actions"][0]["changeRequest"], "réviser Programme")
        self.assertEqual([(a["kind"], a["mode"]) for a in s["actions"]], [("structure", "proposed"), ("statistics", "applied")])

    def test_prediction_sets_are_summarized(self):
        many = " ; ".join([f"Etudiant_{i} Type PreditARisque" for i in range(5)] + ["Etudiant_9 Type PreditSansSuivi",
                                                                                      "Etudiant_1 aActivite Etudiant_1_activite"])
        self.assertEqual(G.summarize_assertions(many),
                         "assertions : 5 × Type PreditARisque ; 1 × Type PreditSansSuivi ; 1 × aActivite")
        self.assertEqual(G.summarize_assertions("a Type C ; b Type C"), "a Type C ; b Type C")
        r = self.extract((1, 2, 3))
        self.assertEqual(r["contenus"]["s6a-3-1"], "Etudiant_x Type EnAbandon")  # une seule assertion : gardée telle quelle
        self.assertNotIn("s6a-3-1", r["contenusComplets"])

    def test_family_comes_from_the_policy(self):
        self.assertEqual(G.family_of("theta2-structural", "logique"), "structurelle")
        self.assertEqual(G.family_of("theta2-logical", "logique"), "logique")
        self.assertEqual(G.family_of("theta2-statistical", "statistique"), "statistique")
        self.assertEqual(G.family_of("theta2-correspondence", "correspondance"), "correspondance")
        self.assertEqual(G.family_of("theta-logique", "assertion"), "assertion")  # politique sans famille connue : celle du contenu
        self.assertEqual(G.family_of(None, "logique"), "logique")

    def test_applied_actions_unsure_when_a_support_is_retired_later(self):
        r = self.extract(late_status="tentative", late_reason="superseded")
        self.assertFalse(r["etat"]["actionsAppliqueesSures"])
        self.assertEqual(r["etat"]["confirmesRetiresPlusTard"], ["s3-1-1"])
        _, values, missing = G.macros(r)
        self.assertNotIn("ActionsAppliquees", values)
        self.assertIn("ActionsAppliquees", missing)
        self.assertEqual(r["etat"]["parStatut"]["confirmed"], 1)  # statut lu au cycle 2, et non au cycle 3

    def test_candidates_of_section_5_6(self):
        c = self.extract()["candidats"]
        self.assertEqual(c["k_a"]["id"], "s2-1-1")
        self.assertEqual(c["k_a"]["contenu"], "Programme SubClassOf rattacheA max 1 Thing")
        self.assertEqual(c["k_b"]["id"], "s4a-2-1")
        self.assertIsNone(c["k_c"])  # s1a n'apparaît qu'au cycle 3
        self.assertEqual(c["k_d"]["id"], "s3-1-1")
        self.assertEqual(self.extract((1, 2, 3))["candidats"]["k_c"]["id"], "s1a-3-1")
        self.assertEqual(self.extract(extra_s2=True)["candidats"]["k_a"]["id"], "s2-1-1")  # le rejeté pour conflit, pas le premier

    def test_macros_and_missing_values(self):
        text, values, missing = G.macros(self.extract())
        self.assertEqual(values["Ka"], r"\texttt{Programme SubClassOf rattacheA max 1 Thing}")
        self.assertEqual(values["KaJustification"], "Programme SubClassOf rattacheA max 1 Thing ; STEM DisjointWith SciencesSociales")
        self.assertEqual(values["KaQualite"], r"\num{1.00}")
        # k_b : première observation au cycle 2 (qualité 0,86, seuil de sa politique 0,85) ; pas de seconde dans les cycles 1 et 2.
        self.assertEqual((values["KbCycle"], values["KbQualiteUn"], values["KbSeuil"]), (r"\num{2}", r"\num{0.86}", r"\num{0.85}"))
        self.assertNotIn("KbQualiteDeux", values)  # aucune valeur inventée
        self.assertIn("KbQualiteDeux", missing)
        self.assertTrue(all(k in missing for k in ("Kc", "KcCycle", "KcQualiteUn", "KcQualiteDeux", "KcSeuil")))  # s1 absent
        self.assertEqual((values["Retraits"], values["Confirmes"], values["Quarantaine"], values["Rejetes"], values["Decisions"]),
                         (r"\num{1}", r"\num{1}", r"\num{2}", r"\num{1}", r"\num{6}"))
        self.assertEqual((values["Cycles"], values["Lignes"]), (r"\num{2}", r"\num{6}"))
        self.assertEqual(values["Demande"], "réviser Programme")
        self.assertIn(r"\newcommand{\RinjIlDeuxKa}{\texttt{Programme SubClassOf rattacheA max 1 Thing}}", text)
        self.assertTrue(all(re.fullmatch(r"[A-Za-z]+", k) for k in values))
        _, values3, _ = G.macros(self.extract((1, 2, 3)))
        self.assertEqual(values3["Kc"], r"\texttt{clics\_s1\_faible and clics\_s3\_faible SubClassOf EnAbandon}")
        self.assertEqual((values3["KcCycle"], values3["KcQualiteUn"]), (r"\num{3}", r"\num{0.66}"))

    def test_tables(self):
        r = self.extract()
        contents = G.contents_table(r)
        self.assertEqual(contents.count("(syntaxe de Manchester ; descripteurs de s3 : valeur mesurée)"), 1)
        cells = re.findall(r"\\texttt\{\\footnotesize ((?:[^{}]|\\[{}])*)\}", contents)
        self.assertEqual(len(cells), 4)  # un par représentant : k_a, k_d, s5 (cycle 1), k_b (cycle 2)
        self.assertIn(r"imd=0-10\% = 0.108", contents)
        self.assertIn(r"1 & $k_a$ (s2-1-1) & \texttt", contents)
        self.assertIn(r"2 & $k_b$ (s4a-2-1) & \texttt", contents)
        self.assertIn(r"clics\_s1\_faible and clics\_s3\_faible SubClassOf EnAbandon", G.contents_table(self.extract((1, 2, 3))))
        table = G.deroule_table(r)
        self.assertEqual(table.count(r"\midrule"), 2)
        self.assertIn(r"1 & $k_a$ (s2-1-1) & logique & $\times$ & $\times$ & \checkmark & \checkmark & \num{1.00} & 1 & rejected (conflit avec le domaine)",
                      table)
        self.assertIn(r"-- & -- & -- & -- & \num{1.00} & 1 & rejected", table)
        self.assertEqual(table.count(r"\\"), 1 + 6)  # en-tête et six décisions des représentants
        self.assertIn("cycles 1 à 2", table)
        # Un second candidat de s2 (s2-1-0), qui n'est pas k_a, figure au décompte mais pas au déroulé réduit.
        extra = self.extract(extra_s2=True)
        self.assertNotIn("s2-1-0", G.deroule_table(extra))
        self.assertIn(r"s2 & logique & 2 & 1", G.count_table(extra))

    def test_deroule_fits_the_line_width(self):
        # Largeur déclarée égale à celle de la colonne de texte : tabularx sur \linewidth, dernière colonne X, sans largeur fixe.
        table = G.deroule_table(self.extract())
        self.assertIn(r"\begin{tabularx}{\linewidth}{", table)
        self.assertEqual(table.count(r"\end{tabularx}"), 1)
        self.assertNotIn(r"\begin{tabular}{", table)
        spec = re.search(r"\\begin\{tabularx\}\{\\linewidth\}\{(.*)\}\n", table).group(1)
        self.assertTrue(spec.endswith("X"), spec)
        self.assertNotRegex(spec, r"p\{")
        self.assertIn(r"\footnotesize", table)
        self.assertIn(r"\setlength{\tabcolsep}{4pt}", table)

    def test_count_table(self):
        r = self.extract()
        table = G.count_table(r)
        self.assertIn(r"s2 & logique & 1 & 1 & 0 & 0 & 1 \\", table)
        self.assertIn(r"s3 & statistique & 1 & 1 & 1 & 0 & 0 \\", table)
        self.assertIn(r"s4a & logique & 0 & 1 & 0 & 1 & 0 \\", table)
        self.assertIn(r"s5 & correspondance & 1 & 0 & 0 & 1 & 0 \\", table)
        self.assertIn(r"Total & & 3 & 3 & 1 & 2 & 1 \\", table)
        self.assertNotIn("s1a", table)  # s1a n'apparaît qu'au cycle 3

    def test_cross_check(self):
        r = self.extract()
        ok = G.cross_check(r, run_json("x"))
        self.assertTrue(ok["concordant"], ok)
        bad = G.cross_check(r, run_json("x", sizes=((3, 0, 2, 3), (5, 1, 2, 1))))
        self.assertFalse(bad["concordant"])
        self.assertEqual(bad["cycles"]["2"]["ecarts"], {"objets": [4, 5]})


class CommandLineTest(Fixture):
    def tool(self, state):
        t = self.dir / "verrou.py"
        t.write_text(f"import json\nprint(json.dumps({state!r}))\n", encoding="utf-8")
        return t

    def cli(self, *args):
        p = subprocess.run([sys.executable, "-I", str(SCRIPT), *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                           errors="replace")
        return p.returncode, p.stdout + p.stderr

    def test_outputs_manifest_and_no_dates(self):
        ref, sha = self.write(xmi(), compressed=True)
        rj = self.dir / "run.json"
        rj.write_text(json.dumps(run_json(sha)), encoding="utf-8")
        out = self.dir / "sortie"
        code, text = self.cli(ref, rj, "--par", "solutions-e3", "--verrou", self.tool({"etat": "libre", "verrou": None}),
                              "--dossier", out)
        self.assertEqual(code, 0, text)
        names = {"deroule.json", "tab-deroule-g2.tex", "tab-decompte-g2.tex", "tab-contenus-g2.tex", "chiffres-illustration-g2.tex",
                 "representativite.md", "MANIFESTE.json"}
        self.assertEqual({p.name for p in out.iterdir()}, names)
        manifest = json.loads((out / "MANIFESTE.json").read_text(encoding="utf-8"))
        for f in manifest["fichiers"]:
            self.assertEqual(f["sha256"], hashlib.sha256((out / f["chemin"]).read_bytes()).hexdigest())
        d = json.loads((out / "deroule.json").read_text(encoding="utf-8"))
        src = d["metadata"]["sources"]["referentiel"]
        self.assertEqual((src["sha256Avant"], src["sha256Apres"], src["sha256DuRun"]), (sha, sha, sha))
        self.assertTrue(d["controleSortieDuRun"]["concordant"])
        for name in ("tab-deroule-g2.tex", "tab-contenus-g2.tex", "chiffres-illustration-g2.tex"):
            text_ = (out / name).read_text(encoding="utf-8")
            self.assertIsNone(re.search(r"\b20\d\d-\d\d-\d\d\b|\b[0-9a-f]{7,40}\b", text_), name)

    def test_refusals(self):
        ref, sha = self.write(xmi())
        rj = self.dir / "run.json"
        rj.write_text(json.dumps(run_json("0" * 64)), encoding="utf-8")
        code, text = self.cli(ref, rj, "--par", "solutions-e3", "--verrou", self.tool({"etat": "libre", "verrou": None}),
                              "--dossier", self.dir / "a")
        self.assertNotEqual(code, 0)
        self.assertIn("empreinte", text)
        rj.write_text(json.dumps(run_json(sha)), encoding="utf-8")
        held = self.tool({"etat": "tenu", "verrou": {"par": "orchestrateur", "phase": "campagne"}})
        code, text = self.cli(ref, rj, "--par", "solutions-e3", "--verrou", held, "--dossier", self.dir / "b")
        self.assertNotEqual(code, 0)
        self.assertIn("verrou", text)
        self.assertFalse((self.dir / "b").exists())


class Motif(unittest.TestCase):
    """D5-70 (R4) : rejected avec le motif demoted est le remplacement des prédictions ; tentative avec demoted, une rétrogradation."""

    def test_remplacement_et_retrogradation(self):
        base = {"accept": None, "quality": None}
        self.assertEqual(G.motif({**base, "status": "rejected", "reason": "demoted"}), "remplacement des prédictions")
        self.assertEqual(G.motif({**base, "status": "tentative", "reason": "demoted"}), "rétrogradation")
        self.assertEqual(G.motif({**base, "status": "tentative", "reason": "superseded"}), "remplacement")


if __name__ == "__main__":
    unittest.main()
