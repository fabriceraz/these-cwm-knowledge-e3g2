"""Tests de scripts/g2_q4v.py (Q4v d'E3G2, section 4 de docs/G2-criteres.md, D5-26). Ils peuvent échouer : un objet faux doit faire
baisser Q4v, un objet valide le faire monter, un cycle sans objet évaluable compter 0, et Q4v doit récompenser le volume valide.

Usage : python -I scripts/test_g2_q4v.py [<module à tester>]   (par défaut scripts/g2_q4v.py ; l'argument sert aux mutants)
"""
import importlib.util
import pathlib
import sys
import unittest

TARGET = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else pathlib.Path(__file__).resolve().parent / "g2_q4v.py")
spec = importlib.util.spec_from_file_location("g2_q4v", TARGET)
q = importlib.util.module_from_spec(spec)
spec.loader.exec_module(q)


def run_json(per_cycle, cycles=16, kinds=None, horizon=2):
    """Sortie d'E3Run réduite à ce que lit g2_q4v."""
    pc = {str(t): {"valid": per_cycle.get(t, (0, 0))[0], "evaluated": per_cycle.get(t, (0, 0))[1]} for t in range(1, cycles + 1)}
    total = sum(e for _, e in per_cycle.values())
    kinds = kinds if kinds is not None else {"RULE": {"valid": sum(v for v, _ in per_cycle.values()), "evaluated": total}}
    return {"Q4": {"horizon": horizon, "perCycle": pc, "byKind": kinds}, "summary": {"Q4evaluated": total},
            "cycles": [{}] * cycles}


class Q4vTest(unittest.TestCase):

    def test_wilson_reference_values(self):
        # Intervalle de Wilson à 95 % de 8/10 : [0,490 ; 0,943] ; de 10/10 : borne basse 0,722.
        self.assertAlmostEqual(q.wilson(0.8, 10), 0.4902, places=4)
        self.assertAlmostEqual(q.wilson(1.0, 10), 0.7225, places=4)
        self.assertEqual(q.wilson(0.0, 0), 0.0)

    def test_value_is_weighted_by_evaluated(self):
        # Q4v = W(v/e, e) · e, sommé sur les cycles.
        value, _ = q.q4v({9: (8, 10), 12: (10, 10)})
        self.assertAlmostEqual(value, 10 * 0.49016 + 10 * 0.72247, places=3)

    def test_false_object_lowers(self):
        for e in range(1, 61):
            for v in range(1, e + 1):
                base, _ = q.q4v({9: (v, e), 10: (3, 4)})
                worse, _ = q.q4v({9: (v, e + 1), 10: (3, 4)})
                self.assertLess(worse, base, f"{v}/{e} puis {v}/{e + 1}")

    def test_valid_object_raises(self):
        for e in range(0, 60):
            for v in range(0, e + 1):
                base, _ = q.q4v({11: (v, e)})
                better, _ = q.q4v({11: (v + 1, e + 1)})
                self.assertGreater(better, base, f"{v}/{e} puis {v + 1}/{e + 1}")

    def test_rewards_valid_volume_not_inaction(self):
        self.assertGreater(q.q4v({9: (90, 100)})[0], q.q4v({9: (9, 10)})[0])
        self.assertGreater(q.q4v({9: (1, 1)})[0], q.q4v({})[0])

    def test_cycle_without_evaluable_object_counts_zero(self):
        value, detail = q.q4v({9: (0, 0)})
        self.assertEqual(value, 0.0)
        self.assertEqual(len(detail), 8)
        self.assertEqual(q.q4v({})[0], 0.0)
        with_empty, _ = q.q4v({9: (5, 6), 10: (0, 0)})
        self.assertEqual(with_empty, q.q4v({9: (5, 6)})[0])
        self.assertEqual([d["contribution"] for d in detail], [0.0] * 8)

    def test_only_cycles_9_to_16(self):
        base, _ = q.q4v({9: (5, 6), 16: (2, 2)})
        self.assertEqual(q.q4v({8: (50, 50), 9: (5, 6), 16: (2, 2), 17: (9, 9)})[0], base)
        self.assertGreater(base, q.q4v({9: (5, 6)})[0])

    def test_run_output_is_read_and_checked(self):
        per_cycle = {9: (8, 10), 12: (10, 10), 5: (3, 3)}
        self.assertAlmostEqual(q.from_run(run_json(per_cycle))[0], q.q4v(per_cycle)[0])
        with self.assertRaises(ValueError):  # prédictions dans Q4 : hors de Q4v
            q.from_run(run_json(per_cycle, kinds={"RULE": {"valid": 0, "evaluated": 20}, "ASSERTIONS": {"valid": 3, "evaluated": 3}}))
        with self.assertRaises(ValueError):  # correspondances
            q.from_run(run_json(per_cycle, kinds={"RULE": {"valid": 0, "evaluated": 20}, "CORRESPONDENCE": {"valid": 3, "evaluated": 3}}))
        with self.assertRaises(ValueError):
            q.from_run(run_json(per_cycle, horizon=3))
        with self.assertRaises(ValueError):  # run de 2013 seul : Q4v sur 9 à 16 non défini
            q.from_run(run_json({5: (3, 3)}, cycles=8))
        self.assertAlmostEqual(q.from_run(run_json({5: (3, 3)}, cycles=8), 1, 8)[0], 3 * q.wilson(1.0, 3))


if __name__ == "__main__":
    unittest.main(argv=[sys.argv[0]], verbosity=1)
