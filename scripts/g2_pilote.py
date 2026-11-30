"""G2.5 : réglage de la génération 2 sur 2013 (étape 5 de docs/generation2-plan.md). Aucune fenêtre de 2014 n'est lue (g2.lastCycle = 8).

Usage (depuis la racine) :
    python -I scripts/g2_pilote.py seuils   lit results/G2/pilote/S0-M0-g0.json, écrit les seuils dans config/g2.json
    python -I scripts/g2_pilote.py couts    lit results/G2/pilote-couts/S0-M0-g0.json, écrit le coût dans config/g2.json

Seuils : la chaîne d'E3 est translatée par famille. θ_acc de la position 2 est la médiane de q des candidats de la famille, arrondie à 0,01 ;
θ_rej = θ_acc − 0,35, comme θ0 ; la position 1 baisse θ_acc de 0,05 ; la position 3 monte θ_acc de 0,05 et θ_rej de 0,10, comme la chaîne
d'E3 ; q_min^f = θ_rej de la position 2. Le seuil de validité vaut θ_acc de la famille logique en position 1 : une connaissance reste
valide si elle tient au-dessus du seuil d'entrée le plus souple.
Coût (C6-1), en secondes : a_L = temps d'apprentissage / travail ; a_V = temps de réinjection / tests demandés, maintenance comprise ;
a_J = 10 × a_V, faute de justifications en nombre suffisant. Le coût a priori est la moyenne par cycle sur le pilote. B = 0,4 × Σ a priori +
maintenance moyenne : sans ce dernier terme, la maintenance absorberait tout le budget.
Sortie : results/G2/G2.5.json.

E3G2 (section 4 de docs/G2-criteres.md, décision 4 du 08/11/2026) :
    python -I scripts/g2_pilote.py couts-e3g2 <run.json>
calcule les mêmes grandeurs (même dérivation que « couts ») sur un run M0 de 2013 avec les lots d'E3G2, sans rien écrire dans
config/g2.json : coefficients du coût et budget seulement ; q_min^f et seuils de famille inchangés (ils ne dépendent pas des coûts).
Le run doit avoir 8 cycles (garde g2.lastCycle = 8). Sortie : results/G2/E3G2-reglage.json, avec les valeurs actuelles en regard ;
si le fichier commande.txt est à côté du run, la commande de lancement y est recopiée.

    python -I scripts/g2_pilote.py maintenance-e3g2 <run M4.json> [...]
D5-29 (décision de l'auteur du 08/11/2026) : refait le terme de maintenance de B par la règle de G2.5 (B = 0,4 × Σ coûts a priori +
maintenance moyenne), mesuré sur les runs M4 de 2013 du premier essai à blanc d'E3G2 au lieu du pilote M0 : maintenance moyenne par
cycle, M_t = a_V · tests + a_J · justifications de l'étape 1, sur tous les cycles des runs donnés. Coûts a priori, a_L, a_V et a_J
inchangés (clé e3g2). Une seule itération : les runs ont tourné sous l'ancien B, sans recherche de point fixe. Le script refuse un run
qui n'est pas M4 sur 8 cycles, ou dont le budget n'est pas celui de la clé (pour ne pas appliquer deux fois). Il écrit le nouveau budget
dans la clé e3g2 de config/g2.json, avec sa source et son empreinte, et la dérivation dans results/G2/E3G2-reglage-maintenance.json.
"""
import collections
import datetime
import json
import pathlib
import statistics
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
CONFIG = ROOT / "config/g2.json"
OUT = ROOT / "results/G2/G2.5.json"


def clip(x):
    return round(min(1.0, max(0.0, x)), 2)


def load(path):
    return json.loads((ROOT / path).read_text(encoding="utf-8"))


def thresholds(config):
    run = load("results/G2/pilote/S0-M0-g0.json")
    families = collections.defaultdict(list)
    for r in run["g2Pilot"]:
        families[r["family"]].append(r)
    chain, qmin, summary = {}, {}, {}
    for f, rows in sorted(families.items()):
        q = [r["quality"] for r in rows]
        acc = clip(statistics.median(q))
        rej = clip(acc - 0.35)
        chain[f] = [[rej, clip(acc - 0.05)], [rej, acc], [clip(rej + 0.10), clip(acc + 0.05)]]
        qmin[f] = rej
        assertions = sum(r.get("assertions", 0) for r in rows)
        summary[f] = {"candidats": len(q), "qMin": min(q), "qMediane": statistics.median(q), "qMax": max(q), "assertions": assertions,
                      "precisionAssertions": sum(r.get("assertionsCorrect", 0) for r in rows) / assertions if assertions else None,
                      "valides": {k: sum(1 for r in rows if r.get(k)) for k in ("valid", "valid60", "valid66", "valid70")},
                      "evalues": sum(1 for r in rows if r.get("valid") is not None)}
    config.update(seuilsParFamille=chain, qMinParFamille=qmin, seuilValidite=chain["logical"][0][1])
    return {"source": "results/G2/pilote/S0-M0-g0.json", "commitPilote": run["metadata"]["gitCommit"], "familles": summary,
            "seuilsParFamille": chain, "qMinParFamille": qmin, "seuilValidite": config["seuilValidite"], "resumePilote": run["summary"]}


def costs(config):
    run = load("results/G2/pilote-couts/S0-M0-g0.json")
    values = derive_costs(run, config["attributsLus"])
    config.update(coutApprentissage=values["a_L"], coutTest=values["a_V"], coutJustification=values["a_J"], coutAPriori=values["coutAPriori"],
                  budget=round(values["budget"], 4))
    return {"source": "results/G2/pilote-couts/S0-M0-g0.json", "commitPilote": run["metadata"]["gitCommit"], **values}


def derive_costs(run, attributes):
    """Coefficients du coût (C6-1), coûts a priori, maintenance moyenne et budget (C6-2) d'un run M0 sur 2013."""
    cycles = run["cycles"]
    rows = {}
    seen = 0
    for c in cycles:
        rows[c["cycle"]] = seen  # inscriptions des fenêtres antérieures, comme proxyCost
        seen += c["inscriptions"]
    learning, reinjection, tests, justifications, work = 0.0, 0.0, 0, 0, 0.0
    per = collections.defaultdict(lambda: [0.0, 0, 0])
    for c in cycles:
        tests += c["maintenance"]["tests"]
        justifications += c["maintenance"]["justifications"]
        reinjection += c["e37"]["reinjectionSeconds"]
        for s, m in c["strategies"].items():
            u = attributes.get(s, 1) * rows[c["cycle"]]
            learning += m["learningCpuSeconds"]
            work += u
            tests += m["testsRequested"]
            justifications += m["justifications"]
            per[s][0] += u
            per[s][1] += m["testsRequested"]
            per[s][2] += m["justifications"]
    a_l, a_v = learning / work, reinjection / tests
    a_j = 10 * a_v
    n = len(cycles)
    apriori = {s: round((a_l * x[0] + a_v * x[1] + a_j * x[2]) / n, 4) for s, x in sorted(per.items())}
    maintenance = sum(a_v * c["maintenance"]["tests"] + a_j * c["maintenance"]["justifications"] for c in cycles) / n
    budget = 0.4 * sum(apriori.values()) + maintenance
    return {"a_L": a_l, "a_V": a_v, "a_J": a_j,
            "tests": tests, "justifications": justifications, "secondesReinjection": reinjection, "secondesApprentissage": learning,
            "coutAPriori": apriori, "maintenanceMoyenne": maintenance, "budget": budget,
            "reinjectionParCycle": [round(c["e37"]["reinjectionSeconds"]) for c in cycles]}


def costs_e3g2(path):
    """Coûts et budget proposés pour E3G2, sans modifier la configuration (l'auteur valide avant)."""
    import hashlib
    source = pathlib.Path(path)
    run = json.loads(source.read_text(encoding="utf-8"))
    cycles = [c["cycle"] for c in run["cycles"]]
    conf = run["metadata"]["configuration"]
    if conf["cycles"] != 8 or max(cycles) > 8 or conf["method"] != "M0":
        raise SystemExit(f"{path} : run M0 de 2013 attendu (8 cycles), lu {conf['method']} sur les cycles {cycles}")
    config = json.loads(CONFIG.read_text(encoding="utf-8"))
    values = derive_costs(run, config["attributsLus"])
    command = source.parent / "commande.txt"
    current = {k: config[k] for k in ("coutApprentissage", "coutTest", "coutJustification", "coutAPriori", "budget")}
    proposed = {"coutApprentissage": values["a_L"], "coutTest": values["a_V"], "coutJustification": values["a_J"],
                "coutAPriori": values["coutAPriori"], "budget": round(values["budget"], 4)}
    dirty = subprocess.run(["git", "status", "--porcelain"], cwd=ROOT, capture_output=True, text=True).stdout.strip()
    out = {"experience": "E3G2-reglage", "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
           "commit": subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip(),
           "gitStatus": dirty, "python": sys.version.split()[0], "script": "scripts/g2_pilote.py couts-e3g2",
           "criteres": "section 4 de docs/G2-criteres.md (D5-26), décision 4 du 08/11/2026",
           "source": source.as_posix(), "sourceSha256": hashlib.sha256(source.read_bytes()).hexdigest(),
           "commitPilote": run["metadata"]["gitCommit"], "pilotWorkingTreeModified": run["metadata"]["gitWorkingTreeModified"],
           "lancement": command.read_text(encoding="utf-8").strip() if command.exists() else None,
           "garde2013": {"cycles": cycles, "lastCycle": 8},
           "derivation": "a_L = temps CPU d'apprentissage / Σ lignes × attributs lus ; a_V = secondes de réinjection / tests demandés, "
                         "maintenance comprise ; a_J = 10 × a_V ; coût a priori = moyenne par cycle de a_L·u + a_V·v + a_J·j ; "
                         "B = 0,4 × Σ coûts a priori + maintenance moyenne (C6-1, C6-2 ; même règle que G2.5)",
           "propose": proposed, "actuel": current,
           "rapport": {"budget": proposed["budget"] / current["budget"], "coutTest": proposed["coutTest"] / current["coutTest"],
                       "coutApprentissage": proposed["coutApprentissage"] / current["coutApprentissage"]},
           "inchanges": {"qMinParFamille": config["qMinParFamille"], "seuilsParFamille": config["seuilsParFamille"],
                         "motif": "q_min^f = θ_rej de la position 2 (règle des seuils) : ne dépend pas des coûts"},
           "mesures": values, "resumePilote": run["summary"], "configurationModifiee": False}
    target = ROOT / "results/G2/E3G2-reglage.json"
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return out


def maintenance_e3g2(paths):
    """D5-29 : terme de maintenance de B mesuré sur les runs M4 de 2013 ; écrit le budget dans la clé e3g2 (règle de G2.5 inchangée)."""
    import hashlib
    raw = CONFIG.read_bytes().decode("utf-8")
    crlf = "\r\n" in raw
    config = json.loads(raw)
    key = config["e3g2"]
    a_v, a_j = key["coutTest"], key["coutJustification"]
    runs, per_cycle = [], []
    for p in paths:
        source = pathlib.Path(p)
        run = json.loads(source.read_text(encoding="utf-8"))
        conf = run["metadata"]["configuration"]
        if conf["method"] != "M4" or conf["cycles"] != 8 or max(c["cycle"] for c in run["cycles"]) > 8:
            raise SystemExit(f"{p} : run M4 de 2013 attendu (8 cycles)")
        if conf["budget"] != key["budget"]:
            raise SystemExit(f"{p} : budget du run {conf['budget']}, clé e3g2 {key['budget']} : déjà appliqué, ou run d'une autre configuration")
        m = [a_v * c["maintenance"]["tests"] + a_j * c["maintenance"]["justifications"] for c in run["cycles"]]
        per_cycle += m
        runs.append({"run": source.as_posix(), "sha256": hashlib.sha256(source.read_bytes()).hexdigest(),
                     "gitCommit": run["metadata"]["gitCommit"], "gitWorkingTreeModified": run["metadata"]["gitWorkingTreeModified"],
                     "maintenanceParCycle": m, "testsParCycle": [c["maintenance"]["tests"] for c in run["cycles"]],
                     "justificationsParCycle": [c["maintenance"]["justifications"] for c in run["cycles"]], "moyenne": sum(m) / len(m),
                     "cyclesOuMaintenanceDepasseB": [c["cycle"] for c, x in zip(run["cycles"], m) if x > key["budget"]]})
    maintenance = sum(per_cycle) / len(per_cycle)
    apriori = sum(key["coutAPriori"].values())
    budget = 0.4 * apriori + maintenance
    out = {"experience": "E3G2-reglage-maintenance (D5-29)", "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
           "commit": subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip(),
           "script": "scripts/g2_pilote.py maintenance-e3g2", "python": sys.version.split()[0],
           "decision": "auteur, 08/11/2026 : « Oui, les trois » (K3-budget compte la maintenance ; terme de maintenance de B mesuré sous M4)",
           "regle": "B = 0,4 × Σ coûts a priori + maintenance moyenne par cycle (G2.5) ; M_t = a_V · tests + a_J · justifications",
           "iteration": "une seule : runs joués sous l'ancien B, sans recherche de point fixe ; la règle n'est pas changée pour faire passer K3-budget",
           "coefficients": {"coutTest": a_v, "coutJustification": a_j}, "sommeCoutsAPriori": apriori,
           "maintenancePiloteM0": json.loads((ROOT / "results/G2/E3G2-reglage.json").read_text(encoding="utf-8"))["mesures"]["maintenanceMoyenne"],
           "maintenanceMoyenneM4": maintenance, "budgetAvant": key["budget"], "budget": round(budget, 4), "runs": runs}
    target = ROOT / "results/G2/E3G2-reglage-maintenance.json"
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    key["budget"] = round(budget, 4)
    key["budgetSource"] = ("results/G2/E3G2-reglage-maintenance.json : terme de maintenance mesuré sur les runs M4 du premier essai à "
                           "blanc d'E3G2 (D5-29)")
    key["budgetSourceSha256"] = hashlib.sha256(target.read_bytes()).hexdigest()
    text = json.dumps(config, ensure_ascii=False, indent=2) + "\n"
    CONFIG.write_bytes((text.replace("\n", "\r\n") if crlf else text).encode("utf-8"))
    return out


def main():
    phase = sys.argv[1]
    if phase == "maintenance-e3g2":
        out = maintenance_e3g2(sys.argv[2:])
        print(json.dumps({k: out[k] for k in ("maintenancePiloteM0", "maintenanceMoyenneM4", "sommeCoutsAPriori", "budgetAvant", "budget")},
                         ensure_ascii=False))
        return
    if phase == "couts-e3g2":
        out = costs_e3g2(sys.argv[2])
        print(json.dumps({k: out[k] for k in ("propose", "actuel", "rapport")}, ensure_ascii=False)[:2500])
        return
    config = json.loads(CONFIG.read_text(encoding="utf-8"))
    out = json.loads(OUT.read_text(encoding="utf-8")) if OUT.exists() else {"experience": "G2.5"}
    out[phase] = thresholds(config) if phase == "seuils" else costs(config)
    out["date"] = datetime.datetime.now().isoformat(timespec="seconds")
    out["commit"] = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip()
    CONFIG.write_text(json.dumps(config, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    OUT.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(out[phase], ensure_ascii=False)[:1500])


if __name__ == "__main__":
    main()
