#!/usr/bin/env python3
"""Illustration chiffrée de la gouvernance (chapitre 6, section 6.6).

Applique à la lettre les règles des sections 6.2 et 6.4 :
  - critères et utilité (éq. 6.2-6.6), couverture pondérée par le capteur ;
  - statistiques actualisées par récurrence avec gamma_t (déf. « facteur appliqué ») ;
  - admissibilité et indice UCB actualisé, sélection gloutonne sous budget ;
  - test de Page-Hinkley bilatéral sur les séries du capteur ;
  - ajustement des seuils sur une chaîne de politiques.
Les PROFILS des stratégies, les séries du capteur et les indicateurs de réglage
sont des HYPOTHÈSES DE SCÉNARIO (illustratives) ; tout le reste est calculé.
Sorties : generated/*.tex (tableaux, macros) et generated/*.csv (figure).
"""
import csv, math, os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "generated")
os.makedirs(OUT, exist_ok=True)

# ----------------------------------------------------------------- paramètres
T = 10                     # cycles
T_DERIVE = 6               # premier cycle après la dérive
W = dict(coh=0.35, cov=0.25, stab=0.25, cost=0.15)
B = 1.0                    # budget par cycle (unités de coût)
ETA = 0.60                 # seuil d'admissibilité
XI = 0.02                  # constante d'exploration
G_NOM, G_BAS, L = 0.90, 0.60, 2
LAMBDA = 1.0               # pondération de la couverture par le capteur
ZETA, LAMB = 0.01, 0.08    # Page-Hinkley
EPS_P, EPS_M, EPS_E, H_HYST = 0.15, 0.05, 0.40, 3
CHAINE = ["souple", "nominale", "stricte"]
P0 = 1                     # position initiale (0-indexée) : nominale

STRATS = ["s1", "s2", "s3", "s4", "s5", "s6"]
COUT = dict(s1=0.25, s2=0.45, s3=0.10, s4=0.40, s5=0.15, s6=0.30)
CIBLES = ["ES", "EA", "EE", "MO", "PR", "IN"]   # concepts cibles
NOMS_CIBLES = dict(ES="ÉtudiantÀSuivre", EA="ÉtudiantActif", EE="ÉvaluationÉchouée",
                   MO="Module", PR="Programme", IN="Inscription")
COUVRE = dict(s1={"EA", "EE", "ES"}, s2={"MO", "PR"}, s3={"EE", "MO"},
              s4={"ES", "EA", "EE"}, s5={"MO", "PR"}, s6={"ES", "IN"})
# profils (cohérence, stabilité) avant / après la dérive — HYPOTHÈSES
AVANT = dict(s1=(0.95, 0.80), s2=(0.25, 0.50), s3=(1.00, 0.90),
             s4=(0.90, 0.70), s5=(1.00, 0.60), s6=(0.92, 0.50))
APRES = dict(s1=(0.70, 0.30), s2=(0.25, 0.50), s3=(1.00, 0.50),
             s4=(0.88, 0.70), s5=(1.00, 0.60), s6=(0.75, 0.20))
# séries du capteur — HYPOTHÈSES : proportion d'ÉtudiantÀSuivre et nouveauté
PI_ES = [0.12, 0.13, 0.12, 0.13, 0.12, 0.24, 0.25, 0.24, 0.25, 0.24]
NU = [0.03, 0.03, 0.04, 0.03, 0.03, 0.07, 0.07, 0.06, 0.07, 0.07]
PI_EA = [0.61, 0.60, 0.61, 0.62, 0.61, 0.48, 0.47, 0.48, 0.47, 0.48]
# indicateurs de réglage — HYPOTHÈSES : confirmation prématurée d_t, expiration e_t
D = [0.00, 0.00, 0.02, 0.00, 0.02, 0.10, 0.25, 0.04, 0.02, 0.00]
E = [0.10, 0.20, 0.20, 0.15, 0.20, 0.30, 0.30, 0.50, 0.55, 0.50]


class PH:
    """Test de Page-Hinkley bilatéral avec remise à zéro (déf. 6.x)."""
    def __init__(self):
        self.reset()
    def reset(self):
        self.xs, self.mp, self.mm, self.minp, self.minm = [], 0.0, 0.0, 0.0, 0.0
    def update(self, x):
        self.xs.append(x)
        moy = sum(self.xs) / len(self.xs)
        self.mp += x - moy - ZETA
        self.mm += moy - x - ZETA
        self.minp, self.minm = min(self.minp, self.mp), min(self.minm, self.mm)
        alarme = (self.mp - self.minp > LAMB) or (self.mm - self.minm > LAMB)
        if alarme:
            self.reset()
        return alarme


def profil(s, t):
    return (APRES if t >= T_DERIVE else AVANT)[s]


def main():
    N = {s: 0.0 for s in STRATS}
    SU = {s: 0.0 for s in STRATS}; SC = {s: 0.0 for s in STRATS}; SK = {s: 0.0 for s in STRATS}
    jamais = set(STRATS)
    derniere = {}          # stratégie -> cycle de dernière exécution
    tests = {"pi_ES": PH(), "pi_EA": PH(), "nu": PH()}
    alarmes, p, p_hist = [], P0, [P0]
    S = selection({s: math.inf for s in STRATS}, set(STRATS), {s: COUT[s] for s in STRATS})
    lignes, evals, indices_csv = [], [], []
    for t in range(1, T + 1):
        # --- capteur et alarme (étape 3) : calculé avant l'évaluation pour la pondération
        a_es = tests["pi_ES"].update(PI_ES[t - 1])
        a_ea = tests["pi_EA"].update(PI_EA[t - 1])
        a_nu = tests["nu"].update(NU[t - 1])
        delta = {c: 0 for c in CIBLES}
        if a_es: delta["ES"] = 1
        if a_ea: delta["EA"] = 1
        A = int(a_es or a_ea or a_nu)
        alarmes.append(A)
        omega = {c: 1 + LAMBDA * delta[c] for c in CIBLES}
        # --- évaluation des stratégies exécutées (étape 2)
        U_t = {}
        for s in S:
            coh, stab = profil(s, t)
            cov = sum(omega[c] for c in COUVRE[s]) / sum(omega.values())
            cst = min(1.0, COUT[s] / B)
            if s in derniere:
                u = W["coh"] * coh + W["cov"] * cov + W["stab"] * stab + W["cost"] * (1 - cst)
            else:   # première exécution : poids de la stabilité reporté
                tot = W["coh"] + W["cov"] + W["cost"]
                u = (W["coh"] * coh + W["cov"] * cov + W["cost"] * (1 - cst)) / tot
            U_t[s] = u
            evals.append(dict(t=t, s=s, coh=coh, cov=cov,
                              stab=(stab if s in derniere else None), cost=cst, U=u))
        # --- oubli et statistiques actualisées (étape 4)
        g = G_BAS if any(alarmes[max(0, t - L):t]) else G_NOM
        for s in STRATS:
            ex = s in S
            N[s] = g * N[s] + (1 if ex else 0)
            SU[s] = g * SU[s] + (U_t[s] if ex else 0)
            SC[s] = g * SC[s] + (profil(s, t)[0] if ex else 0)
            SK[s] = g * SK[s] + (COUT[s] if ex else 0)
            if ex:
                derniere[s] = t; jamais.discard(s)
        Ntot = sum(N.values())
        ind, adm, cest, info = {}, set(), {}, {}
        for s in STRATS:
            if s in jamais:
                ind[s] = math.inf; adm.add(s); cest[s] = COUT[s]; info[s] = None; continue
            b = 2 * math.sqrt(XI * math.log(Ntot) / N[s]) if Ntot > 1 else math.inf
            ub, cb, cest[s] = SU[s] / N[s], SC[s] / N[s], SK[s] / N[s]
            ind[s] = ub + b
            if cb + b >= ETA:
                adm.add(s)
            info[s] = (ub, cb, b, N[s])
            indices_csv.append(dict(t=t, s=s, U=ub, ind=ub + b, coh=cb, adm=int(cb + b >= ETA)))
        S_next = selection(ind, adm, cest)
        # --- ajustement des seuils
        relax = (p > 0 and E[t - 1] > EPS_E
                 and all(D[u - 1] <= EPS_M for u in range(max(1, t - H_HYST + 1), t + 1))
                 and all(p_hist[u] >= p_hist[u - 1] for u in range(max(1, t - H_HYST + 1), t)))
        if D[t - 1] > EPS_P:
            p_next, regle = min(len(CHAINE) - 1, p + 1), "durcir"
        elif relax:
            p_next, regle = p - 1, "relâcher"
        else:
            p_next, regle = p, "—"
        lignes.append(dict(t=t, S=sorted(S), A=A, delta=[c for c in CIBLES if delta[c]],
                           gamma=g, adm=sorted(adm), Snext=sorted(S_next), pol=CHAINE[p],
                           d=D[t - 1], e=E[t - 1], regle=regle, cout=sum(COUT[s] for s in S)))
        S, p = S_next, p_next
        p_hist.append(p)
    ecrire(lignes, evals, indices_csv)


def selection(ind, adm, cest):
    ordre = sorted(adm, key=lambda s: (-ind[s], STRATS.index(s)))
    S, tot = [], 0.0
    for s in ordre:
        if not S or tot + cest[s] <= B:
            S.append(s); tot += cest[s]
    return set(S)


def f(x, n=2):
    if x is None: return "---"
    if x == math.inf: return "$+\\infty$"
    return ("{:." + str(n) + "f}").format(x).replace(".", "{,}")


def ens(xs):
    return "$\\{" + ",".join("s_{" + s[1] + "}" for s in xs) + "\\}$"


def ecrire(lignes, evals, indices_csv):
    # tableau des décisions par cycle
    with open(os.path.join(OUT, "tab-gouv-deroule.tex"), "w", encoding="utf-8") as o:
        o.write("% GÉNÉRÉ par simuler.py — ne pas modifier à la main\n")
        for l in lignes:
            dl = ",".join("\\cn{" + NOMS_CIBLES[c] + "}" for c in l["delta"]) or "---"
            o.write(f"{l['t']} & {ens(l['S'])} & {f(l['cout'])} & {'oui' if l['A'] else '---'} & "
                    f"{f(l['gamma'])} & {f(l['d'])} & {f(l['e'])} & {l['pol']} & {l['regle']} & "
                    f"{ens(l['Snext'])}\\\\\n")
    # évaluations aux cycles 5 et 6
    with open(os.path.join(OUT, "tab-gouv-evaluations.tex"), "w", encoding="utf-8") as o:
        o.write("% GÉNÉRÉ par simuler.py — ne pas modifier à la main\n")
        for e in evals:
            if e["t"] in (T_DERIVE - 1, T_DERIVE):
                o.write(f"{e['t']} & $s_{e['s'][1]}$ & {f(e['coh'])} & {f(e['cov'])} & "
                        f"{f(e['stab'])} & {f(e['cost'])} & {f(e['U'],3)}\\\\\n")
    with open(os.path.join(OUT, "indices.csv"), "w", newline="", encoding="utf-8") as o:
        wr = csv.DictWriter(o, fieldnames=["t", "s", "U", "ind", "coh", "adm"]); wr.writeheader()
        for r in indices_csv: wr.writerow(r)
    # séries par stratégie pour pgfplots (indice; nan si jamais exécutée)
    with open(os.path.join(OUT, "indices-large.csv"), "w", newline="", encoding="utf-8") as o:
        wr = csv.writer(o); wr.writerow(["t"] + STRATS)
        for t in range(1, T + 1):
            row = [t]
            for s in STRATS:
                v = [r["U"] for r in indices_csv if r["t"] == t and r["s"] == s]
                row.append(f"{v[0]:.4f}" if v else "nan")
            wr.writerow(row)
    # macros
    execs = {s: sum(1 for l in lignes if s in l["S"]) for s in STRATS}
    avant = {s: sum(1 for l in lignes if s in l["S"] and l["t"] < T_DERIVE) for s in STRATS}
    apres = {s: sum(1 for l in lignes if s in l["S"] and l["t"] >= T_DERIVE) for s in STRATS}
    cout_gouv = sum(l["cout"] for l in lignes)
    fixe = ["s1", "s2", "s3", "s4"]
    cout_fixe = T * sum(COUT[s] for s in fixe)
    premiere_alarme = next(l["t"] for l in lignes if l["A"])
    durc = [l["t"] for l in lignes if l["regle"] == "durcir"]
    rel = [l["t"] for l in lignes if l["regle"] == "relâcher"]
    lettres = dict(s1="Un", s2="Deux", s3="Trois", s4="Quatre", s5="Cinq", s6="Six")
    with open(os.path.join(OUT, "chiffres-gouv.tex"), "w", encoding="utf-8") as o:
        o.write("% GÉNÉRÉ par simuler.py — ne pas modifier à la main\n")
        o.write(f"\\newcommand{{\\GvCycles}}{{{T}}}\n\\newcommand{{\\GvDerive}}{{{T_DERIVE}}}\n")
        o.write(f"\\newcommand{{\\GvPremiereAlarme}}{{{premiere_alarme}}}\n")
        o.write(f"\\newcommand{{\\GvDurcissement}}{{{', '.join(map(str, durc)) or 'aucun'}}}\n")
        o.write(f"\\newcommand{{\\GvRelachement}}{{{', '.join(map(str, rel)) or 'aucun'}}}\n")
        o.write(f"\\newcommand{{\\GvCoutGouv}}{{{f(cout_gouv)}}}\n\\newcommand{{\\GvCoutFixe}}{{{f(cout_fixe)}}}\n")
        o.write(f"\\newcommand{{\\GvBudgetTotal}}{{{f(T * B)}}}\n")
        for s in STRATS:
            o.write(f"\\newcommand{{\\GvExec{lettres[s]}}}{{{execs[s]}}}"
                    f"\\newcommand{{\\GvAvant{lettres[s]}}}{{{avant[s]}}}"
                    f"\\newcommand{{\\GvApres{lettres[s]}}}{{{apres[s]}}}\n")
    # hypothèses du scénario
    with open(os.path.join(OUT, "tab-gouv-hypotheses.tex"), "w", encoding="utf-8") as o:
        o.write("% GÉNÉRÉ par simuler.py — ne pas modifier à la main\n")
        for s in STRATS:
            cib = ", ".join("\\cn{" + NOMS_CIBLES[c] + "}" for c in CIBLES if c in COUVRE[s])
            o.write(f"$s_{s[1]}$ & {f(COUT[s])} & {cib} & {f(AVANT[s][0])} & {f(AVANT[s][1])} & "
                    f"{f(APRES[s][0])} & {f(APRES[s][1])}\\\\\n")
    with open(os.path.join(OUT, "params-gouv.tex"), "w", encoding="utf-8") as o:
        o.write("% GÉNÉRÉ par simuler.py — ne pas modifier à la main\n")
        o.write(f"$w=({f(W['coh'])}\\,;{f(W['cov'])}\\,;{f(W['stab'])}\\,;{f(W['cost'])})$ ; "
                f"$B={f(B,1)}$ ; $\\eta_{{\\mathrm{{coh}}}}={f(ETA)}$ ; $\\xi={f(XI)}$ ; "
                f"$\\gamma_{{\\mathrm{{nom}}}}={f(G_NOM,1)}$, $\\gamma_{{\\mathrm{{bas}}}}={f(G_BAS,1)}$, $L={L}$ ; "
                f"$\\lambda={f(LAMBDA,0)}$ ; $\\zeta={f(ZETA)}$, $\\Lambda={f(LAMB)}$ ; "
                f"$\\varepsilon_{{+}}={f(EPS_P)}$, $\\varepsilon_{{-}}={f(EPS_M)}$, $\\varepsilon_{{e}}={f(EPS_E)}$, $h={H_HYST}$")
    with open(os.path.join(OUT, "tab-gouv-capteur.tex"), "w", encoding="utf-8") as o:
        o.write("% GÉNÉRÉ par simuler.py — ne pas modifier à la main\n")
        o.write("$\\pi^{e}_t(\\cn{ÉtudiantÀSuivre})$ & " + " & ".join(f(x) for x in PI_ES) + "\\\\\n")
        o.write("$\\pi^{e}_t(\\cn{ÉtudiantActif})$ & " + " & ".join(f(x) for x in PI_EA) + "\\\\\n")
        o.write("$\\nu_t(\\cn{Étudiant})$ & " + " & ".join(f(x) for x in NU) + "\\\\\n")
        o.write("$d_t$ & " + " & ".join(f(x) for x in D) + "\\\\\n")
        o.write("$e_t$ & " + " & ".join(f(x) for x in E) + "\\\\\n")
    # journal lisible
    with open(os.path.join(OUT, "journal.txt"), "w", encoding="utf-8") as o:
        for l in lignes: o.write(repr(l) + "\n")
        for r in indices_csv: o.write(repr(r) + "\n")


if __name__ == "__main__":
    main()
