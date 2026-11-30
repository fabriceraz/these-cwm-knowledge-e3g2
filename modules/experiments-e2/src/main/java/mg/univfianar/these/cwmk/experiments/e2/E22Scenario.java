package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Statistic;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Scénario aléatoire de réinjection pour les tests par propriétés d'E2.2 (graine journalisée) :
 * <ol>
 *   <li>un schéma relationnel (tables T0…Tn-1, clé primaire id, colonne v facultative, clés étrangères ref), importé
 *       dans le CWM et transformé par T_MD→K : symboles, correspondances « réalise » et axiomes du schéma ;</li>
 *   <li>une ontologie de l'expert O^e cohérente sur ces symboles : sous-classes, disjonctions et, une fois sur deux,
 *       le motif de la section 4.6 (un concept X ⊑ C_k ⊓ ∃r.Ci ⊓ ∃r.Cj, Ci et Cj disjoints) ;</li>
 *   <li>une ABox induite A_D cohérente avec O^e, individus deux à deux distincts (D-37), avec des valeurs hors plage
 *       et des successeurs multiples, qui exercent (V2) ;</li>
 *   <li>trois cycles de candidats : sous-classes et disjonctions (avec paires conflictuelles, exemple 5.1), co-domaines
 *       (K1), cardinalités ≤1 (K3, en conflit avec le motif 4.6), existentiels (K5, ρ), descripteurs statistiques ;
 *       réémissions (réobservations, parfois sous une forme équivalente), réobservations dépendantes (connaissance de
 *       fond ou contrainte de chargement).</li>
 * </ol>
 */
final class E22Scenario {

    static final String NS = "http://www.univ-fianarantsoa.mg/these/e22#";
    static final String TS = "2026-10-27T00:00:00Z";

    final long seed;
    final String ddl;
    final List<EObject> roots;
    final Map<String, OWLClass> classes = new LinkedHashMap<>();
    final Map<String, OWLDataProperty> values = new LinkedHashMap<>();
    final Map<String, OWLObjectProperty> refs = new LinkedHashMap<>();
    final Map<String, EObject> columns = new LinkedHashMap<>();
    final Set<OWLAxiom> expert = new LinkedHashSet<>();
    final Set<OWLAxiom> abox = new LinkedHashSet<>();
    final List<List<Candidate>> cycles = new ArrayList<>();
    final Set<String> rho = new LinkedHashSet<>();
    boolean pattern46;
    boolean conflictingPair;
    private final OWLDataFactory df = OWLManager.getOWLDataFactory();
    private final Random rnd;
    /** Candidats des paires conflictuelles : qualité élevée, réémis ensemble et indépendamment au cycle suivant. */
    private final Set<String> pairMembers = new HashSet<>();
    /** Objet d'origine (premier candidat) de chaque candidat réémis. */
    private final Map<String, String> origin = new LinkedHashMap<>();
    private int counter;

    private E22Scenario(long seed, CwmObjects f, int cycleCount, DualOracle oracle) throws Exception {
        this.seed = seed;
        this.rnd = new Random(seed);
        int n = 3 + rnd.nextInt(3);
        StringBuilder sql = new StringBuilder();
        for (int t = 0; t < n; t++) {
            sql.append("CREATE TABLE T").append(t).append(" (id INTEGER NOT NULL PRIMARY KEY, v INTEGER");
            if (t > 0 && rnd.nextInt(3) != 0) {
                sql.append(", ref INTEGER REFERENCES T").append(rnd.nextInt(t)).append("(id)");
            }
            sql.append(");\n");
        }
        this.ddl = sql.toString();
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:e22_" + seed + ";DATABASE_TO_UPPER=FALSE")) {
            try (Statement st = c.createStatement()) {
                for (String s : ddl.split(";\n")) {
                    if (!s.isBlank()) {
                        st.execute(s);
                    }
                }
            }
            RelationalImporter.Result model = new RelationalImporter(f).importSchema(c, "e22", "PUBLIC");
            TransfoContext ctx = new TransfoContext(f, NS, "schema-e22", TS, Map.of(), List.of());
            new Md2k(ctx, Md2k.Config.all()).run(List.of(model.catalog()));
            roots = new ArrayList<>(List.of(model.catalog()));
            roots.addAll(ctx.roots());
            for (EObject corr : ctx.correspondences()) {
                if (!corr.eClass().getName().equals("RealizationCorrespondence")) {
                    continue;
                }
                EObject source = (EObject) CwmObjects.get(corr, "source");
                IRI iri = IRI.create((String) CwmObjects.get((EObject) CwmObjects.get(corr, "target"), "uri"));
                String name = (String) CwmObjects.get(source, "name");
                switch (source.eClass().getName()) {
                    case "Table" -> classes.put(name, df.getOWLClass(iri));
                    case "Column" -> {
                        String table = (String) CwmObjects.get(source.eContainer(), "name");
                        if (name.equals("v")) {
                            values.put(table, df.getOWLDataProperty(iri));
                            columns.put(table, source);
                        }
                    }
                    case "ForeignKey" -> refs.put((String) CwmObjects.get(source.eContainer(), "name"),
                            df.getOWLObjectProperty(iri));
                    default -> {
                    }
                }
            }
        }
        buildExpert(oracle);
        buildAbox(oracle);
        for (int t = 1; t <= cycleCount; t++) {
            cycles.add(candidates(t));
        }
    }

    static E22Scenario generate(long seed, LearningMetamodel.Extended mm, int cycles, DualOracle oracle) throws Exception {
        return new E22Scenario(seed, new CwmObjects(mm.cwm(), mm.addedPackages()), cycles, oracle);
    }

    /** Référentiel neuf (même scénario) : modèle CWM, sorties de T_MD→K et O^e. */
    Repository repository(LearningMetamodel.Extended mm) throws Exception {
        E22Scenario fresh = new E22Scenario(seed, new CwmObjects(mm.cwm(), mm.addedPackages()), 0, null);
        return new Repository(mm, fresh.roots, expert, NS.replace("#", "") + "/expert", TS);
    }

    /**
     * Candidats du cycle t (1…), les éléments du CWM décrits par les descripteurs statistiques étant pris dans
     * {@code repo} (colonne v de la table de même nom).
     */
    List<Candidate> cycle(int t, Repository repo) {
        Map<String, EObject> byTable = new LinkedHashMap<>();
        repo.resource().getAllContents().forEachRemaining(o -> {
            if (o.eClass().getName().equals("Column") && "v".equals(CwmObjects.get(o, "name"))) {
                byTable.put((String) CwmObjects.get(o.eContainer(), "name"), o);
            }
        });
        List<Candidate> out = new ArrayList<>();
        for (Candidate c : cycles.get(t - 1)) {
            if (c.statistic() == null) {
                out.add(c);
                continue;
            }
            Statistic s = c.statistic();
            String table = (String) CwmObjects.get(s.describes().get(0).eContainer(), "name");
            out.add(new Candidate(c.id(), c.strategy(), c.family(), c.level(), c.content(),
                    new Statistic(s.quantity(), s.kind(), s.estimate(), s.sampleSize(), List.of(byTable.get(table))),
                    c.quality(), c.background(), c.loadConstraints()));
        }
        return out;
    }

    private List<String> tables() {
        return new ArrayList<>(classes.keySet());
    }

    // ------------------------------------------------------------------ O^e

    private void buildExpert(DualOracle oracle) {
        if (oracle == null) {
            return; // référentiel neuf : O^e est repris du scénario d'origine
        }
        for (int attempt = 0; attempt < 20; attempt++) {
            expert.clear();
            pattern46 = false;
            List<String> t = tables();
            Set<List<String>> disjoint = new HashSet<>();
            for (int i = 0; i < t.size(); i++) {
                for (int j = i + 1; j < t.size(); j++) {
                    int roll = rnd.nextInt(10);
                    if (roll < 3) {
                        expert.add(df.getOWLDisjointClassesAxiom(classes.get(t.get(i)), classes.get(t.get(j))));
                        disjoint.add(List.of(t.get(i), t.get(j)));
                    } else if (roll < 5) {
                        expert.add(df.getOWLSubClassOfAxiom(classes.get(t.get(j)), classes.get(t.get(i))));
                    }
                }
            }
            if (!refs.isEmpty() && !disjoint.isEmpty() && rnd.nextBoolean()) {
                // Motif de la section 4.6 : X ⊑ C_k, X ⊑ ∃r.Ci, X ⊑ ∃r.Cj, Ci ⊓ Cj ⊑ ⊥ ; « C_k ⊑ ≤1 r » rend X insatisfiable.
                String k = new ArrayList<>(refs.keySet()).get(rnd.nextInt(refs.size()));
                List<String> pair = new ArrayList<>(disjoint).get(rnd.nextInt(disjoint.size()));
                OWLClass x = df.getOWLClass(IRI.create(NS + "X"));
                OWLObjectProperty r = refs.get(k);
                expert.add(df.getOWLSubClassOfAxiom(x, classes.get(k)));
                expert.add(df.getOWLSubClassOfAxiom(x, df.getOWLObjectSomeValuesFrom(r, classes.get(pair.get(0)))));
                expert.add(df.getOWLSubClassOfAxiom(x, df.getOWLObjectSomeValuesFrom(r, classes.get(pair.get(1)))));
                pattern46 = true;
            }
            DualOracle.Analysis a = oracle.analyse(expert);
            if (a.consistent() && a.unsatisfiable().isEmpty()) {
                return;
            }
        }
        // Repli : O^e vide (toujours cohérente).
        expert.clear();
        pattern46 = false;
    }

    // ------------------------------------------------------------------ A_D

    private void buildAbox(DualOracle oracle) {
        if (oracle == null) {
            return;
        }
        for (int attempt = 0; attempt < 20; attempt++) {
            abox.clear();
            Map<String, List<OWLIndividual>> individuals = new LinkedHashMap<>();
            List<OWLIndividual> all = new ArrayList<>();
            for (String t : tables()) {
                int m = 2 + rnd.nextInt(3);
                List<OWLIndividual> rows = new ArrayList<>();
                for (int i = 1; i <= m; i++) {
                    OWLIndividual ind = df.getOWLNamedIndividual(IRI.create(NS + t + "_" + i));
                    rows.add(ind);
                    all.add(ind);
                    abox.add(df.getOWLClassAssertionAxiom(classes.get(t), ind));
                    if (values.containsKey(t) && rnd.nextInt(5) != 0) {
                        int v = rnd.nextInt(8) == 0 ? 150 : rnd.nextInt(101);
                        abox.add(df.getOWLDataPropertyAssertionAxiom(values.get(t), ind, v));
                    }
                }
                individuals.put(t, rows);
            }
            for (Map.Entry<String, OWLObjectProperty> e : refs.entrySet()) {
                String target = referenced(e.getKey());
                if (target == null) {
                    continue;
                }
                for (OWLIndividual a : individuals.get(e.getKey())) {
                    List<OWLIndividual> targets = individuals.get(target);
                    abox.add(df.getOWLObjectPropertyAssertionAxiom(e.getValue(), a, targets.get(rnd.nextInt(targets.size()))));
                    if (rnd.nextInt(6) == 0 && targets.size() > 1) {
                        abox.add(df.getOWLObjectPropertyAssertionAxiom(e.getValue(), a, targets.get(rnd.nextInt(targets.size()))));
                    }
                }
            }
            abox.add(df.getOWLDifferentIndividualsAxiom(all));
            Set<OWLAxiom> withExpert = new HashSet<>(expert);
            withExpert.addAll(abox);
            if (oracle.consistent(withExpert).value()) {
                return;
            }
        }
        abox.clear();
    }

    private String referenced(String table) {
        for (String line : ddl.split("\n")) {
            if (line.startsWith("CREATE TABLE " + table + " ") && line.contains("REFERENCES ")) {
                String after = line.substring(line.indexOf("REFERENCES ") + 11);
                return after.substring(0, after.indexOf('('));
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ candidats

    private List<Candidate> candidates(int t) {
        List<Candidate> out = new ArrayList<>();
        List<String> tb = tables();
        int count = 4 + rnd.nextInt(4);
        for (int i = 0; i < count; i++) {
            String a = tb.get(rnd.nextInt(tb.size()));
            String b = tb.get(rnd.nextInt(tb.size()));
            switch (rnd.nextInt(6)) {
                case 0 -> {
                    if (!a.equals(b)) {
                        Candidate sub = candidate(t, "s1", Family.LOGICAL, Level.TBOX,
                                Set.of(df.getOWLSubClassOfAxiom(classes.get(a), classes.get(b))));
                        if (rnd.nextInt(3) == 0) {
                            // Paire conflictuelle injectée (exemple 5.1) : chacun compatible, ensemble ils rendent C_a
                            // insatisfiable ; qualité élevée et réémission conjointe, pour qu'ils puissent être confirmés
                            // au même cycle.
                            Candidate dis = candidate(t, "s2", Family.LOGICAL, Level.TBOX,
                                    Set.of(df.getOWLDisjointClassesAxiom(classes.get(a), classes.get(b))));
                            sub = high(sub);
                            dis = high(dis);
                            pairMembers.add(sub.id());
                            pairMembers.add(dis.id());
                            out.add(sub);
                            out.add(dis);
                            conflictingPair = true;
                        } else {
                            out.add(sub);
                        }
                    }
                }
                case 1 -> {
                    if (!a.equals(b)) {
                        out.add(candidate(t, "s2", Family.LOGICAL, Level.TBOX,
                                Set.of(df.getOWLDisjointClassesAxiom(classes.get(a), classes.get(b)))));
                    }
                }
                case 2 -> {
                    if (values.containsKey(a)) {
                        out.add(candidate(t, "s1", Family.STRUCTURAL, Level.STRUCTURE, Set.of(df.getOWLSubClassOfAxiom(
                                df.getOWLThing(), df.getOWLDataAllValuesFrom(values.get(a),
                                        df.getOWLDatatypeMinMaxInclusiveRestriction(0, 100))))));
                    }
                }
                case 3 -> {
                    if (!refs.isEmpty()) {
                        String k = new ArrayList<>(refs.keySet()).get(rnd.nextInt(refs.size()));
                        out.add(candidate(t, "s2", Family.STRUCTURAL, Level.STRUCTURE, Set.of(df.getOWLSubClassOfAxiom(
                                classes.get(k), df.getOWLObjectMaxCardinality(1, refs.get(k))))));
                    }
                }
                case 4 -> {
                    if (values.containsKey(a)) {
                        if (rnd.nextBoolean()) {
                            rho.add(classes.get(a).getIRI().toString());
                        }
                        out.add(candidate(t, "s4", Family.LOGICAL, Level.TBOX, Set.of(df.getOWLSubClassOfAxiom(
                                classes.get(a), df.getOWLDataSomeValuesFrom(values.get(a), df.getIntegerOWLDatatype())))));
                    }
                }
                default -> {
                    if (columns.containsKey(a)) {
                        double est = 40 + rnd.nextInt(21);
                        out.add(new Candidate(id(t), "s3", Family.STATISTICAL, Level.METADATA, Set.of(),
                                new Statistic("distribution:" + a + ".v", "distribution", est, 10 + rnd.nextInt(90),
                                        List.of(columns.get(a))), quality(), Set.of(), Set.of()));
                    }
                }
            }
        }
        // Réémissions des candidats du cycle précédent : réobservations, parfois équivalentes, parfois dépendantes.
        if (t > 1) {
            for (Candidate prev : cycles.get(t - 2)) {
                boolean pair = pairMembers.contains(prev.id());
                if (!pair && rnd.nextInt(10) >= 6) {
                    continue;
                }
                Set<OWLAxiom> content = prev.content();
                Statistic stat = prev.statistic();
                if (!content.isEmpty() && content.size() == 1 && rnd.nextInt(3) == 0
                        && content.iterator().next() instanceof org.semanticweb.owlapi.model.OWLSubClassOfAxiom sc
                        && !sc.getSubClass().isAnonymous()) {
                    // Forme équivalente : C ≡ C ⊓ D au lieu de C ⊑ D.
                    content = Set.of(df.getOWLEquivalentClassesAxiom(sc.getSubClass(),
                            df.getOWLObjectIntersectionOf(sc.getSubClass(), sc.getSuperClass())));
                }
                if (stat != null) {
                    stat = new Statistic(stat.quantity(), stat.kind(), stat.estimate() * (1 + (rnd.nextDouble() - 0.5) * 0.06),
                            stat.sampleSize(), stat.describes());
                }
                Set<String> background = Set.of();
                Set<OWLAxiom> load = Set.of();
                int dep = pair ? -1 : rnd.nextInt(10);
                if (dep == 0) {
                    background = Set.of(origin.get(prev.id()));
                } else if (dep == 1 && !content.isEmpty()) {
                    load = prev.content();
                }
                String id = id(t);
                origin.put(id, origin.get(prev.id()));
                if (pair) {
                    pairMembers.add(id);
                }
                out.add(new Candidate(id, prev.strategy(), prev.family(), prev.level(), content, stat,
                        Math.min(1, Math.max(0, prev.quality() + (rnd.nextDouble() - 0.5) * 0.1)), background, load));
            }
        }
        return out;
    }

    private Candidate candidate(int t, String strategy, Family family, Level level, Set<OWLAxiom> content) {
        return new Candidate(id(t), strategy, family, level, content, null, quality(), Set.of(), Set.of());
    }

    private Candidate high(Candidate c) {
        return new Candidate(c.id(), c.strategy(), c.family(), c.level(), c.content(), c.statistic(),
                Math.round((0.9 + 0.1 * rnd.nextDouble()) * 1000) / 1000.0, c.background(), c.loadConstraints());
    }

    private double quality() {
        return Math.round((0.4 + 0.6 * rnd.nextDouble()) * 1000) / 1000.0;
    }

    private String id(int t) {
        String id = "c" + t + "-" + (++counter);
        origin.putIfAbsent(id, id);
        return id;
    }
}
