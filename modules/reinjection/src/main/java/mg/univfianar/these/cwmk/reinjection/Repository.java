package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.owlio.OwlToKnowledge;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.semanticweb.owlapi.manchestersyntax.renderer.ManchesterOWLSyntaxObjectRenderer;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Référentiel étendu R = (MD, O, μ, τ) (section 5.2) dans une ressource EMF unique, conforme au CWM 1.1 étendu par
 * la couche Knowledge et les paquetages Learning et Reinjection : modèle CWM (MD), ontologie de l'expert O^e et son
 * unité explicite, ontologie des connaissances acquises, correspondances μ, traces τ, décisions et actions.
 *
 * <p>Seul {@link ReinjectionService} écrit dans le référentiel par les méthodes de cette classe, qui ne sont pas
 * publiques en écriture (porte unique, section 5.4.7) ; les stratégies le lisent par {@link #resource()}.
 */
public final class Repository {

    public static final String TAG_PREFIX = "reinjection:";
    public static final String PREVIOUS = TAG_PREFIX + "previous:";

    private final CwmObjects f;
    private final Resource resource;
    private final OwlToKnowledge toKnowledge;
    private Set<OWLAxiom> expert;
    /**
     * E3 (section 6.3.3) : politique sous laquelle chaque décision est prise (ReinjectionDecision.policy), selon l'objet ;
     * null en E2 (métamodèle du chapitre 5, sans la propriété).
     */
    private java.util.function.Function<KnowledgeObject, EObject> decisionPolicy;
    private final EObject expertOntology;
    private final EObject expertUnit;
    private final EObject acquiredOntology;
    private final String timestamp;
    private final Map<OWLAxiom, EObject> axiomObjects = new HashMap<>();
    /**
     * D5-35 : objets DL des axiomes de justification qui n'en ont pas (assertions de l'ABox induite), traduits une fois par
     * référentiel ; distincts d'axiomObjects, pour que {@link #axiomObject} ne change pas.
     */
    private final Map<OWLAxiom, List<EObject>> justificationObjects = new HashMap<>();
    private final Map<String, EObject> models = new LinkedHashMap<>();
    private final Map<String, EObject> decisions = new HashMap<>();
    private int counter;

    /**
     * @param roots  racines déjà construites : modèle CWM, ontologie et unité issues de T_MD→K, correspondances et
     *               traces ; leurs entités nommées sont réutilisées par l'ontologie de l'expert et les candidats
     * @param expert axiomes de l'ontologie de l'expert O^e (OWL), traduits dans la couche Knowledge
     */
    public Repository(LearningMetamodel.Extended mm, List<EObject> roots, Set<OWLAxiom> expert, String ontologyIri,
                      String timestamp) {
        this.f = new CwmObjects(mm.cwm(), mm.addedPackages());
        ResourceSetImpl rs = new ResourceSetImpl();
        this.resource = new XMIResourceImpl(URI.createURI("mem:/repository.xmi"));
        rs.getResources().add(resource);
        resource.getContents().addAll(roots);
        this.timestamp = timestamp;
        this.toKnowledge = new OwlToKnowledge(f);
        resource.getAllContents().forEachRemaining(o -> {
            if (o.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("OntologyElement"))) {
                toKnowledge.reuse(o);
            }
        });
        this.expert = Set.copyOf(expert);
        this.expertOntology = f.create("Ontology::Ontology", "expert");
        CwmObjects.set(expertOntology, "uri", ontologyIri);
        this.expertUnit = f.create("AcquiredExplicit::ExplicitKnowledge", "Oe");
        CwmObjects.setEnum(expertUnit, "kind", "domain");
        CwmObjects.set(expertUnit, "source", "expert");
        this.acquiredOntology = f.create("Ontology::Ontology", "acquis");
        CwmObjects.set(acquiredOntology, "uri", ontologyIri + "/acquis");
        resource.getContents().addAll(List.of(expertOntology, expertUnit, acquiredOntology));
        for (OWLAxiom ax : new TreeSet<>(expert)) {
            for (EObject a : translate(ax, expertOntology)) {
                CwmObjects.add(expertUnit, "content", a);
                axiomObjects.putIfAbsent(ax, a);
            }
        }
    }

    public Resource resource() {
        return resource;
    }

    public CwmObjects objects() {
        return f;
    }

    public Set<OWLAxiom> expert() {
        return expert;
    }

    /** E3 : désigne, pour chaque décision, la politique de la configuration du cycle (connexionCausale, code 6.1). */
    public void useDecisionPolicy(java.util.function.Function<KnowledgeObject, EObject> policy) {
        this.decisionPolicy = policy;
    }

    /**
     * Révision de O^e par l'expert (scénario S4 : ChangeRequest acceptée, section 6.3.6) : les axiomes retirés quittent
     * le contenu de l'unité de l'expert, les axiomes ajoutés y sont traduits. Seul l'expert révise O^e ; le contrôleur
     * n'y a pas accès (proposition 6.1).
     */
    public void reviseExpert(Set<OWLAxiom> removed, Set<OWLAxiom> added) {
        Set<OWLAxiom> next = new java.util.HashSet<>(expert);
        next.removeAll(removed);
        next.addAll(added);
        for (OWLAxiom ax : removed) {
            EObject a = axiomObjects.remove(ax);
            if (a != null) {
                ((List<?>) CwmObjects.get(expertUnit, "content")).remove(a);
            }
        }
        for (OWLAxiom ax : new TreeSet<>(added)) {
            for (EObject a : translate(ax, expertOntology)) {
                CwmObjects.add(expertUnit, "content", a);
                axiomObjects.putIfAbsent(ax, a);
            }
        }
        this.expert = Set.copyOf(next);
    }

    public EObject expertUnit() {
        return expertUnit;
    }

    public EObject expertOntology() {
        return expertOntology;
    }

    public String timestamp() {
        return timestamp;
    }

    /** Objet du paquetage DL qui représente l'axiome OWL (celui de O^e d'abord), ou null. */
    public EObject axiomObject(OWLAxiom ax) {
        return axiomObjects.get(ax);
    }

    /** Objets racines d'une métaclasse (nom simple). */
    public List<EObject> roots(String metaclass) {
        return resource.getContents().stream().filter(o -> o.eClass().getName().equals(metaclass)).toList();
    }

    /** Description d'un modèle d'apprentissage (Learning) pour une stratégie, valeur de Provenance.strategy (code 5.1). */
    void registerModel(String strategy, EObject model) {
        models.put(strategy, model);
        resource.getContents().add(model);
    }

    EObject model(String strategy) {
        return models.computeIfAbsent(strategy, s -> {
            EObject m = f.create("Learning::SemanticDataMining", s);
            CwmObjects.setEnum(m, "reasoningType", "inductive");
            CwmObjects.add(m, "produces", literal(m, "produces", "logical"));
            CwmObjects.set(m, "qualityMeasure", "q");
            CwmObjects.setEnum(m, "dataRepresentation", "raw");
            resource.getContents().add(m);
            return m;
        });
    }

    // ------------------------------------------------------------------ écriture (service de réinjection seulement)

    /** Enregistre un candidat non redondant comme objet de connaissance acquise, au statut tentative. */
    KnowledgeObject register(Candidate c, int cycle) {
        EObject unit = f.create("AcquiredExplicit::AcquiredKnowledge", c.id());
        CwmObjects.setEnum(unit, "kind", c.isStatistical() ? "technical" : "domain");
        CwmObjects.set(unit, "confidence", (float) c.quality());
        CwmObjects.setEnum(unit, "status", Status.TENTATIVE.literal());
        EObject provenance = f.create("AcquiredExplicit::Provenance", "prov-" + c.id());
        CwmObjects.set(provenance, "cycle", cycle);
        CwmObjects.set(provenance, "timestamp", timestamp);
        CwmObjects.set(provenance, "strategy", model(c.strategy()));
        // Connaissance de fond et contraintes de chargement de l'exécution (section 5.5.3, consigne (4)) : Provenance
        // n'a pas de propriété pour elles ; valeurs étiquetées, comme pour la justification en E1.7 (D2-13).
        tag(provenance, TAG_PREFIX + "background", String.join(" ", new TreeSet<>(c.background())));
        tag(provenance, TAG_PREFIX + "loadConstraints", render(c.loadConstraints()));
        CwmObjects.set(unit, "provenance", provenance);
        List<EObject> axioms = new ArrayList<>();
        for (OWLAxiom ax : new TreeSet<>(c.content())) {
            for (EObject a : translate(ax, acquiredOntology)) {
                CwmObjects.add(unit, "content", a);
                axioms.add(a);
                axiomObjects.putIfAbsent(ax, a);
            }
        }
        resource.getContents().add(unit);
        if (c.proposal() != null) {
            // Contenu d'une correspondance candidate : sans axiome ni descripteur (code 5.2 corrigé, D2-16).
            Proposal p = c.proposal();
            tag(unit, TAG_PREFIX + "correspondence", p.kind() + " " + Canonical.path(p.source()) + " -> " + p.targetIri());
        }
        EObject descriptor = c.isStatistical() ? descriptor(c, unit) : null;
        return new KnowledgeObject(c, cycle, unit, axioms, descriptor);
    }

    private EObject descriptor(Candidate c, EObject unit) {
        Statistic s = c.statistic();
        EObject descriptor = f.create("Learning::StatisticalDescriptor", "stat-" + c.id());
        CwmObjects.setEnum(descriptor, "kind", s.kind());
        CwmObjects.set(descriptor, "estimate", s.quantity() + " = " + s.estimate());
        CwmObjects.set(descriptor, "sampleSize", s.sampleSize());
        s.describes().forEach(d -> CwmObjects.add(descriptor, "describes", d));
        CwmObjects.set(descriptor, "unit", unit);
        resource.getContents().add(descriptor);
        return descriptor;
    }

    void status(KnowledgeObject k, Status s) {
        k.status(s);
        CwmObjects.setEnum(k.unit(), "status", s.literal());
        CwmObjects.set(k.unit(), "confidence", (float) k.quality());
    }

    /**
     * Décision de réinjection de l'objet au cycle : au plus une par objet et par cycle, la dernière (D2-11) — une
     * décision antérieure du même cycle est mise à jour.
     */
    EObject decision(KnowledgeObject k, int cycle, Status status, Reason reason, int stability, List<OWLAxiom> justification) {
        String key = k.id() + "@" + cycle;
        EObject d = decisions.get(key);
        if (d == null) {
            d = f.create("Reinjection::ReinjectionDecision", "dec-" + key);
            CwmObjects.set(d, "knowledge", k.unit());
            CwmObjects.set(d, "cycle", cycle);
            resource.getContents().add(d);
            decisions.put(key, d);
        }
        if (decisionPolicy != null) {
            CwmObjects.set(d, "policy", decisionPolicy.apply(k));
        }
        CwmObjects.setEnum(d, "status", status.literal());
        CwmObjects.setEnum(d, "reason", reason.literal());
        CwmObjects.setEnum(d, "entryLevel", k.level().literal());
        CwmObjects.set(d, "quality", (float) k.quality());
        CwmObjects.set(d, "stability", stability);
        @SuppressWarnings("unchecked")
        List<EObject> refs = (List<EObject>) CwmObjects.get(d, "justification");
        refs.clear();
        new ArrayList<>((List<EObject>) CwmObjects.get(d, "taggedValue")).forEach(org.eclipse.emf.ecore.util.EcoreUtil::delete);
        boolean g2 = !justification.isEmpty() && g2Traces();
        for (OWLAxiom ax : justification) {
            EObject a = axiomObjects.get(ax);
            if (a != null && !refs.contains(a)) {
                refs.add(a);
            } else if (a == null && g2) {
                // D5-35 : une assertion de l'ABox induite est référencée par un objet DL (C6-6 : pas de lecture du texte).
                for (EObject o : justificationObjects.computeIfAbsent(ax, this::justificationTranslation)) {
                    if (!refs.contains(o)) {
                        refs.add(o);
                    }
                }
            }
        }
        if (!justification.isEmpty()) {
            // Justification complète, assertions de l'ABox induite comprises (qui n'ont pas d'objet DL).
            tag(d, TAG_PREFIX + "justification", render(justification));
        }
        return d;
    }

    /** B7 de l'option d'E4 : verdicts des tests de l'objet à ce cycle ; sans effet sous les métamodèles d'E2 et d'E3. */
    void verdicts(EObject d, TestResults tests, int candidates) {
        if (d.eClass().getEStructuralFeature("candidateCount") != null) {
            CwmObjects.set(d, "candidateCount", candidates);
        }
        if (tests == null || d.eClass().getEStructuralFeature("testV1e") == null) {
            return;
        }
        CwmObjects.set(d, "testV1e", tests.v1e());
        CwmObjects.set(d, "testV1", tests.v1());
        CwmObjects.set(d, "testV2", tests.v2());
        CwmObjects.set(d, "testV3", tests.v3());
        if (d.eClass().getEStructuralFeature("testV2e") != null) {
            CwmObjects.set(d, "testV2e", tests.v2e());
        }
    }

    /** D5-35 : nombre d'axiomes de justification traduits en objets DL faute d'en avoir un (rapporté par la non-régression). */
    int justificationAxiomsTranslated() {
        return justificationObjects.size();
    }

    /** Traduction d'un axiome de justification dans l'ontologie des acquis, comme {@link #repair} ; vide s'il sort de la couche Knowledge. */
    private List<EObject> justificationTranslation(OWLAxiom ax) {
        try {
            return translate(ax, acquiredOntology);
        } catch (IllegalArgumentException e) {
            return List.of(); // reste dans la seule copie textuelle ; aucun cas attendu (assertions de classe et de propriété)
        }
    }

    /** Vrai sous le métamodèle de la génération 2 (models/g2), le seul à porter les traces de D5-22 et de D5-32. */
    boolean g2Traces() {
        return f.eClass("Reinjection::ReinjectionDecision").getEStructuralFeature("supersededBy") != null;
    }

    /**
     * D5-32 (L14 d'E4G2) : verdicts (V1e) et (V2e) de l'étape 1, seuls, quand l'objet n'a pas d'autre test au cycle ; (V1), (V2) et
     * (V3) restent non affectés, ces tests n'ayant pas eu lieu (MM-2 : présents si le test a eu lieu). Sans effet hors de models/g2.
     */
    void normVerdicts(EObject d, boolean v1e, boolean v2e) {
        if (d.eClass().getEStructuralFeature("testV2e") == null) {
            return;
        }
        CwmObjects.set(d, "testV1e", v1e);
        CwmObjects.set(d, "testV2e", v2e);
    }

    /**
     * D5-32 (promotion testée sans changement) : la décision k@t porte les verdicts du test de promotion. Si elle existe déjà au cycle
     * (réobservation écrite plus tôt), seuls ses verdicts sont mis à jour, statut, motif, stabilité et justification restant ceux
     * qu'elle porte ; sinon elle est écrite avec le statut et le motif courants (au plus une décision par objet et par cycle, D2-11).
     *
     * @return vrai si la décision a été ajoutée
     */
    boolean testedWithoutChange(KnowledgeObject k, int cycle, Reason reason, int stability, List<OWLAxiom> justification,
                                TestResults tests, int candidates) {
        EObject d = decisions.get(k.id() + "@" + cycle);
        boolean added = d == null;
        if (added) {
            d = decision(k, cycle, k.status(), reason, stability, justification);
        }
        verdicts(d, tests, candidates);
        return added;
    }

    /**
     * D5-32 (MM-12, L13 d'E4G2) : exécution d'une stratégie au cycle, avec son modèle et son fond (C5-7), sous toutes les méthodes.
     * Le fond est écrit trié par nom (comme D5-30). Sans effet hors de models/g2.
     */
    void execution(int cycle, String strategy, Collection<KnowledgeObject> background) {
        if (!g2Traces()) {
            return;
        }
        EObject e = f.create("Reinjection::StrategyExecution", "execution-" + strategy + "-" + cycle);
        CwmObjects.set(e, "cycle", cycle);
        CwmObjects.set(e, "model", model(strategy));
        // L'objet porte le nom de sa connaissance (c.id()) : trier par identifiant, c'est trier par nom.
        background.stream().sorted(Comparator.comparing(KnowledgeObject::id)).map(KnowledgeObject::unit)
                .forEach(u -> CwmObjects.add(e, "background", u));
        resource.getContents().add(e);
    }

    /** D5-22 (lot A) : vainqueur de l'arbitrage sur la décision `superseded`, effacé sur toute autre décision ; sans effet hors de models/g2. */
    void supersededBy(EObject d, EObject winner) {
        if (d.eClass().getEStructuralFeature("supersededBy") != null) {
            CwmObjects.set(d, "supersededBy", winner);
        }
    }

    /**
     * D5-22 (lot M) : assertions retirées par une réparation adoptée, comme objets du paquetage DL (elles ne sont pas dans le
     * contenu enregistré), et nombre d'itérations ; sans effet hors de models/g2.
     */
    void repair(EObject d, List<OWLAxiom> removed, int steps) {
        if (d.eClass().getEStructuralFeature("repairCount") == null) {
            return;
        }
        CwmObjects.set(d, "repairCount", steps);
        @SuppressWarnings("unchecked")
        List<EObject> refs = (List<EObject>) CwmObjects.get(d, "repairedAssertions");
        if (!refs.isEmpty()) {
            return; // décision du même cycle réenregistrée (D2-11) : les assertions sont déjà traduites
        }
        for (OWLAxiom ax : new TreeSet<>(removed)) {
            for (EObject a : translate(ax, acquiredOntology)) {
                if (!refs.contains(a)) {
                    refs.add(a);
                }
            }
        }
    }

    /** B8 de l'option d'E4 : ModelExplanation et FeatureAttribution d'une connaissance (Learning, figure étendue). */
    void explanation(KnowledgeObject k, Explanation x) {
        EObject e = f.create("Learning::ModelExplanation", "explication-" + k.id());
        CwmObjects.set(e, "model", model(k.strategy()));
        CwmObjects.set(e, "knowledge", k.unit());
        CwmObjects.set(e, "cycle", x.cycle());
        x.features().forEach(n -> CwmObjects.add(e, "features", n));
        for (double v : x.importance()) {
            CwmObjects.add(e, "importance", (float) v);
        }
        CwmObjects.set(e, "baseValue", (float) x.baseValue());
        for (Explanation.Attribution a : x.attributions()) {
            EObject o = f.create("Learning::FeatureAttribution", null);
            CwmObjects.set(o, "individual", a.individual());
            CwmObjects.set(o, "score", (float) a.score());
            for (int i = 0; i < a.topFeatures().length; i++) {
                CwmObjects.add(o, "topFeatures", a.topFeatures()[i]);
                CwmObjects.add(o, "topValues", (float) a.topValues()[i]);
                CwmObjects.add(o, "topContributions", (float) a.topContributions()[i]);
            }
            CwmObjects.set(o, "otherContribution", (float) a.otherContribution());
            CwmObjects.add(e, "attributions", o);
        }
        resource.getContents().add(e);
    }

    /** Correspondance μ confirmée (source → symbole existant d'IRI donné). */
    EObject correspondence(Proposal p) {
        EObject target = null;
        for (java.util.Iterator<EObject> it = resource.getAllContents(); it.hasNext(); ) {
            EObject o = it.next();
            if (o.eClass().getEStructuralFeature("uri") != null && p.targetIri().equals(CwmObjects.get(o, "uri"))
                    && o.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("OntologyElement"))) {
                target = o;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("symbole introuvable : " + p.targetIri());
        }
        EObject c = f.create("Mapping::" + p.kind() + "Correspondence", "mu-r" + (++counter));
        CwmObjects.set(c, "source", p.source());
        CwmObjects.set(c, "target", target);
        if (p.kind().equals("Description")) {
            CwmObjects.setEnum(c, "alignment", "unchecked");
        }
        resource.getContents().add(c);
        return c;
    }

    EObject trace(String operation, Collection<EObject> inputs, Collection<EObject> outputs, Collection<EObject> produced) {
        EObject t = f.create("Mapping::TransformationTrace", "trace-r" + (++counter));
        CwmObjects.set(t, "timestamp", timestamp);
        CwmObjects.setEnum(t, "operation", operation);
        inputs.forEach(i -> CwmObjects.add(t, "inputs", i));
        outputs.forEach(o -> CwmObjects.add(t, "outputs", o));
        produced.forEach(p -> CwmObjects.add(t, "produced", p));
        resource.getContents().add(t);
        return t;
    }

    EObject action(String kind, Level level, String mode, List<EObject> targets, List<EObject> support, EObject changeRequest) {
        EObject a = f.create("Reinjection::ReinjectionAction", "act" + (++counter) + "-" + kind);
        CwmObjects.setEnum(a, "kind", kind);
        CwmObjects.setEnum(a, "level", level.literal());
        CwmObjects.setEnum(a, "mode", mode);
        targets.forEach(t -> CwmObjects.add(a, "target", t));
        support.forEach(s -> CwmObjects.add(a, "support", s));
        if (changeRequest != null) {
            CwmObjects.set(a, "changeRequest", changeRequest);
        }
        resource.getContents().add(a);
        return a;
    }

    EObject changeRequest(String description, String reason, List<EObject> elements) {
        EObject cr = f.create("WarehouseOperation::ChangeRequest", "cr" + (++counter));
        CwmObjects.set(cr, "changeDescription", description);
        CwmObjects.set(cr, "changeReason", reason);
        CwmObjects.set(cr, "status", "proposed");
        CwmObjects.set(cr, "requestDate", timestamp);
        elements.forEach(e -> CwmObjects.add(cr, "modelElement", e));
        resource.getContents().add(cr);
        return cr;
    }

    /** Valeur étiquetée sur un objet du référentiel ; publique depuis D5-63, pour l'option de B3 enregistrée par le lanceur. */
    public EObject tag(EObject owner, String tag, String value) {
        EObject t = f.create("Core::TaggedValue", null);
        CwmObjects.set(t, "tag", tag);
        CwmObjects.set(t, "value", value);
        CwmObjects.add(owner, "taggedValue", t);
        return t;
    }

    // ------------------------------------------------------------------ aides

    private List<EObject> translate(OWLAxiom ax, EObject ontology) {
        OwlToKnowledge.Mapping m = toKnowledge.translate(ax, ontology);
        if (m.status() == OwlToKnowledge.Status.UNSUPPORTED) {
            throw new IllegalArgumentException("axiome hors de la couche Knowledge : " + ax + " (" + m.reason() + ")");
        }
        return m.elements().stream()
                .filter(o -> o.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("Axiom")))
                .toList();
    }

    private static Object literal(EObject o, String feature, String literal) {
        return ((org.eclipse.emf.ecore.EEnum) o.eClass().getEStructuralFeature(feature).getEType())
                .getEEnumLiteral(literal).getInstance();
    }

    /** Rendu stable (syntaxe de Manchester, triée) d'un ensemble d'axiomes. */
    public static String render(Collection<OWLAxiom> axioms) {
        return axioms.stream().map(Repository::render).sorted().collect(Collectors.joining(" ; "));
    }

    public static String render(OWLAxiom ax) {
        StringWriter w = new StringWriter();
        ax.accept(new ManchesterOWLSyntaxObjectRenderer(w, new org.semanticweb.owlapi.util.SimpleShortFormProvider()));
        return w.toString().replaceAll("\\s+", " ").strip();
    }

    @Override
    public String toString() {
        return "Repository[" + resource.getContents().size() + " racines]";
    }

    static <T> T require(T o, String what) {
        return Objects.requireNonNull(o, what);
    }
}
