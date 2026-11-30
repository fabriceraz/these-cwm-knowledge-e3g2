"""Analyse du volet E2G2v2-I (docs/G2-inference-protocole.md, section 7.6 ; critères docs/G2-criteres-inference.md, gelés le 07/11/2026 et
révisés par D5-20 ; lectures de D5-46, décisions de l'auteur du 11/11/2026, registre lignes 128 et 129).

Modes (depuis la racine du dépôt, Python standard, lancé avec python -I) :
  python -I scripts/g2_inference.py horodater < sortie du lanceur > journal
      Recopie chaque ligne de l'entrée, précédée de l'heure de sa réception (secondes, horloge monotone) et d'une tabulation ; la
      première ligne est « <t>\t# début ». Sert à mesurer le temps des contrôles du pilote, que G2Inference n'enregistre pas.
  python -I scripts/g2_inference.py pilote [--entree <json>] [--journal <journal>] [--gc <journal GC>] [--sortie <json>]
      Lit results/G2/E2G2v2-inference-pilote.json. Décision 2 (registre, ligne 129) : T(N) = (1 + N) × 40 × (t̄_C0 + 2 t̄_C2), où t̄ est la
      moyenne sur les 8 états du pilote de la somme des trois opérations (A/A estimé comme C2), plus le temps des contrôles mesuré au
      pilote × 120/16 ; N = 10, ou 5 si T(10) > 8 h. Temps des contrôles (lecture de D5-46) : écart entre la première et la dernière ligne
      « contrôle » du journal, soit 15 contrôles, ramené à 16 (× 16/15). Avec --gc (journal -Xlog:gc du pilote) : pic du tas attendu
      pour la campagne et règle d'entrée en campagne (D5-46, options de JVM ; voir heap()). Sortie par défaut :
      results/G2/E2G2v2-inference-pilote-analyse.json.
  python -I scripts/g2_inference.py campagne [--entree <json>] [--sortie <json>]
      Lit results/G2/E2G2v2-inference.json et calcule KI-contrôle, KI-monotonie, KI-gain et KI-coût (KI-oracles retiré, D5-18). Sortie
      par défaut : results/G2/E2G2v2-inference-analyse.json.

Critères (campagne) :
  KI-contrôle  part des états valides (contrôles 1 à 4) par condition, sur 40 ; au moins 90 % pour chaque condition, sinon le volet est
               « non mesurable » (les autres grandeurs sont calculées et rapportées comme telles).
  KI-monotonie réponses perdues de C2 contre C0, sur les paires (graine, cycle) dont les deux états sont valides et cohérents avec A_t ;
               attendu 0 ; A/A contre C0 rapporté à part.
  KI-gain      réponses gagnées par concept (C2 contre C0, mêmes paires) ; précision des réponses gagnées jugées sur EtudiantASuivre et
               PreditARisque ; « non exercé » s'il n'y a aucune réponse gagnée.
  KI-coût      décision 1 (registre, ligne 128), par opération : r = médiane C2 / médiane C0 sur chaque paire valide (deux états valides,
               cohérents, mesurés) ; médiane des log r, IC à 95 % par bootstrap des paires (10 000 tirages, graine 20261107) ; plancher :
               mêmes grandeurs pour C2 contre A/A, effet « au-dessus du plancher » si |médiane log r| > |médiane log r_AA| ; Wilcoxon signé
               exact bilatéral sur les log r ; Holm sur {I-coh, I-cla, I-rea}, rapporté sans seuil de verdict.
Les états exclus (invalides, incohérents avec A_t, non mesurés) sont comptés par condition. Rien n'est écrit hors de --sortie.
"""
import datetime
import hashlib
import json
import math
import os
import pathlib
import random
import re
import statistics as st
import subprocess
import sys
import time

ROOT = pathlib.Path(__file__).resolve().parent.parent
CONDITIONS = ["C0", "C2", "AA"]
OPERATIONS = ["I-coh", "I-cla", "I-rea"]
JUDGED = ["EtudiantASuivre", "PreditARisque"]
CAMPAIGN, SCENARIO = "E2G2v2", "S2"
SEEDS, CYCLES, PILOT_CYCLES = list(range(10, 15)), list(range(9, 17)), list(range(1, 9))
CONTROL_SHARE = 0.90
BLOCKS, CAMPAIGN_STATES, PILOT_STATES = 40, 120, 16
LIMIT_MS = 8 * 3_600_000
N_FULL, N_REDUCED = 10, 5
BOOT_DRAWS, BOOT_SEED = 10_000, 20261107
ALPHA = 0.05
CONTROL_MARK = "[E2G2-I] contrôle "
# D5-48 : sous Windows, la JVM écrit le « ô » dans le jeu de caractères du système (cp1252) ; « horodater » lit l'entrée en UTF-8
# avec remplacement, si bien que le journal porte « contr\ufffdle ». Les deux graphies sont reconnues, et seulement elles.
CONTROL_MARKS = (CONTROL_MARK, "[E2G2-I] contr\ufffdle ")


# ---------------------------------------------------------------------------------------------------------------------- statistiques


def quantile(sorted_values, p):
    pos = p * (len(sorted_values) - 1)
    lo, hi = math.floor(pos), math.ceil(pos)
    return sorted_values[lo] + (sorted_values[hi] - sorted_values[lo]) * (pos - lo)


def average_ranks(values):
    order = sorted(range(len(values)), key=lambda i: values[i])
    ranks = [0.0] * len(values)
    i = 0
    while i < len(order):
        j = i
        while j + 1 < len(order) and values[order[j + 1]] == values[order[i]]:
            j += 1
        for k in range(i, j + 1):
            ranks[order[k]] = (i + j) / 2 + 1
        i = j + 1
    return ranks


def wilcoxon_exact_two_sided(diffs):
    """Wilcoxon signé exact, bilatéral : différences nulles écartées, rangs moyens pour les ex aequo, loi exacte de W+ conditionnelle aux
    rangs observés (dénombrement sur les rangs doublés, entiers) ; p = min(1, 2 · min(P(W+ ≤ w), P(W+ ≥ w)))."""
    d = [x for x in diffs if x != 0]
    n = len(d)
    if n == 0:
        return {"n": 0, "W+": 0.0, "p": 1.0}
    ranks = average_ranks([abs(x) for x in d])
    w = sum(r for r, x in zip(ranks, d) if x > 0)
    doubled = [round(2 * r) for r in ranks]
    counts = [0] * (sum(doubled) + 1)
    counts[0] = 1
    for v in doubled:
        for s in range(len(counts) - 1, v - 1, -1):
            counts[s] += counts[s - v]
    w2 = round(2 * w)
    low, high = sum(counts[:w2 + 1]), sum(counts[w2:])
    return {"n": n, "W+": w, "p": min(1.0, 2 * min(low, high) / 2 ** n)}


def holm(pvalues):
    """Holm : p ajustées, monotones ; ordre des égalités par la clé."""
    items = sorted(pvalues.items(), key=lambda kv: (kv[1], kv[0]))
    m, out, running = len(items), {}, 0.0
    for i, (k, p) in enumerate(items):
        running = max(running, min(1.0, (m - i) * p))
        out[k] = running
    return out


def bootstrap_median(values, seed=BOOT_SEED, draws=BOOT_DRAWS):
    """IC à 95 % de la médiane par bootstrap des paires (tirage avec remise), percentiles 2,5 et 97,5, générateur à graine fixe."""
    rng = random.Random(seed)
    stats = sorted(st.median(rng.choices(values, k=len(values))) for _ in range(draws))
    return [quantile(stats, 0.025), quantile(stats, 0.975)]


# ---------------------------------------------------------------------------------------------------------------------- lecture


def parse_key(key):
    condition, seed, cycle = key.split("/")
    return condition, int(seed[1:]), int(cycle)


def operation_sum(measure):
    return sum(measure[op]["median"] for op in OPERATIONS)


def measured(data):
    """État -> mesure, pour les états mesurés (les états incohérents n'ont qu'une ligne « mesure : incoherent »)."""
    return {m["etat"]: m for m in data.get("mesures", []) if all(op in m for op in OPERATIONS)}


def check_plan(data, mode):
    plan = data.get("plan", {})
    expected = {"campagne": CAMPAIGN, "scenario": SCENARIO, "oracleUnique": True}
    gaps = {k: data.get(k) for k, v in expected.items() if data.get(k) != v}
    if mode == "pilote":
        want = {"conditions": ["C0", "C2"], "graines": [SEEDS[0]], "cycles": [1, 8], "executions": 1, "echauffement": 0}
    else:
        want = {"conditions": CONDITIONS, "graines": SEEDS, "cycles": [9, 16], "echauffement": 1}
    gaps.update({f"plan.{k}": plan.get(k) for k, v in want.items() if plan.get(k) != v})
    return {"conforme": not gaps, "ecarts": gaps}


# ---------------------------------------------------------------------------------------------------------------------- pilote


def control_time_ms(journal_lines):
    """Temps des contrôles du pilote : de la première à la dernière ligne « contrôle » du journal horodaté, soit 15 contrôles, × 16/15."""
    times = []
    for line in journal_lines:
        stamp, _, text = line.partition("\t")
        if text.startswith(CONTROL_MARKS):
            times.append(float(stamp))
    if len(times) != PILOT_STATES:
        return None, f"{len(times)} lignes « contrôle » au lieu de {PILOT_STATES}"
    span = times[-1] - times[0]
    if span <= 0 or any(b < a for a, b in zip(times, times[1:])):
        return None, "horodatage inutilisable (lignes reçues d'un bloc ou dans le désordre)"
    return span * 1000 * PILOT_STATES / (PILOT_STATES - 1), "mesuré"


def pilot(data, journal_lines=None):
    if data.get("mode") != "pilote":
        raise SystemExit(f"entrée de mode {data.get('mode')!r}, « pilote » attendu")
    m = measured(data)
    means, counts = {}, {}
    for cond in ("C0", "C2"):
        sums = [operation_sum(m[k]) for k in sorted(m) if parse_key(k)[0] == cond]
        counts[cond] = len(sums)
        means[cond] = st.fmean(sums) if sums else None
    controls, how = (None, "journal absent") if journal_lines is None else control_time_ms(journal_lines)
    out = {"plan": check_plan(data, "pilote"), "etatsMesures": counts, "tMoyenMs": means, "controlesPiloteMs": controls,
           "controles": how, "regle": "N = 10, ou 5 si T(10) > 8 h ; T(N) = (1 + N) × 40 × (t̄_C0 + 2 t̄_C2) + contrôles × 120/16"}
    if None in means.values():
        out.update({"T": None, "N": None, "statut": "non déterminé (condition sans état mesuré)"})
        return out
    per_block = means["C0"] + 2 * means["C2"]
    extra = 0.0 if controls is None else controls * CAMPAIGN_STATES / PILOT_STATES
    t = {n: (1 + n) * BLOCKS * per_block + extra for n in (N_FULL, N_REDUCED)}
    out["T"] = {f"T({n})": {"ms": v, "heures": v / 3_600_000} for n, v in t.items()}
    out["controlesCampagneMs"] = None if controls is None else extra
    if t[N_FULL] > LIMIT_MS:
        out.update({"N": N_REDUCED, "statut": "déterminé" if controls is not None else "déterminé sans les contrôles (T(10) les dépasse déjà)"})
    elif controls is None:
        out.update({"N": None, "statut": "non déterminé : temps des contrôles non mesuré"})
    else:
        out.update({"N": N_FULL, "statut": "déterminé"})
    out["chargementMoyenMs"] = {c: (st.fmean([m[k]["chargement"]["median"] for k in m if parse_key(k)[0] == c]) if counts[c] else None)
                                for c in ("C0", "C2")}
    out["noteChargement"] = "rapporté, non compté : la décision 2 ne compte que les trois opérations"
    return out


# ---------------------------------------------------------------------------------------------------------------------- mémoire

# Options de JVM d'E2G2v2-I (D5-46, décision de l'auteur du 11/11/2026), les mêmes pour le pilote et la campagne, et pour C0, C2 et A/A.
# Calibrage du tas écrit avant le pilote. Unités : Gio (2^30 octets), celles du journal de la JVM et de scripts/g2_verrou.py.
JVM_OPTIONS = ["-Xmx3g", "-XX:+UseStringDeduplication"]
XMX_GIB, DEDUPLICATION = 3.0, True
GC_PAUSE = re.compile(r"GC\(\d+\)\s+(Pause .*?)\s+(\d+(?:\.\d+)?)([BKMG])->(\d+(?:\.\d+)?)([BKMG])\((\d+(?:\.\d+)?)([BKMG])\)")
UNIT_GIB = {"B": 2.0 ** -30, "K": 2.0 ** -20, "M": 2.0 ** -10, "G": 1.0}
FULL_GC = "Pause Full (System.gc())"
BASE_GIB = 0.15                          # OWLAPI, EMF, métamodèles, ontologie experte : hors ABox, réponses et vérités
ASSERTION_BYTES = 106                    # axiome 32, case de Set.copyOf 8, 0,55 individu neuf de 120 par assertion
ANSWER_BYTES = {True: 64, False: 152}    # (état, concept, instance) : chaîne de 70 caractères, nœud et table, avec ou sans déduplication
IRI_ARRAY_BYTES = 88                     # tableau d'octets d'une IRI d'individu, gardé une fois par individu avec la déduplication
TRUTH_BYTES = 152                        # (IRI d'inscription, vérité)
REGISTRATIONS = {"2013B": 4684, "2013J": 8845, "2014B": 7804, "2014J": 11260}  # CSV de cwmk-g2/data/S2-g10 à g14 (identiques)
SUBMISSIONS = {"2013B": 33824, "2013J": 49018, "2014B": 38896, "2014J": 52174}
PEAK_MARGIN, RAM_MARGIN_GIB, RAM_GUARD_GIB = 1.25, 0.5, 1.0


def gc_pauses(lines):
    """Pauses du journal -Xlog:gc : (genre, avant, après, capacité), en Gio."""
    out = []
    for line in lines:
        m = GC_PAUSE.search(line)
        if m:
            kind, a, ua, b, ub, c, uc = m.groups()
            out.append((kind, float(a) * UNIT_GIB[ua], float(b) * UNIT_GIB[ub], float(c) * UNIT_GIB[uc]))
    return out


def heap(data, gc_lines, xmx=XMX_GIB, dedup=DEDUPLICATION):
    """Pic du tas attendu pour la campagne, d'après le journal GC du pilote, et règle d'entrée en campagne (D5-46).

    Régime du pilote : maximum des valeurs « après » des collectes complètes (System.gc() avant chaque exécution mesurée) : ABox,
    réponses et vérités, sans raisonneur. Transitoire : maximum des valeurs « avant » depuis la première collecte complète (phase de
    mesure), moins le régime. Extrapolation : régime de la campagne = base + (régime du pilote − base) × facteur, le facteur étant le
    rapport des octets d'ABox, de réponses et de vérités gardés par la campagne (5 graines, 2014, 3 conditions) et par le pilote (graine
    10, 2013, 2 conditions), à tailles d'objets égales ; ABox de 2014 extrapolées de celles du pilote par inscription, cycle par cycle ;
    réponses = ABox × (déduites / ABox du pilote). Pic de la campagne = régime + transitoire × (plus grande ABox de 2014 / plus grande ABox
    du pilote). Règle : pic × 1,25 ≤ -Xmx, et mémoire libre au départ ≥ -Xmx + 0,5 + 1 Gio ; sinon, arrêt et chiffres soumis à l'auteur."""
    pauses = gc_pauses(gc_lines)
    full = [i for i, p in enumerate(pauses) if p[0] == FULL_GC]
    m = measured(data)
    abox, answers = {}, 0
    for k, row in m.items():
        abox[parse_key(k)[2]] = row["assertionsABox"]
        answers += row["assertionsDeduites"]
    out = {"options": JVM_OPTIONS, "xmxGio": xmx, "deduplication": dedup, "pauses": len(pauses), "collectesCompletes": len(full),
           "ramLibreRequiseGio": xmx + RAM_MARGIN_GIB + RAM_GUARD_GIB}
    if not full or not abox:
        out["statut"] = "non déterminé : journal GC sans collecte complète (System.gc()) ou pilote sans état mesuré"
        return out
    regime = max(pauses[i][2] for i in full)
    transient = max(0.0, max(p[1] for p in pauses[full[0]:]) - regime)
    pilot_pres = {t: "2013B" if t <= 4 else "2013J" for t in abox}
    campaign_pres = {t: "2014B" if t <= 4 else "2014J" for t in abox}
    abox_2014 = {t: abox[t] * REGISTRATIONS[campaign_pres[t]] / REGISTRATIONS[pilot_pres[t]] for t in abox}
    rho = answers / sum(abox[parse_key(k)[2]] for k in m)
    per_answer = ANSWER_BYTES[dedup]

    def unique(presentations, copies):
        return copies * sum(2 * REGISTRATIONS[p] + SUBMISSIONS[p] for p in presentations) * IRI_ARRAY_BYTES if dedup else 0

    pilot_bytes = (sum(abox.values()) * ASSERTION_BYTES + answers * per_answer + unique(("2013B", "2013J"), 1)
                   + TRUTH_BYTES * sum(REGISTRATIONS[pilot_pres[t]] for t in abox))
    campaign_bytes = (len(SEEDS) * sum(abox_2014.values()) * ASSERTION_BYTES
                      + len(CONDITIONS) * len(SEEDS) * sum(abox_2014.values()) * rho * per_answer + unique(("2014B", "2014J"), len(SEEDS))
                      + TRUTH_BYTES * len(SEEDS) * sum(REGISTRATIONS[campaign_pres[t]] for t in abox))
    factor = campaign_bytes / pilot_bytes
    hermit = max(abox_2014.values()) / max(abox.values())
    regime_campaign = BASE_GIB + max(0.0, regime - BASE_GIB) * factor
    peak = regime_campaign + hermit * transient
    ok = peak * PEAK_MARGIN <= xmx
    out.update({"regimePiloteGio": regime, "picPiloteGio": max(p[1] for p in pauses), "transitoirePiloteGio": transient,
                "facteurDeRegime": factor, "facteurTransitoire": hermit, "regimeCampagneGio": regime_campaign, "picCampagneGio": peak,
                "picFoisMargeGio": peak * PEAK_MARGIN, "entreeEnCampagne": ok,
                "statut": ("entrée permise si la mémoire libre au départ atteint ramLibreRequiseGio" if ok
                           else "arrêt : pic × 1,25 au-dessus de -Xmx, chiffres à soumettre à l'auteur")})
    return out


# ---------------------------------------------------------------------------------------------------------------------- campagne


def state_table(data):
    """Par état attendu : présent, valide, cohérent avec A_t, mesuré."""
    m = measured(data)
    out = {}
    for cond in CONDITIONS:
        for g in SEEDS:
            for t in CYCLES:
                key = f"{cond}/g{g}/{t}"
                c = data.get("controles", {}).get(key)
                out[key] = {"present": c is not None, "valide": bool(c and c.get("valide")),
                            "coherent": bool(c and c.get("coherenteAvecDonnees")), "mesure": key in m}
    return out


def ki_control(states):
    rows = {}
    for cond in CONDITIONS:
        mine = [v for k, v in states.items() if k.startswith(cond + "/")]
        valid = sum(v["valide"] for v in mine)
        rows[cond] = {"etats": len(mine), "valides": valid, "part": valid / len(mine), "satisfait": valid / len(mine) >= CONTROL_SHARE}
    ok = all(r["satisfait"] for r in rows.values())
    return {"statut": "satisfait" if ok else "non satisfait", "seuil": CONTROL_SHARE, "conditions": rows,
            "volet": "mesurable" if ok else "non mesurable"}


def usable(states, a, b, g, t, need_measure=False):
    """La paire (graine, cycle) est utilisable si les deux états sont valides et cohérents (et mesurés, pour le coût)."""
    keys = [f"{a}/g{g}/{t}", f"{b}/g{g}/{t}"]
    return all(states[k]["valide"] and states[k]["coherent"] and (states[k]["mesure"] or not need_measure) for k in keys)


def exclusions(states):
    out = {}
    for cond in CONDITIONS:
        mine = {k: v for k, v in states.items() if k.startswith(cond + "/")}
        out[cond] = {"absents": sum(not v["present"] for v in mine.values()),
                     "invalides": sum(v["present"] and not v["valide"] for v in mine.values()),
                     "incoherentsAvecDonnees": sum(v["valide"] and not v["coherent"] for v in mine.values()),
                     "nonMesures": sum(v["valide"] and v["coherent"] and not v["mesure"] for v in mine.values())}
    return out


def answers_by_state(data):
    return {r["etat"]: r for r in data.get("reponses", [])}


def compare_answers(data, states, cond):
    """Réponses de cond contre C0 sur les paires utilisables : perdues et gagnées par concept, précision des gagnées jugées."""
    rows = answers_by_state(data)
    lost, gained, judged, right, lost_states, missing = {}, {}, {}, {}, [], []
    pairs = 0
    for g in SEEDS:
        for t in CYCLES:
            if not usable(states, "C0", cond, g, t):
                continue
            key = f"{cond}/g{g}/{t}"
            if key not in rows:
                missing.append(key)
                continue
            pairs += 1
            n_lost = 0
            for concept, c in rows[key]["concepts"].items():
                lost[concept] = lost.get(concept, 0) + c["perdues"]
                gained[concept] = gained.get(concept, 0) + c["gagnees"]
                n_lost += c["perdues"]
                if concept in JUDGED:
                    judged[concept] = judged.get(concept, 0) + c.get("gagneesJugees", 0)
                    right[concept] = right.get(concept, 0) + c.get("gagneesJustes", 0)
            if n_lost:
                lost_states.append({"etat": key, "perdues": n_lost,
                                    "concepts": {k: c["perdues"] for k, c in rows[key]["concepts"].items() if c["perdues"]}})
    return {"paires": pairs, "pairesSansReponses": missing, "perdues": lost, "gagnees": gained, "jugees": judged, "justes": right,
            "etatsAvecPertes": lost_states}


def ki_monotony(data, states):
    out = {}
    for cond in ("C2", "AA"):
        c = compare_answers(data, states, cond)
        total = sum(c["perdues"].values())
        status = "non exercé" if c["paires"] == 0 else ("satisfait" if total == 0 else "non satisfait")
        out[cond] = {"statut": status, "paires": c["paires"], "reponsesPerdues": total,
                     "parConcept": {k: v for k, v in sorted(c["perdues"].items()) if v}, "etats": c["etatsAvecPertes"],
                     "pairesSansReponses": c["pairesSansReponses"]}
    return {"statut": out["C2"]["statut"], "attendu": 0, "C2contreC0": out["C2"], "AAcontreC0RapporteAPart": out["AA"]}


def ki_gain(data, states):
    out = {}
    for cond in ("C2", "AA"):
        c = compare_answers(data, states, cond)
        total = sum(c["gagnees"].values())
        precision = {k: {"jugees": c["jugees"].get(k, 0), "justes": c["justes"].get(k, 0),
                         "precision": (c["justes"][k] / c["jugees"][k]) if c["jugees"].get(k) else None,
                         "statut": "non exercé" if not c["jugees"].get(k) else "descriptif"} for k in JUDGED}
        out[cond] = {"statut": "non exercé" if total == 0 else "descriptif", "paires": c["paires"], "reponsesGagnees": total,
                     "parConcept": dict(sorted(c["gagnees"].items())), "precisionDesGagnees": precision}
    return {"statut": out["C2"]["statut"], "C2contreC0": out["C2"], "AAcontreC0RapporteAPart": out["AA"]}


def log_ratios(data, states, num, den, op):
    m = measured(data)
    pairs, logs = [], []
    for g in SEEDS:
        for t in CYCLES:
            if usable(states, num, den, g, t, need_measure=True):
                a, b = m[f"{num}/g{g}/{t}"][op]["median"], m[f"{den}/g{g}/{t}"][op]["median"]
                pairs.append(f"g{g}/{t}")
                logs.append(math.log(a / b))
    return pairs, logs


def summary(logs):
    if not logs:
        return {"paires": 0, "medianeLogR": None, "medianeR": None, "ic95LogR": None, "ic95R": None}
    lo, hi = bootstrap_median(logs)
    return {"paires": len(logs), "medianeLogR": st.median(logs), "medianeR": st.median([math.exp(x) for x in logs]),
            "rDeLaMedianeDesLog": math.exp(st.median(logs)), "ic95LogR": [lo, hi], "ic95R": [math.exp(lo), math.exp(hi)]}


def ki_cost(data, states):
    out, pvals = {}, {}
    for op in OPERATIONS:
        pairs, logs = log_ratios(data, states, "C2", "C0", op)
        _, logs_aa = log_ratios(data, states, "C2", "AA", op)
        row = {"C2contreC0": summary(logs), "plancherC2contreAA": summary(logs_aa), "wilcoxon": wilcoxon_exact_two_sided(logs)}
        a, f = row["C2contreC0"]["medianeLogR"], row["plancherC2contreAA"]["medianeLogR"]
        row["auDessusDuPlancher"] = None if a is None or f is None else abs(a) > abs(f)
        row["logR"] = dict(zip(pairs, logs))
        out[op] = row
        pvals[op] = row["wilcoxon"]["p"]
    adjusted = holm(pvals)
    for op in OPERATIONS:
        out[op]["pHolm"] = adjusted[op]
    sizes = {}
    m = measured(data)
    for cond in CONDITIONS:
        rows = [m[k] for k in m if parse_key(k)[0] == cond]
        sizes[cond] = {"axiomesActifsMediane": st.median([r["axiomesActifs"] for r in rows]) if rows else None,
                       "assertionsDeduitesMediane": st.median([r["assertionsDeduites"] for r in rows]) if rows else None}
    return {"statut": "descriptif", "seuilDeVerdict": "aucun (décision 1 du 07/11/2026 ; Holm rapporté)", "alpha": ALPHA,
            "bootstrap": {"tirages": BOOT_DRAWS, "graine": BOOT_SEED, "unite": "paires (graine, cycle)"}, "operations": out,
            "taille": sizes}


def campaign(data):
    if data.get("mode") != "campagne":
        raise SystemExit(f"entrée de mode {data.get('mode')!r}, « campagne » attendu")
    states = state_table(data)
    control = ki_control(states)
    unchanged = data.get("referentielsInchanges", {})
    return {"plan": check_plan(data, "campagne"), "executions": data.get("plan", {}).get("executions"),
            "corpus": {"referentiels": len(data.get("referentiels", {})), "inchanges": sum(bool(v) for v in unchanged.values()),
                       "intact": len(unchanged) == 15 and all(unchanged.values())},
            "statutDuVolet": control["volet"], "KI-controle": control, "KI-monotonie": ki_monotony(data, states),
            "KI-gain": ki_gain(data, states), "KI-cout": ki_cost(data, states), "exclusions": exclusions(states),
            "KI-oracles": "retiré (D5-18)"}


# ---------------------------------------------------------------------------------------------------------------------- sortie


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def git(root, *args):
    return subprocess.run(["git", "-C", str(root), *args], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout.strip()


def metadata(root, sources):
    dirty = git(root, "status", "--porcelain", "--", ".", ":(exclude)results")
    return {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": git(root, "rev-parse", "HEAD"),
            "arbreModifie": bool(dirty), "python": sys.version.split()[0], "script": {"chemin": "scripts/g2_inference.py",
            "sha256": sha256(pathlib.Path(__file__))}, "sources": {str(p): sha256(p) for p in sources},
            "criteres": "docs/G2-criteres-inference.md (gelés le 07/11/2026, révisés par D5-20) ; lectures de D5-46 (registre, lignes 128 et 129)"}


def stamp(stream_in, stream_out, clock=time.monotonic):
    stream_out.write(f"{clock():.3f}\t# début\n")
    stream_out.flush()
    for line in stream_in:
        stream_out.write(f"{clock():.3f}\t{line.rstrip(chr(10))}\n")
        stream_out.flush()


def option(args, name, default=None):
    return args[args.index(name) + 1] if name in args else default


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    if len(argv) < 2 or argv[1] not in ("horodater", "pilote", "campagne"):
        print(__doc__)
        return 64
    mode, args = argv[1], argv[2:]
    if mode == "horodater":
        sys.stdin.reconfigure(encoding="utf-8", errors="replace")
        stamp(sys.stdin, sys.stdout)
        return 0
    root = pathlib.Path(option(args, "--racine", ROOT))
    default_in = f"results/G2/{CAMPAIGN}-inference{'-pilote' if mode == 'pilote' else ''}.json"
    default_out = f"results/G2/{CAMPAIGN}-inference{'-pilote' if mode == 'pilote' else ''}-analyse.json"
    source = pathlib.Path(option(args, "--entree", root / default_in))
    data = json.loads(source.read_text(encoding="utf-8"))
    sources = [source]
    if mode == "pilote":
        journal = option(args, "--journal")
        lines = None
        if journal:
            lines = pathlib.Path(journal).read_text(encoding="utf-8").splitlines()
            sources.append(pathlib.Path(journal))
        result = {"pilote": pilot(data, lines)}
        gc = option(args, "--gc")
        if gc:
            result["pilote"]["memoire"] = heap(data, pathlib.Path(gc).read_text(encoding="utf-8", errors="replace").splitlines())
            sources.append(pathlib.Path(gc))
        else:
            result["pilote"]["memoire"] = {"statut": "journal GC absent (--gc)"}
    else:
        result = campaign(data)
    out = {**metadata(root, sources), "mode": mode, **result}
    target = pathlib.Path(option(args, "--sortie", root / default_out))
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    if mode == "pilote":
        p = result["pilote"]
        print(f"pilote : t̄_C0 {p['tMoyenMs']['C0']} ms, t̄_C2 {p['tMoyenMs']['C2']} ms, contrôles {p['controlesPiloteMs']} ms ({p['controles']}) ; "
              f"N = {p['N']} ({p['statut']})")
        mem = p["memoire"]
        print(f"mémoire : {mem['statut']}" + (f" ; pic de la campagne {mem['picCampagneGio']:.2f} Gio, × 1,25 = {mem['picFoisMargeGio']:.2f} "
                                              f"pour -Xmx {mem['xmxGio']} ; mémoire libre requise {mem['ramLibreRequiseGio']} Gio"
                                              if "picCampagneGio" in mem else ""))
    else:
        print(f"volet {result['statutDuVolet']} ; KI-contrôle {result['KI-controle']['statut']} ; KI-monotonie {result['KI-monotonie']['statut']} "
              f"({result['KI-monotonie']['C2contreC0']['reponsesPerdues']} perdues) ; KI-gain {result['KI-gain']['statut']}")
    print(f"écrit : {target}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
