# Licences et parties tierces

## Code et documents de la thèse — licence MIT

Sauf mention contraire ci-dessous, les fichiers de ce dépôt ont été écrits pour la thèse de
Fabrice Razafindraibe et sont distribués sous la licence MIT (fichier `LICENSE`) : `pom.xml`,
`modules/`, `models/` (sauf `models/cwm/`), `spec/`, `docs/`, `config/`, `data/` (fichiers
présents), `scripts/`, les registres d'écarts `DEVIATIONS*.md`, et les scripts de génération des
rapports dans `results/` (`*.py`).

## Résultats de l'expérience E3G2 — CC BY 4.0

Les résultats de l'expérience (`results/`, sauf les scripts `*.py`) sont distribués sous la licence
Creative Commons Attribution 4.0 International (CC BY 4.0,
https://creativecommons.org/licenses/by/4.0/).

Attribution demandée : Fabrice Razafindraibe, résultats de l'expérience E3G2 (gouvernance par
méta-apprentissage dans le CWM, génération 2, thèse de doctorat, Université de Fianarantsoa), dépôt
`these-cwm-knowledge-e3g2`, 2026. Ces résultats dérivent d'OULAD, qui doit aussi être cité (voir
plus bas).

## Projet « Eclipse CWM » de Joern Dinkla — Eclipse Public License 1.0

Les fichiers suivants viennent du projet « Eclipse CWM » de Joern Dinkla et restent sous
l'Eclipse Public License 1.0 (texte complet : `epl-v10.html`). Ils sont repris sans
modification.

- `net.dinkla.cwm/` : code Java du CWM 1.1 généré par EMF (2014), compilé tel quel par
  `modules/cwm-generated`.
- `net.dinkla.mof2ecore/` : conversion XSLT de MOF 1.4 vers Ecore et ses sorties
  (`generated/models/cwm.ecore`, `cwm.genmodel`). Ce dossier contient aussi, tels qu'ils
  figurent dans le projet d'origine, les fichiers XMI des métamodèles publiés par l'OMG
  (`mofmodels/` : CWM, UML 1.4) et la bibliothèque Apache `lib/commons-cli-1.0.jar`
  (licence propre : `lib/LICENSE.txt`).
- `models/cwm/cwm.ecore` : copie à l'identique de `net.dinkla.mof2ecore/generated/models/cwm.ecore`
  (voir `models/cwm/ORIGINE.txt`).

Les plugins d'éditeur du projet d'origine (`net.dinkla.cwm.edit`, `net.dinkla.cwm.editor`,
`net.dinkla.cwm.feature`, `net.dinkla.cwm.tests`) ne servent pas aux expériences et ne sont pas
repris ici.

Notice d'origine du projet (texte de son `README.md`, reproduit tel quel) :

> (c) 2007 - 2014 Joern Dinkla, www.dinkla.com
>
> A prototypical editor for the Common Warehouse Metamodel (CWM) in the Eclipse Modeling Framework (EMF).
>
> This code is in the alpha stage and currently not maintained.
>
> See http://dinkla.net/en/programming/eclipse-cwm.html (english)
> or  http://dinkla.net/de/programming/eclipse-cwm.html (german).

## Common Warehouse Metamodel

Le CWM 1.1 est une spécification de l'Object Management Group (OMG, document formal/03-03-02).

## Open University Learning Analytics Dataset (OULAD) — CC BY 4.0

Les fichiers CSV d'OULAD ne sont **pas** inclus dans ce dépôt (voir le `README.md`). Les
résultats de `results/` en dérivent. OULAD est distribué sous la licence Creative Commons
Attribution 4.0 International (CC BY 4.0, https://creativecommons.org/licenses/by/4.0/).

Citation demandée :

> Kuzilek J., Hlosta M., Zdrahal Z. Open University Learning Analytics dataset.
> *Scientific Data* 4:170171 (2017). doi:10.1038/sdata.2017.171

Copie du dépôt UCI : Kuzilek, J., Hlosta, M. et Zdrahal, Z. (2015). *Open University Learning
Analytics dataset* [jeu de données]. UCI Machine Learning Repository. doi:10.24432/C5KK69

Le fichier `data/oulad/hierarchie-module.csv` ne fait pas partie d'OULAD : il a été construit
pour les expériences (voir `data/oulad/README.md`).
