"""Rejeu de l'illustration de la réinjection (§5.6) avec le code de la génération 2 (lot 3, demande D4 ; écart D5-59).

Lecture seule d'une exécution conservée du lanceur des campagnes (E3Run sans gouvernance) : son référentiel (.xmi ou .xmi.gz) et sa
sortie JSON. Aucune JVM ; ni P_θ ni l'algorithme 1 ne sont rejoués : on lit les décisions enregistrées, cycle par cycle (une par objet
et par cycle, D2-11), leurs verdicts, leur qualité, leur stabilité, leur motif et leur justification (valeur étiquetée
reinjection:justification, rendue par OWLAPI en syntaxe de Manchester). Le contenu logique d'un candidat n'existe dans le référentiel
que sous forme d'objets DL : il est rendu ici en syntaxe de Manchester, comme Repository.render (ManchesterOWLSyntaxObjectRenderer,
noms courts, axiomes triés et joints par « ; »), dans le sous-ensemble que lit outils/manchester_dl.py de la thèse.

Usage : python -I scripts/g2_illustration_ch5.py <référentiel> <sortie du run> --par <atelier> [--cycles 1,2,3,4]
                                                    [--dossier results/G2/illustration-ch5-g2] [--verrou <g2_verrou.py>]
Le référentiel doit avoir l'empreinte que la sortie du run enregistre (metadata.configuration.referentielSha256), vérifiée avant et
après la lecture. Charger un référentiel compte comme une JVM (charte, règle R4) : la machine doit être libre, ou tenue par <atelier>
en créneau. Sorties dans --dossier : deroule.json (tout, avec métadonnées), tab-deroule-g2.tex (représentants), tab-decompte-g2.tex, tab-contenus-g2.tex,
chiffres-illustration-g2.tex (macros \\RinjIlDeux…), representativite.md (candidats par stratégie, sort de k_a à k_d), MANIFESTE.json
(empreintes). Les fichiers .tex ne portent ni date ni commit.

Lectures (D5-59) :
- un objet existe à la fin du cycle t si sa provenance date d'un cycle ≤ t ; son statut est celui de sa dernière décision de cycle ≤ t ;
- les actions de réinjection ne portent pas de cycle : une action est datée des cycles retenus si elle précède, dans l'ordre des
  objets racines (ordre de création), tout objet daté d'un cycle ultérieur. Une action appliquée est supprimée quand son support est
  retiré (ReinjectionService.retire) : si un objet confirmé pendant les cycles retenus est retiré plus tard, le décompte des actions
  appliquées n'est pas sûr, et la sortie le dit ;
- motif d'une quarantaine : « stabilité » si la qualité atteint le seuil d'acceptation de la politique de la décision, « qualité » sinon
  (comme le tableau d'E2.6).
"""
import datetime
import gzip
import hashlib
import json
import os
import pathlib
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
HERE = pathlib.Path(__file__).resolve().parent
XSI_TYPE = "{http://www.w3.org/2001/XMLSchema-instance}type"
DECISION_DEFAULTS = {"status": "tentative", "reason": "accepted", "entryLevel": "tbox"}
TESTS = ("testV1e", "testV1", "testV2", "testV3")
ABOX_AXIOMS = {"ClassAssertion", "ObjectPropertyAssertion", "DataPropertyAssertion", "SameIndividual", "DifferentIndividuals"}
REASONS = {"accepted": "promotion", "domainConflict": "conflit avec le domaine", "dataConflict": "conflit avec les données",
           "acquiredConflict": "conflit avec les acquis", "lowQuality": "qualité", "expired": "expiration", "demoted": "rétrogradation",
           "invalidated": "invalidation", "reopened": "réouverture", "superseded": "remplacement"}
MACRO_PREFIX = "RinjIlDeux"
# Familles de la politique par famille (θ par famille) : suffixe du nom de la politique de la décision (« theta2-logical »).
FAMILIES = {"logical": "logique", "structural": "structurelle", "statistical": "statistique", "correspondence": "correspondance",
            "assertion": "assertion"}
ACTION_DEFAULTS = {"kind": "structure", "mode": "applied"}  # premiers littéraux d'ActionKind et d'ActionMode, qu'EMF n'écrit pas


def family_of(policy_name, content_family):
    """Famille d'une décision : celle de sa politique (θ par famille) ; à défaut, celle qu'on lit dans le contenu."""
    m = re.fullmatch(r"theta\d*-(\w+)", policy_name or "")
    return FAMILIES.get(m.group(1), content_family) if m else content_family


def local(tag):
    return tag.split("}", 1)[-1].split(":")[-1]


def kind_of(attrib, tag):
    """Métaclasse d'un objet : xsi:type (« dL:SubClassOf ») ou balise de l'objet racine."""
    t = attrib.get(XSI_TYPE)
    return t.split(":")[-1] if t else local(tag)


def refs(value):
    return value.split() if value else []


# ---------------------------------------------------------------------------------------------------------------------- lecture


def open_referential(path):
    path = pathlib.Path(path)
    if path.name.endswith(".gz"):
        return gzip.open(path, "rb")
    if path.exists():
        return open(path, "rb")
    return gzip.open(path.with_name(path.name + ".gz"), "rb")


def sha256_of(path):
    h = hashlib.sha256()
    with open_referential(path) as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


class Referential:
    """Objets racines utiles et éléments des ontologies, lus en flux ; chemins de fragments d'EMF (« /i » et « /i/@element.k »)."""

    KEPT = {"ReinjectionDecision", "AcquiredKnowledge", "StatisticalDescriptor", "ReinjectionAction", "ChangeRequest", "ReinjectionPolicy"}

    def __init__(self, path):
        self.roots, self.elements = {}, {}
        depth, index, counters = 0, -1, {}
        stack = []
        with open_referential(path) as f:
            for event, e in ET.iterparse(f, events=("start", "end")):
                if event == "start":
                    depth += 1
                    if depth == 2:
                        index += 1
                        counters = {}
                    stack.append(e)
                    continue
                stack.pop()
                depth -= 1
                if depth == 2 and local(stack[-1].tag) == "Ontology":
                    # élément d'une ontologie : chemin /i/@feature.k, enfants contenus (littéraux) gardés
                    feature = local(e.tag)
                    k = counters.get(feature, 0)
                    counters[feature] = k + 1
                    self.elements[f"/{index}/@{feature}.{k}"] = {
                        "kind": kind_of(e.attrib, e.tag), "attrib": dict(e.attrib),
                        "children": [(local(c.tag), dict(c.attrib)) for c in e]}
                    e.clear()
                elif depth == 1:
                    name = local(e.tag)
                    row = {"kind": kind_of(e.attrib, e.tag), "attrib": dict(e.attrib), "index": index}
                    if row["kind"] in self.KEPT or name in self.KEPT:
                        row["children"] = [(local(c.tag), dict(c.attrib), [(local(g.tag), dict(g.attrib)) for g in c]) for c in e]
                    self.roots[f"/{index}"] = row
                    e.clear()
        self.count = index + 1

    def get(self, ref):
        return self.elements.get(ref) or self.roots.get(ref)

    def of(self, kind):
        return {p: r for p, r in self.roots.items() if r["kind"] == kind}


def tags(row):
    return {a.get("tag"): a.get("value") for name, a, _ in row.get("children", []) if name == "taggedValue"}


# ---------------------------------------------------------------------------------------------------------------------- rendu


def short(obj):
    """Nom court, comme SimpleShortFormProvider : fragment de l'IRI, à défaut dernier segment, à défaut le nom."""
    uri = obj["attrib"].get("uri")
    if uri:
        return re.split(r"[#/]", uri)[-1]
    return obj["attrib"].get("name", "?")


class Renderer:
    """Syntaxe de Manchester d'OWLAPI, sous-ensemble : classes, intersections, unions, complément, quelque, seulement, cardinalités ;
    SubClassOf, EquivalentTo, DisjointWith ; assertions (« Type », triplets). L'ordre des opérandes est celui du référentiel, qui
    reprend l'ordre canonique d'OWLAPI au moment de la traduction."""

    def __init__(self, ref):
        self.ref = ref

    def obj(self, path):
        o = self.ref.get(path)
        if o is None:
            raise ValueError(f"référence introuvable : {path}")
        return o

    def cls(self, path, nested=False):
        o = self.obj(path)
        k, a = o["kind"], o["attrib"]
        if k in ("AtomicClass", "ObjectProperty", "DataTypeProperty", "Individual", "Datatype", "Class"):
            return short(o)
        if k in ("Intersection", "Union"):
            word = " and " if k == "Intersection" else " or "
            s = word.join(self.cls(p, nested=True) for p in refs(a.get("operand")))
        elif k == "Complement":
            s = "not " + self.cls(a["operand"], nested=True)
            return f"({s})" if nested else s
        elif k == "SomeValuesFrom":
            s = f"{self.cls(a['onProperty'])} some {self.cls(a['someValuesFrom'], nested=True)}"
        elif k == "AllValuesFrom":
            s = f"{self.cls(a['onProperty'])} only {self.cls(a['allValuesFrom'], nested=True)}"
        elif k == "CardinalityRestriction":
            word = {"min": "min", "max": "max", "exact": "exactly"}[a.get("kind", "min")]
            filler = self.cls(a["onClass"], nested=True) if a.get("onClass") else "Thing"
            s = f"{self.cls(a['onProperty'])} {word} {a.get('cardinality')} {filler}"
        else:
            raise ValueError(f"expression non prise en charge : {k}")
        return f"({s})" if nested else s

    def axiom(self, path):
        o = self.obj(path)
        k, a = o["kind"], o["attrib"]
        if k == "SubClassOf":
            return f"{self.cls(a['subClass'])} SubClassOf {self.cls(a['superClass'])}"
        if k in ("EquivalentClasses", "DisjointClasses"):
            word = " EquivalentTo " if k == "EquivalentClasses" else " DisjointWith "
            return word.join(self.cls(p) for p in refs(a.get("classes")))
        if k == "ClassAssertion":
            return f"{self.cls(a['individual'])} Type {self.cls(a['type'])}"
        if k == "ObjectPropertyAssertion":
            return f"{self.cls(a['subject'])} {self.cls(a['property'])} {self.cls(a['object'])}"
        if k == "DataPropertyAssertion":
            value = next((c[1].get("lexicalForm") for c in o["children"] if c[0] == "value"), "?")
            return f"{self.cls(a['subject'])} {self.cls(a['property'])} {value}"
        if k == "SubPropertyOf":
            return f"{self.cls(a['subProperty'])} SubPropertyOf {self.cls(a['superProperty'])}"
        raise ValueError(f"axiome non pris en charge : {k}")

    def content(self, paths):
        return " ; ".join(sorted(self.axiom(p) for p in paths))


# ---------------------------------------------------------------------------------------------------------------------- déroulé


def unit_info(ref, renderer, descriptors):
    out = {}
    for path, u in ref.of("AcquiredKnowledge").items():
        a = u["attrib"]
        prov = next((c for c in u.get("children", []) if c[0] == "provenance"), None)
        cycle = int(prov[1]["cycle"]) if prov and prov[1].get("cycle") else None
        strategy = ref.get(prov[1].get("strategy")) if prov else None
        content = refs(a.get("content"))
        t = tags(u)
        if path in descriptors:
            family, text = "statistique", "statistique " + descriptors[path]
        elif "reinjection:correspondence" in t:
            family, text = "correspondance", "correspondance " + t["reinjection:correspondence"]
        else:
            kinds = {renderer.obj(p)["kind"] for p in content}
            family = "assertion" if kinds and kinds <= ABOX_AXIOMS else "logique"
            text = renderer.content(content)
        full = text
        if family == "assertion":
            text = summarize_assertions(text)
        out[path] = {"id": a.get("name"), "cycle": cycle, "strategy": strategy["attrib"].get("name") if strategy else None,
                     "family": family, "content": text, "fullContent": full, "index": u["index"]}
    return out


ASSERTIONS_LISTED = 3


def summarize_assertions(text):
    """Un ensemble de prédictions (s6) compte des centaines d'assertions : au-delà de trois, on les compte par classe ou par propriété
    (« assertions : 282 × Type PreditARisque ») ; le contenu complet reste dans deroule.json."""
    items = text.split(" ; ")
    if len(items) <= ASSERTIONS_LISTED:
        return text
    counts = {}
    for item in items:
        parts = item.split(" ")
        key = " ".join(parts[1:3]) if len(parts) >= 3 and parts[1] == "Type" else parts[1] if len(parts) >= 3 else item
        counts[key] = counts.get(key, 0) + 1
    return "assertions : " + " ; ".join(f"{n} × {k}" for k, n in sorted(counts.items()))


def decisions_of(ref, units):
    out = []
    for path, d in ref.of("ReinjectionDecision").items():
        a = d["attrib"]
        unit = units.get(a.get("knowledge"))
        policy = ref.get(a.get("policy")) if a.get("policy") else None
        row = {"name": a.get("name"), "path": path, "index": d["index"], "unit": a.get("knowledge"), "id": unit["id"] if unit else None,
               "strategy": unit["strategy"] if unit else None,
               "family": family_of(policy["attrib"].get("name") if policy else None, unit["family"] if unit else None),
               "cycle": int(a["cycle"]),
               "quality": float(a["quality"]) if a.get("quality") is not None else None,
               "stability": int(a["stability"]) if a.get("stability") is not None else None,
               "policy": policy["attrib"].get("name") if policy else None,
               "accept": float(policy["attrib"]["acceptThreshold"]) if policy and policy["attrib"].get("acceptThreshold") else None,
               "justification": tags(d).get("reinjection:justification")}
        for k, default in DECISION_DEFAULTS.items():
            row[k] = a.get(k, default)
        for t in TESTS:
            row[t] = {"true": True, "false": False}.get(a.get(t))
        out.append(row)
    return out


def motif(row):
    if row["reason"] == "quarantined":
        return "stabilité" if row["accept"] is not None and row["quality"] is not None and row["quality"] >= row["accept"] else "qualité"
    # D5-70 (R4) : le prototype n'écrit rejected avec le motif demoted que pour le remplacement des prédictions d'une stratégie qui en
    # produit au cycle (ReinjectionService, étape 0 et runUnfiltered ; D3-3) ; une rétrogradation laisse l'objet tentative.
    if row["reason"] == "demoted" and row.get("status") == "rejected":
        return "remplacement des prédictions"
    return REASONS.get(row["reason"], row["reason"])


def status_at(decisions, unit, t):
    mine = [d for d in decisions if d["unit"] == unit and d["cycle"] <= t]
    return max(mine, key=lambda d: d["cycle"])["status"] if mine else None


def extract(ref, cycles):
    renderer = Renderer(ref)
    descriptors = {d["attrib"].get("unit"): d["attrib"].get("estimate") for d in ref.of("StatisticalDescriptor").values()}
    units = unit_info(ref, renderer, descriptors)
    decisions = decisions_of(ref, units)
    last = max(cycles)
    rows = sorted((d for d in decisions if d["cycle"] in cycles),
                  key=lambda d: (d["cycle"], -(d["quality"] or 0.0), d["id"] or ""))
    present = {p: u for p, u in units.items() if u["cycle"] is not None and u["cycle"] <= last}
    by_status = {}
    for p in present:
        s = status_at(decisions, p, last)
        by_status[s] = by_status.get(s, 0) + 1
    confirmed_last = sorted(u["id"] for p, u in present.items() if status_at(decisions, p, last) == "confirmed"
                            and status_at(decisions, p, last - 1) != "confirmed")
    # Actions : datées par l'ordre de création des objets racines.
    later = [d["index"] for d in decisions if d["cycle"] > last] + [u["index"] for u in units.values() if (u["cycle"] or 0) > last]
    for r in ref.roots.values():
        c = r["attrib"].get("cycle")
        if c is not None and r["kind"] not in ("ReinjectionDecision",) and c.isdigit() and int(c) > last:
            later.append(r["index"])
    boundary = min(later) if later else ref.count
    actions = []
    for p, act in ref.of("ReinjectionAction").items():
        if act["index"] >= boundary:
            continue
        a = act["attrib"]
        cr = ref.get(a.get("changeRequest")) if a.get("changeRequest") else None
        actions.append({"name": a.get("name"), "kind": a.get("kind", ACTION_DEFAULTS["kind"]), "mode": a.get("mode", ACTION_DEFAULTS["mode"]),
                        "support": [units[s]["id"] for s in refs(a.get("support")) if s in units],
                        "changeRequest": cr["attrib"].get("changeDescription") if cr else None})
    confirmed_ever = {p for p in present if any(status_at(decisions, p, t) == "confirmed" for t in range(1, last + 1))}
    retired_later = sorted(units[p]["id"] for p in confirmed_ever
                           if any(d["unit"] == p and d["cycle"] > last and d["status"] != "confirmed" for d in decisions))
    per_cycle = {}
    for t in range(1, last + 1):
        alive = [p for p, u in units.items() if u["cycle"] is not None and u["cycle"] <= t]
        statuses = [status_at(decisions, p, t) for p in alive]
        per_cycle[str(t)] = {"objets": len(alive), "confirmes": statuses.count("confirmed"), "tentative": statuses.count("tentative"),
                             "rejetes": statuses.count("rejected"), "nouveaux": sum(1 for p in alive if units[p]["cycle"] == t)}
    per_strategy = {}
    for p, u in present.items():
        row = per_strategy.setdefault(u["strategy"], {"objets": 0, "confirmed": 0, "tentative": 0, "rejected": 0,
                                                      "decisionsParCycle": {str(t): 0 for t in sorted(cycles)}, "familles": {}})
        row["objets"] += 1
        row[status_at(decisions, p, last)] = row.get(status_at(decisions, p, last), 0) + 1
    for d in decisions:
        if d["cycle"] in cycles and d["strategy"] in per_strategy:
            per_strategy[d["strategy"]]["decisionsParCycle"][str(d["cycle"])] += 1
            fam = per_strategy[d["strategy"]]["familles"]
            fam[d["family"]] = fam.get(d["family"], 0) + 1
    state = {"objets": len(present), "parStatut": dict(sorted(by_status.items(), key=lambda kv: str(kv[0]))), "parCycle": per_cycle,
             "parStrategie": dict(sorted(per_strategy.items(), key=lambda kv: str(kv[0]))),
             "decisions": sum(1 for d in decisions if d["cycle"] <= last), "confirmesAuDernierCycle": confirmed_last,
             "actions": actions, "actionsAppliquees": sum(1 for a in actions if a["mode"] == "applied"),
             "actionsProposees": sum(1 for a in actions if a["mode"] == "proposed"),
             "actionsAppliqueesSures": not retired_later, "confirmesRetiresPlusTard": retired_later, "limiteDesActions": boundary}
    return {"cycles": sorted(cycles), "lignes": [{k: v for k, v in r.items() if k not in ("path", "index", "unit")} | {"motif": motif(r)}
                                                for r in rows],
            "contenus": {units[r["unit"]]["id"]: units[r["unit"]]["content"] for r in rows if r["unit"] in units},
            "contenusComplets": {units[r["unit"]]["id"]: units[r["unit"]]["fullContent"] for r in rows if r["unit"] in units
                                 and units[r["unit"]]["fullContent"] != units[r["unit"]]["content"]},
            "etat": state, "candidats": representatives(rows, units, decisions, cycles)}


# Représentants commentés (décision de l'auteur, « Cycles 1 à 4 ») : k_a à k_d du §5.6, plus un candidat de s5 et un de s6.
REPRESENTATIVES = (("k_a", "s2"), ("k_b", "s4"), ("k_c", "s1"), ("k_d", "s3"), ("s5", "s5"), ("s6", "s6"))


def representatives(rows, units, decisions, cycles):
    """Pour chaque stratégie (préfixe), l'objet observé le plus tôt et, à égalité, de plus grande qualité à sa première observation ;
    pour k_a, le candidat de s2 rejeté pour conflit avec le domaine. Historique : toutes ses décisions des cycles retenus."""
    def pick(prefix, predicate=lambda r: True):
        mine = [r for r in rows if (r["strategy"] or "").startswith(prefix) and predicate(r)]
        if not mine:
            return None
        first = min(mine, key=lambda r: (r["cycle"], -(r["quality"] or 0.0), r["id"]))
        history = [{"cycle": r["cycle"], "statut": r["status"], "motif": motif(r), "qualite": r["quality"], "stabilite": r["stability"],
                    "seuil": r["accept"], "famille": r["family"], "tests": [r[t] for t in TESTS]}
                   for r in sorted(rows, key=lambda r: r["cycle"]) if r["id"] == first["id"]]
        return {"id": first["id"], "strategie": first["strategy"], "contenu": units[first["unit"]]["content"], "historique": history,
                "justification": first["justification"]}
    strategies = {}
    for r in rows:
        s = strategies.setdefault(r["strategy"], {"decisions": 0, "parCycle": {}})
        s["decisions"] += 1
        key = f"{r['status']} ({motif(r)})"
        s["parCycle"].setdefault(str(r["cycle"]), {}).setdefault(key, 0)
        s["parCycle"][str(r["cycle"])][key] += 1
    out = {label: pick(prefix) for label, prefix in REPRESENTATIVES}
    out["k_a"] = pick("s2", lambda r: r["reason"] == "domainConflict") or pick("s2")
    out["parStrategie"] = dict(sorted(strategies.items(), key=lambda kv: str(kv[0])))
    return out


def cross_check(result, run):
    """Décomptes lus dans le référentiel contre ceux que la sortie du run enregistre à chaque cycle (size, reinjection.newObjects)."""
    rows, ok = {}, True
    for c in run.get("cycles", []):
        t = str(c["cycle"])
        mine = result["etat"]["parCycle"].get(t)
        if mine is None:
            continue
        recorded = {"objets": c.get("size", {}).get("objects"), "confirmes": c.get("size", {}).get("confirmed"),
                    "tentative": c.get("size", {}).get("tentative"), "nouveaux": c.get("reinjection", {}).get("newObjects")}
        gaps = {k: [mine[k], v] for k, v in recorded.items() if v is not None and mine[k] != v}
        ok &= not gaps
        rows[t] = {"referentiel": mine, "sortieDuRun": recorded, "ecarts": gaps}
    return {"concordant": ok, "cycles": rows}


# ---------------------------------------------------------------------------------------------------------------------- sorties


def tex_escape(s):
    return re.sub(r"([_%&#$])", r"\\\1", s).replace("{", r"\{").replace("}", r"\}")


def num(x, digits=2):
    return r"\num{" + f"{x:.{digits}f}" + "}"


def mark(v):
    return {True: r"\checkmark", False: r"$\times$", None: "--"}[v]


def labels(result):
    """Objet → étiquette du tableau : « $k_a$ (s2-1-1) » pour k_a à k_d, l'identifiant pour les représentants de s5 et de s6."""
    out = {}
    for label, _ in REPRESENTATIVES:
        c = result["candidats"].get(label)
        if c:
            out[c["id"]] = (f"$k_{label[-1]}$ ({tex_escape(c['id'])})" if label.startswith("k_") else tex_escape(c["id"]))
    return out


def cycles_text(cycles):
    return f"cycles {cycles[0]} à {cycles[-1]}" if len(cycles) > 1 else f"cycle {cycles[0]}"


def deroule_table(result):
    """Déroulé réduit aux représentants (décision de l'auteur) : toutes leurs décisions des cycles retenus, par cycle."""
    names = labels(result)
    rows = [r for r in result["lignes"] if r["id"] in names]
    # Largeur déclarée : celle de la colonne de texte (tabularx, dernière colonne X) ; \footnotesize et \tabcolsep réduit pour que les
    # colonnes fixes y tiennent (le tableau en \small et p{3.6cm} débordait de 11,6 pt dans la thèse).
    lines = [r"\begin{table}[htbp]", r"\centering\footnotesize", r"\setlength{\tabcolsep}{4pt}",
             r"\begin{tabularx}{\linewidth}{cl l cccc rr >{\raggedright\arraybackslash}X}", r"\toprule",
             r"Cycle & Candidat & Famille & (V1e) & (V1) & (V2) & (V3) & $q$ & $n$ & Décision (motif) \\", r"\midrule"]
    previous = None
    for r in rows:
        if previous is not None and r["cycle"] != previous:
            lines.append(r"\midrule")
        cyc = str(r["cycle"]) if r["cycle"] != previous else ""
        previous = r["cycle"]
        q = num(r["quality"]) if r["quality"] is not None else "--"
        n = str(r["stability"]) if r["stability"] is not None else "--"
        lines.append(f"{cyc} & {names[r['id']]} & {r['family']} & " + " & ".join(mark(r[t]) for t in TESTS)
                     + f" & {q} & {n} & {r['status']} ({r['motif']}) \\\\")
    lines += [r"\bottomrule", r"\end{tabularx}",
              r"\caption{Déroulé des " + cycles_text(result["cycles"]) + r" (fenêtres de la présentation 2013B) de l'exécution C2 de S0, "
              r"graine 0, par le lanceur des campagnes (version du code de la génération 2), réduit aux candidats commentés : $k_a$ à $k_d$, "
              r"et un candidat de s5 et de s6. Tests de la \cref{def-validation} ; $q$ : qualité ; $n$ : stabilité ; -- : test non évalué. "
              r"Toutes les décisions : \cref{tab-illustration-g2-decompte} ; contenus : \cref{tab-illustration-g2-contenus}.}",
              r"\label{tab-illustration-g2-deroule}", r"\end{table}"]
    return "\n".join(lines) + "\n"


def count_table(result):
    """Décompte de toutes les décisions par stratégie et par cycle, et statut des objets à la fin du dernier cycle retenu."""
    cycles = [str(c) for c in result["cycles"]]
    lines = [r"\begin{table}[htbp]", r"\centering\small", r"\begin{tabular}{ll " + "r" * len(cycles) + r" rrr}", r"\toprule",
             r" & & \multicolumn{" + str(len(cycles)) + r"}{c}{Décisions au cycle} & \multicolumn{3}{c}{Objets à la fin du cycle "
             + cycles[-1] + r"} \\", r"\cmidrule(lr){3-" + str(2 + len(cycles)) + r"}\cmidrule(lr){" + str(3 + len(cycles)) + "-"
             + str(5 + len(cycles)) + "}",
             r"Stratégie & Famille & " + " & ".join(cycles) + r" & confirmés & en quarantaine & rejetés \\", r"\midrule"]
    totals = [0] * len(cycles)
    for s, v in result["etat"]["parStrategie"].items():
        family = max(v["familles"].items(), key=lambda kv: (kv[1], kv[0]))[0] if v["familles"] else "--"
        counts = [v["decisionsParCycle"][c] for c in cycles]
        totals = [a + b for a, b in zip(totals, counts)]
        lines.append(f"{tex_escape(s)} & {family} & " + " & ".join(str(n) for n in counts)
                     + f" & {v.get('confirmed', 0)} & {v.get('tentative', 0)} & {v.get('rejected', 0)} \\\\")
    st = result["etat"]["parStatut"]
    lines += [r"\midrule", r"Total & & " + " & ".join(str(n) for n in totals)
              + f" & {st.get('confirmed', 0)} & {st.get('tentative', 0)} & {st.get('rejected', 0)} \\\\", r"\bottomrule", r"\end{tabular}",
              r"\caption{Décisions de réinjection des " + cycles_text(result["cycles"]) + r" par stratégie, et statut des objets à la fin du "
              r"dernier cycle (famille : celle de la politique, $\theta$ par famille).}", r"\label{tab-illustration-g2-decompte}",
              r"\end{table}"]
    return "\n".join(lines) + "\n"


def contents_table(result):
    """Contenu des représentants, une ligne par objet, au cycle de sa première observation."""
    names = labels(result)
    first = {}
    for r in result["lignes"]:
        first.setdefault(r["id"], r["cycle"])
    lines = [r"{\small\begin{longtable}{cl>{\raggedright\arraybackslash}p{10cm}}",
             r"\caption{Contenu des candidats du \cref{tab-illustration-g2-deroule} (syntaxe de Manchester ; descripteurs de s3 : valeur "
             r"mesurée). Règles de s1 : règles à exceptions, de famille statistique ; correspondance de s5 : élément du schéma et IRI cible ; "
             r"prédictions de s6 : assertions comptées par classe.}\label{tab-illustration-g2-contenus}\\",
             r"\toprule", r"Cycle & Candidat & Contenu \\", r"\midrule", r"\endfirsthead", r"\toprule", r"Cycle & Candidat & Contenu \\",
             r"\midrule", r"\endhead"]
    for oid in sorted(names, key=lambda i: (first.get(i, 0), list(names).index(i))):
        text = result["contenus"].get(oid, "")
        lines.append(f"{first.get(oid, '')} & {names[oid]} & \\texttt{{\\footnotesize {tex_escape(text)}}} \\\\")
    lines += [r"\bottomrule", r"\end{longtable}}"]
    return "\n".join(lines) + "\n"


def observations(candidate, n):
    """La n-ième observation (1 ou 2) d'un candidat dans les cycles retenus, avec sa qualité, ou None."""
    seen = [h for h in (candidate or {}).get("historique", []) if h["qualite"] is not None]
    return seen[n - 1] if len(seen) >= n else None


def macros(result):
    state, cand = result["etat"], result["candidats"]
    values, missing = {}, {}
    values["Cycles"] = r"\num{" + str(len(result["cycles"])) + "}"
    values["Lignes"] = r"\num{" + str(sum(1 for r in result["lignes"] if r["id"] in labels(result))) + "}"
    values["Objets"] = r"\num{" + str(state["objets"]) + "}"
    values["Decisions"] = r"\num{" + str(state["decisions"]) + "}"
    values["Confirmes"] = r"\num{" + str(state["parStatut"].get("confirmed", 0)) + "}"
    values["Quarantaine"] = r"\num{" + str(state["parStatut"].get("tentative", 0)) + "}"
    values["Rejetes"] = r"\num{" + str(state["parStatut"].get("rejected", 0)) + "}"
    values["Retraits"] = r"\num{" + str(len(state["confirmesAuDernierCycle"])) + "}"
    values["ActionsProposees"] = r"\num{" + str(state["actionsProposees"]) + "}"
    if state["actionsAppliqueesSures"]:
        values["ActionsAppliquees"] = r"\num{" + str(state["actionsAppliquees"]) + "}"
    else:
        missing["ActionsAppliquees"] = ("décompte non sûr : objets confirmés pendant les cycles retenus puis retirés, dont les actions "
                                        "appliquées ont pu être supprimées : " + ", ".join(state["confirmesRetiresPlusTard"]))
    requests = [a["changeRequest"] for a in state["actions"] if a["changeRequest"]]
    if len(requests) == 1:
        values["Demande"] = tex_escape(requests[0])
    ka = cand["k_a"]
    if ka and " ; " not in ka["contenu"] and re.search(r"\b(SubClassOf|EquivalentTo|DisjointWith)\b", ka["contenu"]):
        values["Ka"] = r"\texttt{" + tex_escape(ka["contenu"]) + "}"
        if ka["justification"]:
            values["KaJustification"] = tex_escape(ka["justification"])
        else:
            missing["KaJustification"] = "k_a sans justification enregistrée"
        values["KaQualite"] = num(ka["historique"][0]["qualite"])
    else:
        missing["Ka"] = missing["KaJustification"] = "pas de candidat de s2 rejeté pour conflit avec le domaine, d'un seul axiome"
    # k_b (s4) et k_c (s1) : qualité à leurs deux premières observations, cycle de la première, seuil d'acceptation de leur famille.
    for key, name, strategy in (("k_b", "Kb", "s4"), ("k_c", "Kc", "s1")):
        c = cand[key]
        if c is None:
            for suffix in ("", "Cycle", "QualiteUn", "QualiteDeux", "Seuil"):
                missing[name + suffix] = f"aucun candidat de {strategy} ({key}) aux cycles retenus"
            continue
        values[name] = r"\texttt{" + tex_escape(c["contenu"]) + "}"
        values[name + "Cycle"] = r"\num{" + str(c["historique"][0]["cycle"]) + "}"
        for n, suffix in ((1, "QualiteUn"), (2, "QualiteDeux")):
            h = observations(c, n)
            if h:
                values[name + suffix] = num(h["qualite"])
            else:
                missing[name + suffix] = f"{key} n'est pas observé {n} fois aux cycles retenus"
        if c["historique"][0]["seuil"] is not None:
            values[name + "Seuil"] = num(c["historique"][0]["seuil"])
        else:
            missing[name + "Seuil"] = f"politique de {key} sans seuil d'acceptation"
    lines = ["% Fichier produit par scripts/g2_illustration_ch5.py ; ne pas le modifier à la main.",
             "% Rejeu de l'illustration du §5.6 avec le code de la génération 2 (écart D5-59)."]
    lines += [f"\\newcommand{{\\{MACRO_PREFIX}{k}}}{{{v}}}" for k, v in values.items()]
    return "\n".join(lines) + "\n", values, missing


def representativity(result):
    cand = result["candidats"]
    out = ["# Candidats de l'illustration rejouée, par stratégie (fichier produit par scripts/g2_illustration_ch5.py)", "",
           f"Cycles retenus : {', '.join(map(str, result['cycles']))}.", "", "| Stratégie | Décisions | Par cycle : statut (motif) |",
           "|---|---|---|"]
    for s, v in cand["parStrategie"].items():
        detail = " ; ".join(f"cycle {c} : " + ", ".join(f"{k} × {n}" for k, n in sorted(x.items())) for c, x in sorted(v["parCycle"].items()))
        out.append(f"| {s} | {v['decisions']} | {detail} |")
    out += ["", "| Candidat | Stratégie | Objet retenu | Historique (cycle : statut, motif, q, n, seuil de la famille) |", "|---|---|---|---|"]
    for k, label in REPRESENTATIVES:
        c = cand[k]
        if c is None:
            out.append(f"| {k} | {label} | aucun candidat aux cycles retenus | -- |")
            continue
        hist = " ; ".join(f"{h['cycle']} : {h['statut']}, {h['motif']}, q = {h['qualite']:.2f}, n = {h['stabilite']}, seuil {h['seuil']}"
                          if h["qualite"] is not None else f"{h['cycle']} : {h['statut']}, {h['motif']}" for h in c["historique"])
        out.append(f"| {k} | {c['strategie']} | {c['id']} : `{c['contenu']}` | {hist} |")
    if cand["k_a"] and cand["k_a"]["justification"]:
        out += ["", f"Justification de k_a : `{cand['k_a']['justification']}`"]
    return "\n".join(out) + "\n"


# ---------------------------------------------------------------------------------------------------------------------- entrée


def lock_allows(tool, holder):
    tool = pathlib.Path(tool)
    if not tool.exists():
        return False
    p = subprocess.run([sys.executable, "-I", "-X", "utf8", str(tool), "etat", "--json"], capture_output=True, text=True, encoding="utf-8",
                       errors="replace")
    try:
        state = json.loads(p.stdout)
    except json.JSONDecodeError:
        return False
    lock = state.get("verrou") or {}
    return state.get("etat") == "libre" or (state.get("etat") == "tenu" and bool(holder) and lock.get("par") == holder
                                             and lock.get("phase") == "creneau")


def git(root, *args):
    return subprocess.run(["git", "-C", str(root), *args], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout.strip()


def file_sha(path):
    return hashlib.sha256(pathlib.Path(path).read_bytes()).hexdigest()


def option(args, name, default=None):
    return args[args.index(name) + 1] if name in args else default


def positional(args):
    out, skip = [], False
    for a in args:
        if skip:
            skip = False
        elif a.startswith("--"):
            skip = True
        else:
            out.append(a)
    return out


def run(xmi, run_json, cycles, folder):
    run_data = json.loads(pathlib.Path(run_json).read_text(encoding="utf-8"))
    expected = run_data["metadata"]["configuration"]["referentielSha256"]
    before = sha256_of(xmi)
    if before != expected:
        raise SystemExit(f"empreinte du référentiel {before} différente de celle du run {expected}")
    result = extract(Referential(xmi), cycles)
    after = sha256_of(xmi)
    if after != before:
        raise SystemExit("le référentiel a changé pendant la lecture")
    result["controleSortieDuRun"] = cross_check(result, run_data)
    folder = pathlib.Path(folder)
    folder.mkdir(parents=True, exist_ok=True)
    tex_macros, values, missing = macros(result)
    files = {"tab-deroule-g2.tex": deroule_table(result), "tab-decompte-g2.tex": count_table(result), "tab-contenus-g2.tex": contents_table(result),
             "chiffres-illustration-g2.tex": tex_macros, "representativite.md": representativity(result)}
    result["macros"] = {"definies": {MACRO_PREFIX + k: v for k, v in values.items()},
                        "nonDefinies": {MACRO_PREFIX + k: v for k, v in missing.items()}}
    meta = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": git(ROOT, "rev-parse", "HEAD"),
            "arbreModifie": bool(git(ROOT, "status", "--porcelain", "--", ".", ":(exclude)results")), "python": sys.version.split()[0],
            "script": {"chemin": "scripts/g2_illustration_ch5.py", "sha256": file_sha(__file__)},
            "sources": {"referentiel": {"chemin": str(xmi), "sha256Avant": before, "sha256Apres": after, "sha256DuRun": expected},
                        "sortieDuRun": {"chemin": str(run_json), "sha256": file_sha(run_json)}},
            "execution": {k: run_data["metadata"]["configuration"].get(k) for k in ("scenario", "method", "dataSeed", "replica")}}
    files["deroule.json"] = json.dumps({"metadata": meta, **result}, ensure_ascii=False, indent=2) + "\n"
    for name, text in files.items():
        (folder / name).write_text(text, encoding="utf-8", newline="\n")
    manifest = {"version du code": meta["commit"], "script": meta["script"], "sources": meta["sources"],
                "fichiers": [{"chemin": name, "sha256": file_sha(folder / name)} for name in sorted(files)]}
    (folder / "MANIFESTE.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    return result, missing


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    args = argv[1:]
    names = positional(args)
    if len(names) != 2:
        print(__doc__)
        return 64
    if not lock_allows(option(args, "--verrou", HERE / "g2_verrou.py"), option(args, "--par", "")):
        raise SystemExit("verrou : la machine doit être libre, ou tenue par l'atelier (--par) en créneau")
    cycles = [int(x) for x in option(args, "--cycles", "1,2,3,4").split(",")]
    folder = option(args, "--dossier", ROOT / "results/G2/illustration-ch5-g2")
    result, missing = run(names[0], names[1], cycles, folder)
    s = result["etat"]
    print(f"cycles {result['cycles']} : {len(result['lignes'])} décisions au tableau, {s['objets']} objets, {s['parStatut']}, "
          f"{s['actionsAppliquees']} actions appliquées ({'sûr' if s['actionsAppliqueesSures'] else 'NON SÛR'}), "
          f"{s['actionsProposees']} proposées ; sortie du run {'concordante' if result['controleSortieDuRun']['concordant'] else 'DISCORDANTE'} ; "
          f"macros non définies : {sorted(missing)}")
    print(f"écrit dans {folder}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
