"""Épreuve du verrou de la machine (scripts/g2_verrou.py) : chaque cas fausse une condition et vérifie le refus, sans toucher au vrai
verrou (fichier temporaire, sondes remplacées). Usage : python -I scripts/test_g2_verrou.py. Python standard (unittest).
"""
import importlib.util
import json
import os
import pathlib
import tempfile
import unittest

SPEC = importlib.util.spec_from_file_location("verrou", pathlib.Path(__file__).resolve().parent / "g2_verrou.py")
V = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(V)

ALIVE = lambda pid: True
DEAD = lambda pid: False
NO_JVM = lambda: []
THREE_JVM = lambda: [101, 102, 103]


class VerrouTest(unittest.TestCase):

    def setUp(self):
        self.dir = tempfile.TemporaryDirectory()
        self.lock = pathlib.Path(self.dir.name) / "verrou.json"

    def tearDown(self):
        self.dir.cleanup()

    def take(self, holder="orchestrateur", pid=42, alive=ALIVE, jvms=NO_JVM, **kw):
        return V.take(self.lock, holder, kw.pop("phase", "campagne"), kw.pop("purpose", "E3G2"), pid=pid, alive=alive, jvms=jvms, **kw)

    def history(self):
        return [json.loads(x) for x in V.history_path(self.lock).read_text(encoding="utf-8").splitlines()]

    def test_free_machine(self):
        self.assertEqual(V.state(self.lock, ALIVE, NO_JVM)[0], V.FREE)

    def test_take_then_held_and_second_take_refused(self):
        entry = self.take(jvm=3)
        self.assertEqual((entry["par"], entry["pid"], entry["jvm"]), ("orchestrateur", 42, 3))
        self.assertEqual(V.state(self.lock, ALIVE, THREE_JVM)[0], V.HELD)
        with self.assertRaises(V.Refus):
            self.take(holder="Solutions E4", phase="creneau")

    def test_jvm_without_lock_is_not_free(self):
        self.assertEqual(V.state(self.lock, ALIVE, THREE_JVM)[0], V.JVM_WITHOUT_LOCK)
        with self.assertRaises(V.Refus):
            self.take(jvms=THREE_JVM)

    def test_adoption_needs_a_living_launcher(self):
        with self.assertRaises(V.Refus):
            self.take(jvms=THREE_JVM, adopt=True, alive=DEAD)
        with self.assertRaises(V.Refus):
            self.take(pid=None, jvms=THREE_JVM, adopt=True)
        entry = self.take(jvms=THREE_JVM, adopt=True)
        self.assertEqual(entry["jvmAdoptees"], [101, 102, 103])

    def test_adoption_never_overrides_a_lock(self):
        self.take()
        with self.assertRaises(V.Refus):
            self.take(holder="autre", jvms=THREE_JVM, adopt=True)

    def test_only_the_holder_releases(self):
        self.take()
        with self.assertRaises(V.Refus):
            V.release(self.lock, "Solutions E3")
        V.release(self.lock, "orchestrateur")
        self.assertFalse(self.lock.exists())
        with self.assertRaises(V.Refus):
            V.release(self.lock, "orchestrateur")

    def test_dead_pid_makes_the_lock_stale_and_blocks(self):
        self.take()
        self.assertEqual(V.state(self.lock, DEAD, NO_JVM)[0], V.STALE)
        with self.assertRaises(V.Refus):
            self.take(holder="autre", alive=DEAD)

    def test_stale_release_only_when_dead_and_with_reason(self):
        self.take()
        with self.assertRaises(V.Refus):
            V.release_stale(self.lock, "orchestrateur", "plantage", alive=ALIVE)
        with self.assertRaises(V.Refus):
            V.release_stale(self.lock, "orchestrateur", "", alive=DEAD)
        V.release_stale(self.lock, "orchestrateur", "lanceur arrêté", alive=DEAD)
        self.assertFalse(self.lock.exists())

    def test_lock_without_pid_is_held_until_released(self):
        self.take(pid=None, phase="creneau")
        self.assertEqual(V.state(self.lock, DEAD, NO_JVM)[0], V.HELD)
        with self.assertRaises(V.Refus):
            V.release_stale(self.lock, "orchestrateur", "motif", alive=DEAD)

    def test_atomic_creation_refuses_a_concurrent_lock(self):
        # Simule une autre session qui écrit le fichier entre l'examen de l'état et la création.
        original = V.state
        def racing(lock, alive, jvms):
            result = original(lock, alive, jvms)
            lock.write_text('{"par": "autre"}', encoding="utf-8")
            return result
        V.state = racing
        try:
            with self.assertRaises(V.Refus):
                self.take()
        finally:
            V.state = original
        self.assertEqual(json.loads(self.lock.read_text(encoding="utf-8"))["par"], "autre")

    def test_unknown_phase_and_missing_fields_refused(self):
        with self.assertRaises(V.Refus):
            self.take(phase="sieste")
        with self.assertRaises(V.Refus):
            self.take(holder="")

    def test_history_records_every_action(self):
        self.take()
        V.release(self.lock, "orchestrateur")
        self.assertEqual([h["action"] for h in self.history()], ["prendre", "rendre"])

    def test_command_line_exit_codes(self):
        os.environ["G2_VERROU"] = str(self.lock)
        try:
            original = V.java_pids, V.pid_alive
            V.java_pids, V.pid_alive = NO_JVM, ALIVE
            self.assertEqual(V.main(["x", "prendre", "--par", "orchestrateur", "--phase", "creneau", "--objet", "test"]), 0)
            self.assertEqual(V.main(["x", "prendre", "--par", "autre", "--phase", "creneau", "--objet", "test"]), 1)
            self.assertEqual(V.main(["x", "rendre", "--par", "autre"]), 1)
            self.assertEqual(V.main(["x", "rendre", "--par", "orchestrateur"]), 0)
        finally:
            V.java_pids, V.pid_alive = original
            del os.environ["G2_VERROU"]


if __name__ == "__main__":
    unittest.main(verbosity=1)
