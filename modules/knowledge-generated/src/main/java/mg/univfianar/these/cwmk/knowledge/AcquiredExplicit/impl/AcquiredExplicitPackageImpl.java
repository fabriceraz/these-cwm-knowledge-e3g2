/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl;

import CWM.CWMPackage;

import CWM.Core.CorePackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitFactory;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.CoreExtensionPackageImpl;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;

import mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl;

import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;

import mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl;

import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;

import org.eclipse.emf.ecore.impl.EPackageImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model <b>Package</b>.
 * <!-- end-user-doc -->
 * @generated
 */
public class AcquiredExplicitPackageImpl extends EPackageImpl implements AcquiredExplicitPackage {
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass knowledgeUnitEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass explicitKnowledgeEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass acquiredKnowledgeEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass provenanceEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EEnum knowledgeKindEEnum = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EEnum knowledgeStatusEEnum = null;

	/**
	 * Creates an instance of the model <b>Package</b>, registered with
	 * {@link org.eclipse.emf.ecore.EPackage.Registry EPackage.Registry} by the package
	 * package URI value.
	 * <p>Note: the correct way to create the package is via the static
	 * factory method {@link #init init()}, which also performs
	 * initialization of the package, or returns the registered package,
	 * if one already exists.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.emf.ecore.EPackage.Registry
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#eNS_URI
	 * @see #init()
	 * @generated
	 */
	private AcquiredExplicitPackageImpl() {
		super(eNS_URI, AcquiredExplicitFactory.eINSTANCE);
	}
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private static boolean isInited = false;

	/**
	 * Creates, registers, and initializes the <b>Package</b> for this model, and for any others upon which it depends.
	 *
	 * <p>This method is used to initialize {@link AcquiredExplicitPackage#eINSTANCE} when that field is accessed.
	 * Clients should not invoke it directly. Instead, they should simply access that field to obtain the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #eNS_URI
	 * @see #createPackageContents()
	 * @see #initializePackageContents()
	 * @generated
	 */
	public static AcquiredExplicitPackage init() {
		if (isInited) return (AcquiredExplicitPackage)EPackage.Registry.INSTANCE.getEPackage(AcquiredExplicitPackage.eNS_URI);

		// Obtain or create and register package
		Object registeredAcquiredExplicitPackage = EPackage.Registry.INSTANCE.get(eNS_URI);
		AcquiredExplicitPackageImpl theAcquiredExplicitPackage = registeredAcquiredExplicitPackage instanceof AcquiredExplicitPackageImpl ? (AcquiredExplicitPackageImpl)registeredAcquiredExplicitPackage : new AcquiredExplicitPackageImpl();

		isInited = true;

		// Initialize simple dependencies
		CWMPackage.eINSTANCE.eClass();

		// Obtain or create and register interdependencies
		Object registeredPackage = EPackage.Registry.INSTANCE.getEPackage(CoreExtensionPackage.eNS_URI);
		CoreExtensionPackageImpl theCoreExtensionPackage = (CoreExtensionPackageImpl)(registeredPackage instanceof CoreExtensionPackageImpl ? registeredPackage : CoreExtensionPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(OntologyPackage.eNS_URI);
		OntologyPackageImpl theOntologyPackage = (OntologyPackageImpl)(registeredPackage instanceof OntologyPackageImpl ? registeredPackage : OntologyPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(DLPackage.eNS_URI);
		DLPackageImpl theDLPackage = (DLPackageImpl)(registeredPackage instanceof DLPackageImpl ? registeredPackage : DLPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(MappingPackage.eNS_URI);
		MappingPackageImpl theMappingPackage = (MappingPackageImpl)(registeredPackage instanceof MappingPackageImpl ? registeredPackage : MappingPackage.eINSTANCE);

		// Create package meta-data objects
		theAcquiredExplicitPackage.createPackageContents();
		theCoreExtensionPackage.createPackageContents();
		theOntologyPackage.createPackageContents();
		theDLPackage.createPackageContents();
		theMappingPackage.createPackageContents();

		// Initialize created meta-data
		theAcquiredExplicitPackage.initializePackageContents();
		theCoreExtensionPackage.initializePackageContents();
		theOntologyPackage.initializePackageContents();
		theDLPackage.initializePackageContents();
		theMappingPackage.initializePackageContents();

		// Mark meta-data to indicate it can't be changed
		theAcquiredExplicitPackage.freeze();

		// Update the registry and return the package
		EPackage.Registry.INSTANCE.put(AcquiredExplicitPackage.eNS_URI, theAcquiredExplicitPackage);
		return theAcquiredExplicitPackage;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getKnowledgeUnit() {
		return knowledgeUnitEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getKnowledgeUnit_Kind() {
		return (EAttribute)knowledgeUnitEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getKnowledgeUnit_Content() {
		return (EReference)knowledgeUnitEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getExplicitKnowledge() {
		return explicitKnowledgeEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getExplicitKnowledge_Author() {
		return (EAttribute)explicitKnowledgeEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getExplicitKnowledge_Source() {
		return (EAttribute)explicitKnowledgeEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getAcquiredKnowledge() {
		return acquiredKnowledgeEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getAcquiredKnowledge_Confidence() {
		return (EAttribute)acquiredKnowledgeEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getAcquiredKnowledge_Support() {
		return (EAttribute)acquiredKnowledgeEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getAcquiredKnowledge_Status() {
		return (EAttribute)acquiredKnowledgeEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getAcquiredKnowledge_Provenance() {
		return (EReference)acquiredKnowledgeEClass.getEStructuralFeatures().get(3);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getProvenance() {
		return provenanceEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getProvenance_Cycle() {
		return (EAttribute)provenanceEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getProvenance_Timestamp() {
		return (EAttribute)provenanceEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getProvenance_Strategy() {
		return (EReference)provenanceEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getProvenance_Data() {
		return (EReference)provenanceEClass.getEStructuralFeatures().get(3);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EEnum getKnowledgeKind() {
		return knowledgeKindEEnum;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EEnum getKnowledgeStatus() {
		return knowledgeStatusEEnum;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public AcquiredExplicitFactory getAcquiredExplicitFactory() {
		return (AcquiredExplicitFactory)getEFactoryInstance();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private boolean isCreated = false;

	/**
	 * Creates the meta-model objects for the package.  This method is
	 * guarded to have no affect on any invocation but its first.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public void createPackageContents() {
		if (isCreated) return;
		isCreated = true;

		// Create classes and their features
		knowledgeUnitEClass = createEClass(KNOWLEDGE_UNIT);
		createEAttribute(knowledgeUnitEClass, KNOWLEDGE_UNIT__KIND);
		createEReference(knowledgeUnitEClass, KNOWLEDGE_UNIT__CONTENT);

		explicitKnowledgeEClass = createEClass(EXPLICIT_KNOWLEDGE);
		createEAttribute(explicitKnowledgeEClass, EXPLICIT_KNOWLEDGE__AUTHOR);
		createEAttribute(explicitKnowledgeEClass, EXPLICIT_KNOWLEDGE__SOURCE);

		acquiredKnowledgeEClass = createEClass(ACQUIRED_KNOWLEDGE);
		createEAttribute(acquiredKnowledgeEClass, ACQUIRED_KNOWLEDGE__CONFIDENCE);
		createEAttribute(acquiredKnowledgeEClass, ACQUIRED_KNOWLEDGE__SUPPORT);
		createEAttribute(acquiredKnowledgeEClass, ACQUIRED_KNOWLEDGE__STATUS);
		createEReference(acquiredKnowledgeEClass, ACQUIRED_KNOWLEDGE__PROVENANCE);

		provenanceEClass = createEClass(PROVENANCE);
		createEAttribute(provenanceEClass, PROVENANCE__CYCLE);
		createEAttribute(provenanceEClass, PROVENANCE__TIMESTAMP);
		createEReference(provenanceEClass, PROVENANCE__STRATEGY);
		createEReference(provenanceEClass, PROVENANCE__DATA);

		// Create enums
		knowledgeKindEEnum = createEEnum(KNOWLEDGE_KIND);
		knowledgeStatusEEnum = createEEnum(KNOWLEDGE_STATUS);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private boolean isInitialized = false;

	/**
	 * Complete the initialization of the package and its meta-model.  This
	 * method is guarded to have no affect on any invocation but its first.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public void initializePackageContents() {
		if (isInitialized) return;
		isInitialized = true;

		// Initialize package
		setName(eNAME);
		setNsPrefix(eNS_PREFIX);
		setNsURI(eNS_URI);

		// Obtain other dependent packages
		CoreExtensionPackage theCoreExtensionPackage = (CoreExtensionPackage)EPackage.Registry.INSTANCE.getEPackage(CoreExtensionPackage.eNS_URI);
		DLPackage theDLPackage = (DLPackage)EPackage.Registry.INSTANCE.getEPackage(DLPackage.eNS_URI);
		CorePackage theCorePackage = (CorePackage)EPackage.Registry.INSTANCE.getEPackage(CorePackage.eNS_URI);

		// Create type parameters

		// Set bounds for type parameters

		// Add supertypes to classes
		knowledgeUnitEClass.getESuperTypes().add(theCoreExtensionPackage.getAnnotatedElement());
		explicitKnowledgeEClass.getESuperTypes().add(this.getKnowledgeUnit());
		acquiredKnowledgeEClass.getESuperTypes().add(this.getKnowledgeUnit());
		provenanceEClass.getESuperTypes().add(theCoreExtensionPackage.getAnnotatedElement());

		// Initialize classes and features; add operations and parameters
		initEClass(knowledgeUnitEClass, KnowledgeUnit.class, "KnowledgeUnit", IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getKnowledgeUnit_Kind(), this.getKnowledgeKind(), "kind", null, 1, 1, KnowledgeUnit.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEReference(getKnowledgeUnit_Content(), theDLPackage.getAxiom(), null, "content", null, 0, -1, KnowledgeUnit.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(explicitKnowledgeEClass, ExplicitKnowledge.class, "ExplicitKnowledge", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getExplicitKnowledge_Author(), theCorePackage.getString(), "author", null, 0, 1, ExplicitKnowledge.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getExplicitKnowledge_Source(), theCorePackage.getString(), "source", null, 0, 1, ExplicitKnowledge.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);

		initEClass(acquiredKnowledgeEClass, AcquiredKnowledge.class, "AcquiredKnowledge", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getAcquiredKnowledge_Confidence(), theCorePackage.getFloat(), "confidence", null, 1, 1, AcquiredKnowledge.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getAcquiredKnowledge_Support(), theCorePackage.getFloat(), "support", null, 0, 1, AcquiredKnowledge.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getAcquiredKnowledge_Status(), this.getKnowledgeStatus(), "status", null, 1, 1, AcquiredKnowledge.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEReference(getAcquiredKnowledge_Provenance(), this.getProvenance(), null, "provenance", null, 1, 1, AcquiredKnowledge.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, IS_COMPOSITE, !IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(provenanceEClass, Provenance.class, "Provenance", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getProvenance_Cycle(), theCorePackage.getInteger(), "cycle", null, 1, 1, Provenance.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getProvenance_Timestamp(), theCorePackage.getTime(), "timestamp", null, 1, 1, Provenance.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEReference(getProvenance_Strategy(), theCorePackage.getModelElement(), null, "strategy", null, 0, 1, Provenance.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getProvenance_Data(), theCorePackage.getModelElement(), null, "data", null, 0, -1, Provenance.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		// Initialize enums and add enum literals
		initEEnum(knowledgeKindEEnum, KnowledgeKind.class, "KnowledgeKind");
		addEEnumLiteral(knowledgeKindEEnum, KnowledgeKind.DOMAIN);
		addEEnumLiteral(knowledgeKindEEnum, KnowledgeKind.TECHNICAL);

		initEEnum(knowledgeStatusEEnum, KnowledgeStatus.class, "KnowledgeStatus");
		addEEnumLiteral(knowledgeStatusEEnum, KnowledgeStatus.TENTATIVE);
		addEEnumLiteral(knowledgeStatusEEnum, KnowledgeStatus.CONFIRMED);
		addEEnumLiteral(knowledgeStatusEEnum, KnowledgeStatus.REJECTED);

		// Create resource
		createResource(eNS_URI);
	}

} //AcquiredExplicitPackageImpl
