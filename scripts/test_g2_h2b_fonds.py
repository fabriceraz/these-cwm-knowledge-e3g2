"""Épreuve de scripts/g2_h2b_fonds.py (D5-63, B3) sur un XMI construit : fond de s6 par cycle, cascade comptée seulement quand un objet
confirmé du fond est retiré au cycle où l'objet de s6, confirmé, est rétrogradé ; renvoi faux d'une décision refusé.

Usage : python -I scripts/test_g2_h2b_fonds.py. Python standard (unittest).
"""
import importlib.util
import io
import pathlib
import sys
import unittest

SPEC = importlib.util.spec_from_file_location("fonds", pathlib.Path(__file__).resolve().parent / "g2_h2b_fonds.py")
F = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(F)


def xmi(decisions, background="s1a-1-1"):
    """Racine à trois objets : règle s1a-1-1 (rang 0), lot s6a-1-A (rang 1), décisions ensuite."""
    rows = [
        '<acquiredExplicit:AcquiredKnowledge name="s1a-1-1"><provenance cycle="1"><taggedValue tag="reinjection:background" value=""/>'
        '</provenance></acquiredExplicit:AcquiredKnowledge>',
        f'<acquiredExplicit:AcquiredKnowledge name="s6a-1-A"><provenance cycle="1"><taggedValue tag="reinjection:background" '
        f'value="{background}"/></provenance></acquiredExplicit:AcquiredKnowledge>']
    for name, ref, cycle, status, reason in decisions:
        rows.append(f'<reinjection:ReinjectionDecision name="{name}" knowledge="{ref}" cycle="{cycle}" status="{status}" reason="{reason}"/>')
    text = ('<xmi:XMI xmlns:xmi="http://www.omg.org/XMI" xmlns:acquiredExplicit="a" xmlns:reinjection="r">' + "".join(rows)
            + "</xmi:XMI>")
    return io.BytesIO(text.encode("utf-8"))


CONFIRMED = [("dec-s1a-1-1@1", "/0", 1, "confirmed", "accepted"), ("dec-s6a-1-A@1", "/1", 1, "confirmed", "accepted")]


class Fonds(unittest.TestCase):
    def test_cascade_comptee(self):
        d = CONFIRMED + [("dec-s1a-1-1@2", "/0", 2, "rejected", "invalidated"), ("dec-s6a-1-A@2", "/1", 2, "tentative", "demoted")]
        cycles = F.analyse(*F.read(xmi(d)))
        self.assertEqual(cycles["1"]["fondS6"], ["s1a-1-1"])
        self.assertEqual(cycles["2"]["cascades"], 1)

    def test_sans_fond_pas_de_cascade(self):
        d = CONFIRMED + [("dec-s1a-1-1@2", "/0", 2, "rejected", "invalidated"), ("dec-s6a-1-A@2", "/1", 2, "tentative", "demoted")]
        cycles = F.analyse(*F.read(xmi(d, background="")))
        self.assertEqual(cycles["1"]["fondS6"], [])
        self.assertEqual(sum(c["cascades"] for c in cycles.values()), 0)

    def test_retrait_a_un_autre_cycle(self):
        d = CONFIRMED + [("dec-s1a-1-1@3", "/0", 3, "rejected", "invalidated"), ("dec-s6a-1-A@2", "/1", 2, "tentative", "demoted")]
        cycles = F.analyse(*F.read(xmi(d)))
        self.assertEqual(sum(c["cascades"] for c in cycles.values()), 0)

    def test_renvoi_faux_refuse(self):
        with self.assertRaises(SystemExit):
            F.analyse(*F.read(xmi([("dec-s1a-1-1@1", "/1", 1, "confirmed", "accepted")])))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    unittest.main(verbosity=1)
