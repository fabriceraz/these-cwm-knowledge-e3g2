"""Épreuve de la compression des référentiels (décision de l'auteur du 08/11/2026) : scripts/g2_compresser.py, sa reprise par le lanceur
(scripts/g2_campagne.py) et les lecteurs qui ouvrent un .xmi ou, à défaut, son .xmi.gz.

Chaque lecteur doit donner le même résultat sur un référentiel compressé et sur l'original ; une empreinte fausse doit être refusée,
original conservé. Le test échoue si un lecteur lit le .gz sans le décompresser, prend l'empreinte des octets compressés, ignore un .gz,
ou si la compression supprime un original qu'elle n'a pas pu vérifier. Il ne lit aucun fichier de campagne : tout est construit dans un
répertoire temporaire, déclaré comme cwmk-g2.
Usage : python -I scripts/test_g2_compression.py. Python standard (unittest).
"""
import gzip
import hashlib
import importlib.util
import json
import pathlib
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent


def load(name, argv=None):
    saved = sys.argv
    sys.argv = argv or [str(HERE / f"{name}.py")]
    try:
        spec = importlib.util.spec_from_file_location(name, HERE / f"{name}.py")
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        return module
    finally:
        sys.argv = saved


C = load("g2_compresser")

DECISIONS = [
    ("s2-1-1", 1, 'status="rejected" reason="domainConflict"'),
    ("s2-1-1", 2, 'status="confirmed" entryLevel="metadata" quality="0.81" stability="0.5"'),
    ("s6a-1-3", 2, 'status="quarantined" reason="dataConflict" entryLevel="abox"'),
    ("s1a-4-4", 3, 'status="confirmed" reason="superseded"'),
    ("s4a-2-1", 3, ''),
]


def referential(n=300):
    """Référentiel XMI construit : politiques, configurations et décisions, avec un caractère non ASCII et une fin de ligne CRLF."""
    lines = ['<?xml version="1.0" encoding="UTF-8"?>',
             '<xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" xmlns:reinjection="urn:reinjection" '
             'xmlns:learning="urn:learning">',
             '  <reinjection:ReinjectionPolicy name="theta2" rejectThreshold="0.5" acceptThreshold="0.85" stabilityThreshold="2" window="3"/>',
             '  <reinjection:ReinjectionPolicy name="theta-assertion" rejectThreshold="0.5" acceptThreshold="0.83"/>',
             '  <learning:LearningConfiguration cycle="1" policies="/0 /1"/>',
             '  <learning:LearningConfiguration cycle="2" policies="/0 /1"/>',
             '  <learning:LearningConfiguration cycle="3" policies="/0 /1"/>']
    for oid, cycle, a in DECISIONS:
        level = "abox" if "abox" in a else None
        policy = "/1" if level == "abox" else "/0"
        lines.append(f'  <reinjection:ReinjectionDecision name="dec-{oid}@{cycle}" cycle="{cycle}" policy="{policy}" {a}>\r')
        lines.append('    <note>règle à exceptions : élève « à suivre »</note>')
        lines.append('  </reinjection:ReinjectionDecision>')
    lines += [f'  <learning:Filler name="f{i}" value="{i * 0.37:.5f}"/>' for i in range(n)]
    lines.append('</xmi:XMI>')
    return ("\n".join(lines) + "\n").encode("utf-8")


class Base(unittest.TestCase):

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.work = pathlib.Path(self.tmp.name) / "cwmk-g2"
        self.work.mkdir()
        saved = C.WORK
        C.WORK = self.work
        self.addCleanup(setattr, C, "WORK", saved)

    def pair(self, campaign="E3G2-blanc", condition="M4", name="S0-M4-g0", content=None):
        """Le même référentiel deux fois : non compressé (campagne « -plain ») et compressé par compress()."""
        content = content or referential()
        sha = hashlib.sha256(content).hexdigest()
        plain = self.work / f"runs-{campaign}-plain-{condition}" / f"{name}.xmi"
        packed = self.work / f"runs-{campaign}-{condition}" / f"{name}.xmi"
        for x in (plain, packed):
            x.parent.mkdir(parents=True, exist_ok=True)
            x.write_bytes(content)
        C.compress(packed, sha)
        return plain, packed, sha


class CompressTest(Base):

    def test_round_trip_and_reproducible_bytes(self):
        plain, packed, sha = self.pair()
        gz = C.gz_path(packed)
        self.assertFalse(packed.exists())
        self.assertTrue(gz.exists())
        with C.open_referential(packed) as f:
            self.assertEqual(f.read(), plain.read_bytes())
        with C.open_referential(gz) as f:  # le .gz nommé lui-même
            self.assertEqual(f.read(), plain.read_bytes())
        self.assertNotEqual(gz.read_bytes()[:2], plain.read_bytes()[:2])
        self.assertEqual(C.read_referential_text(packed), plain.read_text(encoding="utf-8"))
        self.assertEqual(C.referential_sha256(packed), sha)
        self.assertEqual(C.referential_sha256(plain), sha)
        self.assertNotEqual(hashlib.sha256(gz.read_bytes()).hexdigest(), sha)
        # Deux compressions du même référentiel donnent les mêmes octets (gzip 9, mtime 0, sans nom).
        again = self.work / "runs-autre" / packed.name
        again.parent.mkdir()
        again.write_bytes(plain.read_bytes())
        C.compress(again, sha)
        self.assertEqual(C.gz_path(again).read_bytes(), gz.read_bytes())
        # Déjà compressé : seulement recontrôlé.
        self.assertEqual(C.compress(packed, sha)[2], "déjà compressé, contrôlé")

    def test_wrong_fingerprint_is_refused_and_original_kept(self):
        content = referential()
        xmi = self.work / "runs-E3G2-M4" / "S0-M4-g1.xmi"
        xmi.parent.mkdir()
        xmi.write_bytes(content)
        with self.assertRaises(SystemExit):
            C.compress(xmi, hashlib.sha256(content + b" ").hexdigest())
        self.assertEqual(xmi.read_bytes(), content)
        self.assertEqual(sorted(p.name for p in xmi.parent.iterdir()), ["S0-M4-g1.xmi"])

    def test_altered_archive_is_refused(self):
        plain, packed, sha = self.pair(name="S0-M4-g2")
        gz = C.gz_path(packed)
        gz.write_bytes(gzip.compress(plain.read_bytes().replace(b"rejected", b"confirmed"), mtime=0))
        with self.assertRaises(SystemExit):
            C.compress(packed, sha)
        self.assertNotEqual(C.referential_sha256(packed), sha)

    def test_outside_work_is_refused(self):
        outside = pathlib.Path(self.tmp.name) / "cwmk-e3" / "runs" / "S2-M4-g0.xmi"
        outside.parent.mkdir(parents=True)
        outside.write_bytes(referential(5))
        with self.assertRaises(SystemExit):
            C.compress(outside, hashlib.sha256(outside.read_bytes()).hexdigest())
        self.assertTrue(outside.exists())
        self.assertFalse(C.gz_path(outside).exists())

    def test_listing_and_names(self):
        plain, packed, _ = self.pair(name="S0-M4-g3")
        both = packed.parent / "S0-M4-g4.xmi"
        both.write_bytes(b"<x/>")
        both.with_name(both.name + ".gz").write_bytes(gzip.compress(b"<x/>"))
        self.assertEqual([p.name for p in C.list_referentials(packed.parent)], ["S0-M4-g3.xmi", "S0-M4-g4.xmi"])
        self.assertEqual(C.referential_path(C.gz_path(packed)), packed)
        self.assertTrue(C.referential_exists(packed))
        self.assertFalse(C.referential_exists(packed.with_name("S0-M4-g9.xmi")))


class ReadersTest(Base):

    def test_verdict_e2g2v2_reads_both_and_checks_the_fingerprint(self):
        V = load("g2_verdict_e2g2v2")
        root = pathlib.Path(self.tmp.name) / "racine"
        content = referential()
        out = {}
        for campaign in ("E2G2v2", "E2G2v2-plain"):
            plain, packed, sha = self.pair(campaign="E2G2v2", condition="C2", name="S2-M0-g10", content=content)
            d = root / "results/G2" / campaign / "C2"
            d.mkdir(parents=True, exist_ok=True)
            (d / "S2-M0-g10.json").write_text(json.dumps({"metadata": {"configuration": {"referentielSha256": sha}}}),
                                              encoding="utf-8")
            out[campaign] = V.load(root, campaign, self.work)["decisions"]
        self.assertEqual(out["E2G2v2"], out["E2G2v2-plain"])
        self.assertEqual(out["E2G2v2"][("C2", "S2-M0-g10")][("s2-1-1", 1)], ("rejected", "domainConflict"))
        self.assertEqual(len(out["E2G2v2"][("C2", "S2-M0-g10")]), len(DECISIONS))
        # Archive altérée : son empreinte (flux décompressé) n'est plus celle du run.
        gz = C.gz_path(self.work / "runs-E2G2v2-C2" / "S2-M0-g10.xmi")
        gz.write_bytes(gzip.compress(content.replace(b"rejected", b"confirmed"), mtime=0))
        with self.assertRaises(SystemExit):
            V.load(root, "E2G2v2", self.work)

    def test_blanc_motifs_same_on_both(self):
        B = load("g2_blanc", ["g2_blanc.py", self.tmp.name])
        self.pair(campaign="E2G2v2-blanc", condition="C2", name="S0-M0-g0")
        B.RUNS = self.work
        B.CAMPAIGN = "E2G2v2-blanc"
        packed = B.motifs("C2", "S0-M0-g0")
        B.CAMPAIGN = "E2G2v2-blanc-plain"
        plain = B.motifs("C2", "S0-M0-g0")
        self.assertEqual(packed, plain)
        self.assertEqual(packed[0]["domainConflict"], {"s2-1-1"})
        self.assertEqual(packed[1], {"s2-1-1", "s1a-4-4"})
        B.CAMPAIGN = "E2G2v2-blanc"
        self.assertIsNone(B.motifs("C2", "S0-M0-g9"))

    def test_non_regression_decisions_same_on_both(self):
        N = load("g2_non_regression")
        plain, packed, _ = self.pair(name="S0-M4-g5")
        self.assertEqual(N.decisions(packed), N.decisions(plain))
        self.assertEqual(N.decisions(C.gz_path(packed)), N.decisions(plain))
        self.assertEqual(N.decisions(packed)[("s6a-1-3", 2)][:3], ("quarantined", "dataConflict", "abox"))

    def test_command_line_controls_same_on_both(self):
        plain, packed, _ = self.pair(name="S0-M4-g6")
        for script in ("g2_controle_politique_logique.py",):
            outputs = []
            for path in (plain, packed, C.gz_path(packed)):
                p = subprocess.run([sys.executable, "-I", str(HERE / script), str(path)], capture_output=True, text=True,
                                   encoding="utf-8")
                outputs.append((p.returncode, p.stdout))
            self.assertEqual(outputs[0], outputs[1], script)
            self.assertEqual(outputs[0], outputs[2], script)
            self.assertIn("theta-assertion", outputs[0][1])

    def test_launcher_compresses_after_run_and_keeps_original_on_refusal(self):
        L = load("g2_campagne")
        L.WORK = self.work
        L.COMPRESSER.WORK = self.work
        root = pathlib.Path(self.tmp.name) / "racine"
        content = referential()
        xmi = self.work / "runs-E3G2-blanc-M4" / "S0-M4-g0.xmi"
        xmi.parent.mkdir(parents=True)
        xmi.write_bytes(content)
        target = root / "S0-M4-g0.json"
        target.parent.mkdir(parents=True)
        target.write_text(json.dumps({"metadata": {"configuration": {"referentielSha256": hashlib.sha256(content).hexdigest()}}}),
                          encoding="utf-8")
        done, detail = L.compress_referential("E3G2-blanc", "M4", "S0-M4-g0", target)
        self.assertTrue(done, detail)
        self.assertFalse(xmi.exists())
        self.assertEqual(C.referential_sha256(xmi), hashlib.sha256(content).hexdigest())
        # Empreinte du run différente : refus, original conservé, aucune archive.
        other = self.work / "runs-E3G2-blanc-M4" / "S0-M4-g1.xmi"
        other.write_bytes(content.replace(b"rejected", b"confirmed"))
        target.write_text(json.dumps({"metadata": {"configuration": {"referentielSha256": hashlib.sha256(content).hexdigest()}}}),
                          encoding="utf-8")
        done, detail = L.compress_referential("E3G2-blanc", "M4", "S0-M4-g1", target)
        self.assertFalse(done)
        self.assertIn("compression refusée", detail)
        self.assertTrue(other.exists())
        self.assertFalse(C.gz_path(other).exists())
        # Sortie sans empreinte : refus aussi.
        target.write_text(json.dumps({"metadata": {"configuration": {}}}), encoding="utf-8")
        self.assertFalse(L.compress_referential("E3G2-blanc", "M4", "S0-M4-g1", target)[0])
        self.assertIn("E2G2v2-blanc", L.NOT_COMPRESSED)
        self.assertIn("E2G2", L.NOT_COMPRESSED)
        self.assertNotIn("E3G2-blanc", L.NOT_COMPRESSED)


if __name__ == "__main__":
    unittest.main(verbosity=1)
