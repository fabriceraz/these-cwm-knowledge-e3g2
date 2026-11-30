"""Profils mesurés des stratégies, au format des hypothèses de spec/simulateur-reference/simuler.py (section 6.6),
et rejeu de l'illustration avec ces valeurs (docs/livrable-E3.md ; écart D3-27).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_profils_mesures.py

Sources :
- runs M0 instrumentés d'E3.8a (results/E3/E3.8a/runs) : toutes les stratégies sont exécutées à chaque cycle, et leurs
  critères (C_coh, C_cov, C_stab, C_cost) sont enregistrés par cycle ; séries du capteur (identiques sous toutes les
  méthodes, prop. 6.2, E3.5) ;
- runs M4 d'E3.3 (results/E3/E3.3/runs) : indicateurs de réglage d_t et e_t sous la gouvernance.
Fenêtre de l'illustration : dix cycles, de c* − 4 à c* + 5 (cycles 5 à 14), pour que la série désaisonnalisée du capteur
y_t = x_t − x_{t−4} (D3-7) soit définie à chaque cycle ; la dérive tombe au cinquième cycle de la fenêtre. Les six
stratégies de l'illustration sont représentées par s1a, s2, s3, s4a, s5 et s6a (variantes de M1 pour les familles
à deux variantes). Médianes sur les graines (et sur les cycles de la période pour les profils).
Sorties : results/E3/profils-mesures/ (profils-mesures.json, hypotheses-S<k>.py, rejeu-S<k>/, rejouer.py).
"""
import datetime
import json
import math
import pathlib
import statistics
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"
OUT = E3 / "profils-mesures"
SIMULATOR = ROOT / "spec" / "simulateur-reference" / "simuler.py"
C_STAR = 9
PERIOD = 4
WINDOW = list(range(C_STAR - 4, C_STAR + 6))          # cycles 5 à 14
T_DERIVE = WINDOW.index(C_STAR) + 1                   # position de c* dans la fenêtre (1-indexée)
SCENARIOS = ["S0", "S1", "S2", "S3", "S4", "S5"]
STRATEGIES = ["s1a", "s1b", "s2", "s3", "s4a", "s4b", "s5", "s6a", "s6b"]
REPRESENTATIVES = {"s1": "s1a", "s2": "s2", "s3": "s3", "s4": "s4a", "s5": "s5", "s6": "s6a"}
# Concepts cibles d'E3 (docs/E3-criteres.md, D3-5) et leurs codes dans le format du simulateur.
TARGETS = {"ES": "EtudiantASuivre", "EA": "EtudiantActif", "AB": "EnAbandon", "DI": "Diplome",
           "EE": "EvaluationEchouee", "MO": "Module", "PR": "Programme"}
SERIES = {"PI_ES": "pi:EtudiantASuivre", "PI_EA": "pi:EtudiantActif", "NU": "nu:Etudiant"}
COVERAGE_SHARE = 0.5     # un concept est « couvert » s'il figure parmi les concepts retenus dans au moins la moitié
                         # des couples (graine, cycle) de la fenêtre


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def read(p):
    return json.loads(pathlib.Path(p).read_text(encoding="utf-8"))


def med(vals):
    vals = [v for v in vals if v is not None]
    return statistics.median(vals) if vals else None


def runs(directory, method):
    out = {}
    for p in sorted(directory.glob(f"*-{method}-g*.json")):
        parts = p.stem.split("-")
        if len(parts) != 3:          # répliques du témoin A/A (-r1) exclues
            continue
        s, m, g = parts
        if m == method:
            out[(s, int(g[1:]))] = p
    return out


def profiles(scenario, m0):
    seeds = sorted(g for (s, g) in m0 if s == scenario)
    data = {g: {c["cycle"]: c for c in read(m0[(scenario, g)])["cycles"]} for g in seeds}
    out = {}
    for st in STRATEGIES:
        def crit(key, cycles):
            return [data[g][t]["e38a"]["criteria"][st][key] for g in seeds for t in cycles
                    if st in data[g][t]["e38a"]["criteria"]]
        before = [t for t in WINDOW if t < C_STAR]
        after = [t for t in WINDOW if t >= C_STAR]
        presence = {}
        for code, concept in TARGETS.items():
            hits = [concept in data[g][t]["strategies"][st]["retainedConcepts"] for g in seeds for t in WINDOW
                    if st in data[g][t]["strategies"]]
            presence[code] = sum(hits) / len(hits) if hits else 0.0
        calls = [data[g][t]["strategies"][st]["reasonerCalls"] for g in seeds for t in WINDOW]
        out[st] = {"cost": med(crit("cost", WINDOW)), "reasonerCallsMedian": med(calls),
                   "covers": sorted(c for c, v in presence.items() if v >= COVERAGE_SHARE),
                   "coveragePresence": presence,
                   "before": {"coherence": med(crit("coherence", before)), "stability": med(crit("stability", before))},
                   "after": {"coherence": med(crit("coherence", after)), "stability": med(crit("stability", after))},
                   "stabilityUndefinedShare": {
                       "before": sum(v is None for v in crit("stability", before)) / max(1, len(crit("stability", before))),
                       "after": sum(v is None for v in crit("stability", after)) / max(1, len(crit("stability", after)))}}
    raw = {name: [med(data[g][t]["sensor"].get(key) for g in seeds) for t in range(1, 17)]
           for name, key in SERIES.items()}
    deseasonalized = {name: [med((data[g][t]["sensor"].get(key) - data[g][t - PERIOD]["sensor"].get(key))
                                 for g in seeds if data[g][t]["sensor"].get(key) is not None
                                 and data[g][t - PERIOD]["sensor"].get(key) is not None) for t in WINDOW]
                      for name, key in SERIES.items()}
    return seeds, out, raw, deseasonalized


def indicators(scenario, m4):
    seeds = sorted(g for (s, g) in m4 if s == scenario)
    data = {g: {c["cycle"]: c for c in read(m4[(scenario, g)])["cycles"]} for g in seeds}
    return ({"D": [med(data[g][t]["policyIndicators"]["d"] for g in seeds) for t in WINDOW],
             "E": [med(data[g][t]["policyIndicators"]["e"] for g in seeds) for t in WINDOW]}, seeds)


def hypotheses(scenario, prof, deseasonalized, ind):
    """Valeurs au format des hypothèses de simuler.py, pour les six stratégies de l'illustration."""
    h = {"T": len(WINDOW), "T_DERIVE": T_DERIVE, "STRATS": list(REPRESENTATIVES),
         "CIBLES": list(TARGETS), "NOMS_CIBLES": dict(TARGETS),
         "COUT": {}, "COUVRE": {}, "AVANT": {}, "APRES": {}, "undefinedStability": []}
    for s, st in REPRESENTATIVES.items():
        p = prof[st]
        h["COUT"][s] = round(p["cost"], 4)
        h["COUVRE"][s] = p["covers"]
        for key, phase in (("AVANT", "before"), ("APRES", "after")):
            coh, stab = p[phase]["coherence"], p[phase]["stability"]
            if stab is None:
                # Aucune classe retenue sur la période : C_stab non défini (le contrôleur reporte alors le poids
                # de la stabilité) ; le format du simulateur exige un nombre : 0, signalé.
                h["undefinedStability"].append(f"{s} ({st}) {phase}")
                stab = 0.0
            h[key][s] = [round(coh, 4), round(stab, 4)]
    for name in SERIES:
        h[name] = [round(v, 4) for v in deseasonalized[name]]
    h["D"] = [round(v, 4) for v in ind["D"]]
    h["E"] = [round(v, 4) for v in ind["E"]]
    return h


def python_fragment(scenario, h):
    lines = [f"# Hypothèses MESURÉES de l'illustration (section 6.6), scénario {scenario} d'E3.",
             "# Généré par scripts/e3_profils_mesures.py — ne pas modifier à la main.",
             f"# Fenêtre : cycles {WINDOW[0]} à {WINDOW[-1]} d'E3 (t = 1 … {len(WINDOW)}), dérive au cycle c* = {C_STAR}"
             f" (t = {T_DERIVE}) ; stratégies : " + ", ".join(f"{s} = {st}" for s, st in REPRESENTATIVES.items()) + ".",
             "# Séries du capteur : y_t = x_t − x_{t−4} (D3-7) ; d_t, e_t : médianes de M4 ; profils : médianes de M0.",
             f"T = {h['T']}", f"T_DERIVE = {h['T_DERIVE']}", f"STRATS = {h['STRATS']!r}", f"CIBLES = {h['CIBLES']!r}",
             f"NOMS_CIBLES = {h['NOMS_CIBLES']!r}", f"COUT = {h['COUT']!r}",
             "COUVRE = {" + ", ".join(f"{s!r}: {set(v)!r}" if v else f"{s!r}: set()" for s, v in h["COUVRE"].items()) + "}",
             "AVANT = {" + ", ".join(f"{s!r}: {tuple(v)!r}" for s, v in h["AVANT"].items()) + "}",
             "APRES = {" + ", ".join(f"{s!r}: {tuple(v)!r}" for s, v in h["APRES"].items()) + "}",
             f"PI_ES = {h['PI_ES']!r}", f"NU = {h['NU']!r}", f"PI_EA = {h['PI_EA']!r}", f"D = {h['D']!r}",
             f"E = {h['E']!r}"]
    if h["undefinedStability"]:
        lines.insert(4, "# C_stab non défini (aucune classe retenue), remplacé par 0 : " + "; ".join(h["undefinedStability"]))
    return "\n".join(lines) + "\n"


REPLAY = '''"""Rejoue l'illustration de la section 6.6 avec des hypothèses mesurées.

Usage : python -I rejouer.py hypotheses-S2.py chemin/vers/simuler.py dossier-de-sortie
Le simulateur est exécuté tel quel ; seules ses hypothèses de scénario (profils, séries du capteur, indicateurs de
réglage, nombre de cycles, cycle de la dérive, concepts cibles) sont remplacées par celles du fichier donné.
"""
import os
import sys


def rejouer(hypotheses, simulateur, sortie):
    ns = {"__name__": "simuler_mesure", "__file__": os.path.abspath(simulateur)}
    with open(simulateur, encoding="utf-8") as f:
        exec(compile(f.read(), simulateur, "exec"), ns)
    with open(hypotheses, encoding="utf-8") as f:
        exec(compile(f.read(), hypotheses, "exec"), ns)
    os.makedirs(sortie, exist_ok=True)
    ns["OUT"] = sortie
    captured = {}
    original = ns["ecrire"]

    def ecrire(lignes, evals, indices):
        captured["lignes"] = lignes
        original(lignes, evals, indices)

    ns["ecrire"] = ecrire
    ns["main"]()
    return captured["lignes"]


if __name__ == "__main__":
    rejouer(*sys.argv[1:4])
'''


def main():
    m0 = runs(E3 / "E3.8a" / "runs", "M0")
    m4 = runs(E3 / "E3.3" / "runs", "M4")
    if not m0 or not m4:
        sys.exit("runs M0 instrumentés (E3.8a) ou runs M4 (E3.3) absents")
    OUT.mkdir(exist_ok=True)
    (OUT / "rejouer.py").write_text(REPLAY, encoding="utf-8")
    sys.path.insert(0, str(OUT))
    import rejouer  # noqa: E402  (module écrit ci-dessus)
    result = {"metadata": {"experiment": "E3/profils-mesures",
                           "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
                           "gitCommit": git("rev-parse", "HEAD"),
                           "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
                           "sources": ["results/E3/E3.8a/runs (M0 instrumenté)", "results/E3/E3.3/runs (M4)"],
                           "simulator": "spec/simulateur-reference/simuler.py",
                           "window": WINDOW, "cStar": C_STAR, "tDerive": T_DERIVE,
                           "representatives": REPRESENTATIVES, "coverageShare": COVERAGE_SHARE,
                           "note": "profils mesurés (médianes) ; les paramètres du simulateur (w, B, η, ξ, γ, PH, ε, h) "
                                   "sont ceux de la section 6.6, inchangés ; écart D3-27"},
              "scenarios": {}}
    for sc in SCENARIOS:
        seeds, prof, raw, des = profiles(sc, m0)
        ind, seeds4 = indicators(sc, m4)
        h = hypotheses(sc, prof, des, ind)
        frag = OUT / f"hypotheses-{sc}.py"
        frag.write_text(python_fragment(sc, h), encoding="utf-8")
        lignes = rejouer.rejouer(str(frag), str(SIMULATOR), str(OUT / f"rejeu-{sc}"))
        executions = {s: sum(1 for l in lignes if s in l["S"]) for s in REPRESENTATIVES}
        result["scenarios"][sc] = {
            "seedsM0": seeds, "seedsM4": seeds4, "profiles": prof, "sensorRaw": raw, "sensorDeseasonalized": des,
            "tuningIndicators": ind, "hypotheses": h,
            "replay": {"firstAlarm": next((l["t"] for l in lignes if l["A"]), None),
                       "alarms": [l["t"] for l in lignes if l["A"]],
                       "tightenings": [l["t"] for l in lignes if l["regle"] == "durcir"],
                       "relaxations": [l["t"] for l in lignes if l["regle"] == "relâcher"],
                       "executions": executions,
                       "executionsBefore": {s: sum(1 for l in lignes if s in l["S"] and l["t"] < T_DERIVE)
                                            for s in REPRESENTATIVES},
                       "executionsAfter": {s: sum(1 for l in lignes if s in l["S"] and l["t"] >= T_DERIVE)
                                           for s in REPRESENTATIVES},
                       "cost": sum(l["cout"] for l in lignes),
                       "configurations": [sorted(l["S"]) for l in lignes]}}
    (OUT / "profils-mesures.json").write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    for sc, v in result["scenarios"].items():
        r = v["replay"]
        print(f"[profils] {sc} : première alarme {r['firstAlarm']}, exécutions {r['executions']}, coût {r['cost']:.2f}")


if __name__ == "__main__":
    main()
