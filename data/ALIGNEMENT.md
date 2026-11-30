# Table d'alignement des noms (cas d'étude)

`alignement-cas-etude.csv` est la table « fournie par le concepteur » de la section 4.6.2 : elle
indique, pour un élément CWM, le symbole de l'ontologie qu'il désigne (IRI existant) ou le nom
local du symbole nouveau à créer (`new:<nom>`). Les éléments absents de la table reçoivent un
symbole nouveau, nommé d'après l'élément, dans l'espace `http://fianarantsoa.mg/these/schema#`.

Elle reproduit les choix du tableau 4.8 : `Evaluation` et `Domaine` sont des symboles nouveaux,
`Module`, `Programme`, `note`, `releveDe` et `rattacheA` des symboles existants, et la clé étrangère
`id_etudiant` donne la propriété nouvelle `concerne`. Clés des éléments :

| Clé | Élément CWM |
|---|---|
| `Table:<table>` | `Relational::Table` |
| `Column:<table>.<colonne>` | `Relational::Column` |
| `ForeignKey:<table>(<colonnes>)` | `Relational::ForeignKey` |
| `Dimension:<dimension>` | `Olap::Dimension` (règle O1, concept du niveau de base) |
| `Level:<dimension>/<niveau>` | `Olap::Level` (règle O2) |
| `Association:<dimension>/<niveau>` | association du niveau vers son parent (règle O3) |
| `MemberSelection:<dimension>/<sélection>` | `Olap::MemberSelection` (règle O5) |
| `Concept:<concept>` | `BusinessNomenclature::Concept` (règle N1) |
