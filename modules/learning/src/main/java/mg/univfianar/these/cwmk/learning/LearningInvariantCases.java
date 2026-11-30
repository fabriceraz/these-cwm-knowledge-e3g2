package mg.univfianar.these.cwmk.learning;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Outcome;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Cas positifs (P), négatifs (N) et limites (L) des invariants des codes 5.1 à 5.4 (E2.1, comme E1.3).
 * L'attendu est celui du chapitre (texte de la section 5.4 et définitions 5.2 à 5.7), pas celui du code OCL :
 * un écart entre les deux révèle un défaut de l'invariant.
 */
public final class LearningInvariantCases {

    public record Case(String invariant, String id, String description, Outcome expected, String basis,
                       Function<Builder, EObject> build) {
    }

    public record Result(Case c, Outcome adapted, Outcome corrected) {
        public boolean adaptedAsExpected() {
            return c.expected() == adapted;
        }

        public boolean correctedAsExpected() {
            return c.expected() == corrected;
        }
    }

    /** Fabrique d'objets d'un cas, placés à la racine d'une même ressource. */
    public static final class Builder {
        final CwmObjects f;
        private final Resource resource;
        private int counter;

        Builder(CwmObjects f) {
            this.f = f;
            ResourceSetImpl rs = new ResourceSetImpl();
            this.resource = new ResourceImpl(URI.createURI("mem:/case-e2.xmi"));
            rs.getResources().add(resource);
        }

        public EObject root(String metaclass) {
            EObject o = f.create(metaclass, metaclass.substring(metaclass.lastIndexOf(':') + 1).toLowerCase() + (++counter));
            resource.getContents().add(o);
            return o;
        }

        public EObject axiom() {
            EObject a = root("DL::SubClassOf");
            CwmObjects.set(a, "subClass", CwmObjects.set(root("Ontology::AtomicClass"), "uri", "urn:k#A" + counter));
            return CwmObjects.set(a, "superClass", CwmObjects.set(root("Ontology::AtomicClass"), "uri", "urn:k#B" + counter));
        }

        /** Connaissance acquise de statut donné, avec ou sans axiome ; sa provenance est contenue. */
        public EObject acquired(String status, boolean withAxiom) {
            EObject u = root("AcquiredExplicit::AcquiredKnowledge");
            CwmObjects.setEnum(u, "kind", "domain");
            CwmObjects.set(u, "confidence", 0.9f);
            CwmObjects.setEnum(u, "status", status);
            EObject p = f.create("AcquiredExplicit::Provenance", "prov" + (++counter));
            CwmObjects.set(p, "cycle", 1);
            CwmObjects.set(p, "timestamp", "2026-10-27T00:00:00Z");
            CwmObjects.set(u, "provenance", p);
            if (withAxiom) {
                CwmObjects.add(u, "content", axiom());
            }
            return u;
        }

        public EObject provenanceWithStrategy(EObject strategy) {
            EObject p = (EObject) CwmObjects.get(acquired("tentative", true), "provenance");
            return strategy == null ? p : CwmObjects.set(p, "strategy", strategy);
        }

        public EObject semanticDataMining() {
            EObject m = root("Learning::SemanticDataMining");
            CwmObjects.setEnum(m, "reasoningType", "inductive");
            EEnum family = (EEnum) m.eClass().getEStructuralFeature("produces").getEType();
            CwmObjects.add(m, "produces", family.getEEnumLiteral("structural").getInstance());
            CwmObjects.set(m, "qualityMeasure", "1 - g3");
            return CwmObjects.setEnum(m, "dataRepresentation", "raw");
        }

        public EObject descriptor(EObject unit) {
            EObject d = root("Learning::StatisticalDescriptor");
            CwmObjects.setEnum(d, "kind", "distribution");
            CwmObjects.set(d, "estimate", "histogramme");
            CwmObjects.set(d, "sampleSize", 100);
            CwmObjects.add(d, "describes", root("Relational::Column"));
            return CwmObjects.set(d, "unit", unit);
        }

        public EObject decision(EObject knowledge, int cycle, String status, String reason, boolean justified) {
            EObject d = root("Reinjection::ReinjectionDecision");
            CwmObjects.set(d, "cycle", cycle);
            CwmObjects.setEnum(d, "status", status);
            CwmObjects.setEnum(d, "reason", reason);
            CwmObjects.setEnum(d, "entryLevel", "tbox");
            CwmObjects.set(d, "quality", 0.9f);
            CwmObjects.set(d, "stability", 1);
            CwmObjects.set(d, "knowledge", knowledge);
            if (justified) {
                CwmObjects.add(d, "justification", axiom());
            }
            return d;
        }

        public EObject action(String mode, boolean withChangeRequest, EObject... support) {
            EObject a = root("Reinjection::ReinjectionAction");
            CwmObjects.setEnum(a, "kind", mode.equals("applied") ? "statistics" : "structure");
            CwmObjects.setEnum(a, "level", mode.equals("applied") ? "query" : "structure");
            CwmObjects.setEnum(a, "mode", mode);
            CwmObjects.add(a, "target", root("Relational::Table"));
            for (EObject k : support) {
                CwmObjects.add(a, "support", k);
            }
            if (withChangeRequest) {
                CwmObjects.set(a, "changeRequest", root("WarehouseOperation::ChangeRequest"));
            }
            return a;
        }
    }

    private LearningInvariantCases() {
    }

    public static List<Case> all() {
        Outcome a = Outcome.ACCEPT;
        Outcome r = Outcome.REJECT;
        String c51 = "code-5.1/strategieApprentissage";
        String c52 = "code-5.2/uniteStatistique";
        String c53s = "code-5.3/statutCourant";
        String c53j = "code-5.3/rejetJustifie";
        String c54s = "code-5.4/supportConfirme";
        String c54p = "code-5.4/propositionPortee";
        List<Case> cases = new ArrayList<>();

        // ---------------------------------------------------------------- Code 5.1
        cases.add(new Case(c51, "P1", "stratégie vide", a, "code 5.1 (isEmpty)", b -> b.provenanceWithStrategy(null)));
        cases.add(new Case(c51, "P2", "stratégie = SemanticDataMining", a, "section 5.4.2",
                b -> b.provenanceWithStrategy(b.semanticDataMining())));
        cases.add(new Case(c51, "P3", "stratégie = MiningModel du CWM", a, "code 5.1",
                b -> b.provenanceWithStrategy(b.root("MiningCore::MiningModel::MiningModel"))));
        cases.add(new Case(c51, "N1", "stratégie = Relational::Table", r, "code 5.1",
                b -> b.provenanceWithStrategy(b.root("Relational::Table"))));
        cases.add(new Case(c51, "L1", "stratégie = ReinjectionDecision (AnnotatedElement, pas un modèle)", r,
                "code 5.1", b -> b.provenanceWithStrategy(b.decision(b.acquired("tentative", true), 1, "tentative",
                "quarantined", false))));

        // ---------------------------------------------------------------- Code 5.2
        cases.add(new Case(c52, "P1", "unité acquise avec un axiome", a, "section 5.4.4", b -> b.acquired("tentative", true)));
        cases.add(new Case(c52, "P2", "unité sans axiome décrite par un descripteur", a, "code 5.2", b -> {
            EObject u = b.acquired("tentative", false);
            b.descriptor(u);
            return u;
        }));
        cases.add(new Case(c52, "N1", "unité sans axiome ni descripteur", r, "code 5.2", b -> b.acquired("tentative", false)));
        cases.add(new Case(c52, "L2", "correspondance acquise (s5) : ni axiome ni descripteur, proposition étiquetée", a,
                "section 5.1.2 (famille correspondance), D2-16", b -> {
                    EObject u = b.acquired("tentative", false);
                    EObject tv = b.f.create("Core::TaggedValue", null);
                    CwmObjects.set(tv, "tag", "reinjection:correspondence");
                    CwmObjects.set(tv, "value", "Realization Relational::Table -> urn:k#A");
                    CwmObjects.add(u, "taggedValue", tv);
                    return u;
                }));
        cases.add(new Case(c52, "L1", "unité sans axiome ; descripteur d'une autre unité", r, "code 5.2 (d.unit = self)",
                b -> {
                    EObject u = b.acquired("tentative", false);
                    b.descriptor(b.acquired("tentative", false));
                    return u;
                }));

        // ---------------------------------------------------------------- Code 5.3, statutCourant
        cases.add(new Case(c53s, "P1", "dernière décision (cycle 2) = statut courant", a, "code 5.3", b -> {
            EObject k = b.acquired("confirmed", true);
            b.decision(k, 1, "tentative", "quarantined", false);
            return b.decision(k, 2, "confirmed", "accepted", false);
        }));
        cases.add(new Case(c53s, "P2", "décision antérieure (cycle 1) d'un autre statut", a, "code 5.3 (implies)", b -> {
            EObject k = b.acquired("confirmed", true);
            EObject first = b.decision(k, 1, "tentative", "quarantined", false);
            b.decision(k, 2, "confirmed", "accepted", false);
            return first;
        }));
        cases.add(new Case(c53s, "N1", "dernière décision rejected, statut confirmed", r, "code 5.3", b -> {
            EObject k = b.acquired("confirmed", true);
            return b.decision(k, 2, "rejected", "lowQuality", false);
        }));
        cases.add(new Case(c53s, "L1", "deux décisions au même cycle (quarantaine puis promotion)", r,
                "code 5.3 tel qu'écrit ; consigne (4) de la section 5.4 (unicité par cycle)", b -> {
            EObject k = b.acquired("confirmed", true);
            EObject first = b.decision(k, 2, "tentative", "quarantined", false);
            b.decision(k, 2, "confirmed", "accepted", false);
            return first;
        }));

        // ---------------------------------------------------------------- Code 5.3, decisionUnique (D2-11)
        String c53u = "code-5.3/decisionUnique";
        cases.add(new Case(c53u, "P1", "une décision par cycle sur deux cycles", a, "D2-11", b -> {
            EObject k = b.acquired("confirmed", true);
            b.decision(k, 1, "tentative", "quarantined", false);
            return b.decision(k, 2, "confirmed", "accepted", false);
        }));
        cases.add(new Case(c53u, "N1", "deux décisions sur le même objet au même cycle", r, "D2-11", b -> {
            EObject k = b.acquired("confirmed", true);
            b.decision(k, 2, "tentative", "quarantined", false);
            return b.decision(k, 2, "confirmed", "accepted", false);
        }));
        cases.add(new Case(c53u, "L1", "même cycle, objets différents", a, "D2-11", b -> {
            b.decision(b.acquired("tentative", true), 2, "tentative", "quarantined", false);
            return b.decision(b.acquired("confirmed", true), 2, "confirmed", "accepted", false);
        }));

        // ---------------------------------------------------------------- Code 5.3, rejetJustifie
        cases.add(new Case(c53j, "P1", "conflit avec le domaine, justifié", a, "définition 5.4",
                b -> b.decision(b.acquired("rejected", true), 1, "rejected", "domainConflict", true)));
        cases.add(new Case(c53j, "N1", "conflit avec le domaine, sans justification", r, "définition 5.4",
                b -> b.decision(b.acquired("rejected", true), 1, "rejected", "domainConflict", false)));
        cases.add(new Case(c53j, "N2", "conflit avec les données, sans justification", r, "définition 5.4",
                b -> b.decision(b.acquired("rejected", true), 1, "rejected", "dataConflict", false)));
        cases.add(new Case(c53j, "L1", "conflit avec une connaissance acquise ((V1) faux), sans justification", r,
                "définition 5.4 : justification pour tout échec de (V1e), (V1) ou (V2)",
                b -> b.decision(b.acquired("tentative", true), 1, "tentative", "acquiredConflict", false)));
        cases.add(new Case(c53j, "L2", "acceptation sans justification", a, "définition 5.4",
                b -> b.decision(b.acquired("confirmed", true), 1, "confirmed", "accepted", false)));

        // ---------------------------------------------------------------- Code 5.4
        cases.add(new Case(c54s, "P1", "action appliquée, support confirmé", a, "définition 5.7",
                b -> b.action("applied", false, b.acquired("confirmed", false))));
        cases.add(new Case(c54s, "N1", "action appliquée, support en quarantaine", r, "définition 5.7",
                b -> b.action("applied", false, b.acquired("tentative", false))));
        cases.add(new Case(c54s, "L1", "action appliquée, support {confirmé, rejeté}", r, "code 5.4 (forAll)",
                b -> b.action("applied", false, b.acquired("confirmed", false), b.acquired("rejected", false))));
        cases.add(new Case(c54s, "L2", "action proposée, support rejeté (section 5.6)", a, "consigne (5) de la section 5.6",
                b -> b.action("proposed", true, b.acquired("rejected", true))));
        cases.add(new Case(c54p, "P1", "action proposée avec demande de changement", a, "section 5.3.6",
                b -> b.action("proposed", true, b.acquired("rejected", true))));
        cases.add(new Case(c54p, "N1", "action proposée sans demande de changement", r, "section 5.3.6",
                b -> b.action("proposed", false, b.acquired("rejected", true))));
        cases.add(new Case(c54p, "L1", "action appliquée avec demande de changement", a, "code 5.4 (implies)",
                b -> b.action("applied", true, b.acquired("confirmed", false))));
        return cases;
    }

    /** Exécute tous les cas sur les versions adaptée et corrigée ; chaque cas a son propre ResourceSet. */
    public static List<Result> run(LearningInvariants invariants, CwmObjects objects) {
        List<Result> results = new ArrayList<>();
        for (Case c : all()) {
            EObject target = c.build().apply(new Builder(objects));
            LearningInvariants.Invariant inv = invariants.byId(c.invariant());
            Outcome adapted = LearningInvariants.usable(inv, Variant.ADAPTED)
                    ? invariants.evaluate(inv, Variant.ADAPTED, target) : Outcome.INVALID;
            results.add(new Result(c, adapted,
                    invariants.evaluate(inv, Variant.CORRECTED, target)));
        }
        return results;
    }
}
