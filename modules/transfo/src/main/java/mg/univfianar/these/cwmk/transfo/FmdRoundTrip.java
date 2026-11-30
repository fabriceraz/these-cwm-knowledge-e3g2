package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.reasoner.UnsupportedEntailmentTypeException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Aller-retour K→MD→K (proposition 4.5 (ii), expérience E1.5) : un ensemble d'axiomes de la
 * forme des règles K1–K6, sur des symboles réalisés (F_MD), est traduit en structures CWM par
 * T_K→MD, puis T_MD→K est appliquée de nouveau au modèle CWM modifié. Mesures : chaque axiome
 * de F_MD est-il impliqué par le résultat du second passage ? Le second passage crée-t-il des
 * symboles ? Les axiomes hors F_MD laissent-ils le modèle CWM inchangé ?
 */
public final class FmdRoundTrip {

    /** Axiome soumis à l'aller-retour, avec la règle attendue (K1–K6) ou « hors F_MD ». */
    public record Probe(String id, String expected, EObject axiom) {
    }

    public record AxiomResult(String id, String expected, String axiom, String appliedRule, String k2md,
                              String preservedAfterRoundTrip) {
    }

    public record Report(List<AxiomResult> axioms, int cwmObjectsBefore, int cwmObjectsAfterOutsideFmd,
                         int cwmObjectsAfterFmd, int secondPassNewSymbols, int secondPassAxioms, List<String> log) {
    }

    /** Fabrique des axiomes sondes, sur les symboles d'un premier passage de T_MD→K. */
    public static final class Builder {
        private final CwmObjects f;
        private final TransfoContext pass1;
        public final EObject ontology;
        public final EObject unit;
        private final List<Probe> probes = new ArrayList<>();
        private int counter;

        public Builder(CwmObjects f, TransfoContext pass1, String ns) {
            this.f = f;
            this.pass1 = pass1;
            this.ontology = f.create("Ontology::Ontology", "axiomes-fmd");
            CwmObjects.set(ontology, "uri", ns + "fmd");
            this.unit = f.create("AcquiredExplicit::ExplicitKnowledge", "explicite-axiomes-fmd");
            CwmObjects.setEnum(unit, "kind", "domain");
            CwmObjects.set(unit, "source", "E1.5 : axiomes de réinjection (F_MD et hors F_MD)");
        }

        public List<Probe> probes() {
            return probes;
        }

        public List<EObject> roots() {
            return List.of(ontology, unit);
        }

        /** Symbole réalisé par l'élément CWM au premier passage. */
        public EObject sym(EObject cwmElement) {
            return Objects.requireNonNull(pass1.realized(cwmElement), "élément non réalisé");
        }

        public EObject entity(String metaclass, String iri) {
            EObject e = pass1.existing(iri);
            if (e == null) {
                e = f.create(metaclass, TransfoContext.localName(iri));
                CwmObjects.set(e, "uri", iri);
                CwmObjects.add(ontology, "element", e);
            }
            return e;
        }

        public EObject newClass(String iri) {
            EObject e = f.create("Ontology::AtomicClass", TransfoContext.localName(iri));
            CwmObjects.set(e, "uri", iri);
            CwmObjects.add(ontology, "element", e);
            return e;
        }

        public EObject thing() {
            return entity("Ontology::AtomicClass", Md2k.OWL_THING);
        }

        public EObject datatype(String local) {
            return entity("Ontology::Datatype", Md2k.XSD + local);
        }

        private EObject expr(String metaclass) {
            EObject e = f.create(metaclass, "fmd-ce" + (++counter));
            CwmObjects.add(ontology, "element", e);
            return e;
        }

        public EObject some(EObject p, EObject filler) {
            EObject e = expr("Ontology::SomeValuesFrom");
            CwmObjects.set(e, "onProperty", p);
            CwmObjects.set(e, "someValuesFrom", filler);
            return e;
        }

        public EObject all(EObject p, EObject filler) {
            EObject e = expr("Ontology::AllValuesFrom");
            CwmObjects.set(e, "onProperty", p);
            CwmObjects.set(e, "allValuesFrom", filler);
            return e;
        }

        public EObject maxOne(EObject p) {
            EObject e = expr("Ontology::CardinalityRestriction");
            CwmObjects.set(e, "onProperty", p);
            CwmObjects.setEnum(e, "kind", "max");
            CwmObjects.set(e, "cardinality", 1);
            return e;
        }

        public EObject facetRange(String xsd, String facet, String value) {
            EObject dt = datatype(xsd);
            EObject r = expr("Ontology::DatatypeRestriction");
            CwmObjects.set(r, "onDatatype", dt);
            EObject fr = f.create("Ontology::FacetRestriction", "fmd-facet" + (++counter));
            CwmObjects.set(fr, "facet", Md2k.XSD + facet);
            EObject lit = f.create("Ontology::Literal", "fmd-lit" + counter);
            CwmObjects.set(lit, "lexicalForm", value);
            CwmObjects.set(lit, "datatype", dt);
            CwmObjects.set(fr, "value", lit);
            CwmObjects.add(r, "facet", fr);
            return r;
        }

        private EObject axiom(String metaclass) {
            EObject a = f.create(metaclass, "fmd-ax" + (++counter) + "-" + metaclass.substring(metaclass.lastIndexOf(':') + 1));
            CwmObjects.add(ontology, "element", a);
            CwmObjects.add(unit, "content", a);
            return a;
        }

        public Builder subClassOf(String id, String expected, EObject sub, EObject sup) {
            EObject a = axiom("DL::SubClassOf");
            CwmObjects.set(a, "subClass", sub);
            CwmObjects.set(a, "superClass", sup);
            probes.add(new Probe(id, expected, a));
            return this;
        }

        public Builder disjoint(String id, String expected, EObject... classes) {
            EObject a = axiom("DL::DisjointClasses");
            for (EObject c : classes) {
                CwmObjects.add(a, "classes", c);
            }
            probes.add(new Probe(id, expected, a));
            return this;
        }

        public Builder hasKey(String id, String expected, EObject cls, EObject... properties) {
            EObject a = axiom("DL::HasKey");
            CwmObjects.set(a, "keyClass", cls);
            for (EObject p : properties) {
                CwmObjects.add(a, "properties", p);
            }
            probes.add(new Probe(id, expected, a));
            return this;
        }
    }

    private FmdRoundTrip() {
    }

    /**
     * @param existing racines présentes (CWM, Oe, résultat du premier passage, axiomes sondes)
     */
    public static Report run(CwmObjects f, List<EObject> cwmRoots, List<EObject> existing, Builder probes,
                             java.util.Map<String, String> alignment, Md2k.Config config, String ns, String timestamp)
            throws Exception {
        int before = count(cwmRoots);
        TransfoContext k = new TransfoContext(f, ns, "T_K->MD", timestamp, alignment, existing);
        K2md outside = new K2md(k, true);
        outside.run(probes.probes().stream().filter(p -> p.expected().startsWith("hors")).map(Probe::axiom).toList());
        int afterOutside = count(cwmRoots);
        K2md fmd = new K2md(k, true);
        fmd.run(probes.probes().stream().filter(p -> !p.expected().startsWith("hors")).map(Probe::axiom).toList());
        int afterFmd = count(cwmRoots);

        List<EObject> all = new ArrayList<>(existing);
        all.addAll(k.roots());
        TransfoContext second = new TransfoContext(f, ns, "schéma CWM (second passage)", timestamp, alignment, all);
        new Md2k(second, config).run(cwmRoots);
        int newSymbols = second.counts().values().stream().mapToInt(c -> c.newSymbols).sum();

        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        KnowledgeToOwl toOwl = new KnowledgeToOwl(m);
        List<OWLAxiom> output = Md2k.list(second.unit(), "content").stream().map(toOwl::toAxiom).toList();
        OWLOntology result = m.createOntology(output.stream());
        OWLReasoner reasoner = new ReasonerFactory().createReasoner(result);
        List<AxiomResult> results = new ArrayList<>();
        List<K2md.Outcome> outcomes = new ArrayList<>(outside.outcomes());
        outcomes.addAll(fmd.outcomes());
        try {
            for (Probe p : probes.probes()) {
                K2md.Outcome o = outcomes.stream().filter(x -> x.axiom() == p.axiom()).findFirst().orElseThrow();
                OWLAxiom alpha = toOwl.toAxiom(p.axiom());
                String preserved;
                if (p.expected().startsWith("hors")) {
                    preserved = "sans objet (reste dans la couche Knowledge)";
                } else if (result.containsAxiom(alpha)) {
                    preserved = "oui (identique)";
                } else {
                    try {
                        preserved = reasoner.isEntailed(alpha) ? "oui (impliqué)" : "non";
                    } catch (UnsupportedEntailmentTypeException e) {
                        preserved = "indécidé par HermiT";
                    }
                }
                results.add(new AxiomResult(p.id(), p.expected(), alpha.toString(),
                        o.rule() == null ? "aucune" : o.rule().name(), o.result(), preserved));
            }
        } finally {
            reasoner.dispose();
        }
        List<String> log = new ArrayList<>(k.log());
        log.addAll(second.log());
        return new Report(results, before, afterOutside, afterFmd, newSymbols,
                Md2k.list(second.unit(), "content").size(), log);
    }

    static int count(List<EObject> roots) {
        int n = 0;
        for (EObject r : roots) {
            n++;
            for (var it = r.eAllContents(); it.hasNext(); it.next()) {
                n++;
            }
        }
        return n;
    }
}
