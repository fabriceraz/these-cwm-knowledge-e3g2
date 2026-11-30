/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL.impl;

import CWM.CWMPackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.CoreExtensionPackageImpl;

import mg.univfianar.these.cwmk.knowledge.DL.ABoxAxiom;
import mg.univfianar.these.cwmk.knowledge.DL.Axiom;
import mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion;
import mg.univfianar.these.cwmk.knowledge.DL.DLFactory;
import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;
import mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion;
import mg.univfianar.these.cwmk.knowledge.DL.DifferentIndividuals;
import mg.univfianar.these.cwmk.knowledge.DL.DisjointClasses;
import mg.univfianar.these.cwmk.knowledge.DL.EquivalentClasses;
import mg.univfianar.these.cwmk.knowledge.DL.HasKey;
import mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion;
import mg.univfianar.these.cwmk.knowledge.DL.PropertyChain;
import mg.univfianar.these.cwmk.knowledge.DL.SameIndividual;
import mg.univfianar.these.cwmk.knowledge.DL.SubClassOf;
import mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf;
import mg.univfianar.these.cwmk.knowledge.DL.TBoxAxiom;

import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;

import mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl;

import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;

import org.eclipse.emf.ecore.impl.EPackageImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model <b>Package</b>.
 * <!-- end-user-doc -->
 * @generated
 */
public class DLPackageImpl extends EPackageImpl implements DLPackage {
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass axiomEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass tBoxAxiomEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass aBoxAxiomEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass subClassOfEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass equivalentClassesEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass disjointClassesEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass subPropertyOfEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass propertyChainEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass hasKeyEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass classAssertionEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass objectPropertyAssertionEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass dataPropertyAssertionEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass sameIndividualEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass differentIndividualsEClass = null;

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
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#eNS_URI
	 * @see #init()
	 * @generated
	 */
	private DLPackageImpl() {
		super(eNS_URI, DLFactory.eINSTANCE);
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
	 * <p>This method is used to initialize {@link DLPackage#eINSTANCE} when that field is accessed.
	 * Clients should not invoke it directly. Instead, they should simply access that field to obtain the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #eNS_URI
	 * @see #createPackageContents()
	 * @see #initializePackageContents()
	 * @generated
	 */
	public static DLPackage init() {
		if (isInited) return (DLPackage)EPackage.Registry.INSTANCE.getEPackage(DLPackage.eNS_URI);

		// Obtain or create and register package
		Object registeredDLPackage = EPackage.Registry.INSTANCE.get(eNS_URI);
		DLPackageImpl theDLPackage = registeredDLPackage instanceof DLPackageImpl ? (DLPackageImpl)registeredDLPackage : new DLPackageImpl();

		isInited = true;

		// Initialize simple dependencies
		CWMPackage.eINSTANCE.eClass();

		// Obtain or create and register interdependencies
		Object registeredPackage = EPackage.Registry.INSTANCE.getEPackage(CoreExtensionPackage.eNS_URI);
		CoreExtensionPackageImpl theCoreExtensionPackage = (CoreExtensionPackageImpl)(registeredPackage instanceof CoreExtensionPackageImpl ? registeredPackage : CoreExtensionPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(OntologyPackage.eNS_URI);
		OntologyPackageImpl theOntologyPackage = (OntologyPackageImpl)(registeredPackage instanceof OntologyPackageImpl ? registeredPackage : OntologyPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(AcquiredExplicitPackage.eNS_URI);
		AcquiredExplicitPackageImpl theAcquiredExplicitPackage = (AcquiredExplicitPackageImpl)(registeredPackage instanceof AcquiredExplicitPackageImpl ? registeredPackage : AcquiredExplicitPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(MappingPackage.eNS_URI);
		MappingPackageImpl theMappingPackage = (MappingPackageImpl)(registeredPackage instanceof MappingPackageImpl ? registeredPackage : MappingPackage.eINSTANCE);

		// Create package meta-data objects
		theDLPackage.createPackageContents();
		theCoreExtensionPackage.createPackageContents();
		theOntologyPackage.createPackageContents();
		theAcquiredExplicitPackage.createPackageContents();
		theMappingPackage.createPackageContents();

		// Initialize created meta-data
		theDLPackage.initializePackageContents();
		theCoreExtensionPackage.initializePackageContents();
		theOntologyPackage.initializePackageContents();
		theAcquiredExplicitPackage.initializePackageContents();
		theMappingPackage.initializePackageContents();

		// Mark meta-data to indicate it can't be changed
		theDLPackage.freeze();

		// Update the registry and return the package
		EPackage.Registry.INSTANCE.put(DLPackage.eNS_URI, theDLPackage);
		return theDLPackage;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getAxiom() {
		return axiomEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getTBoxAxiom() {
		return tBoxAxiomEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getABoxAxiom() {
		return aBoxAxiomEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getSubClassOf() {
		return subClassOfEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getSubClassOf_SubClass() {
		return (EReference)subClassOfEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getSubClassOf_SuperClass() {
		return (EReference)subClassOfEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getEquivalentClasses() {
		return equivalentClassesEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getEquivalentClasses_Classes() {
		return (EReference)equivalentClassesEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getDisjointClasses() {
		return disjointClassesEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getDisjointClasses_Classes() {
		return (EReference)disjointClassesEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getSubPropertyOf() {
		return subPropertyOfEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getSubPropertyOf_SubProperty() {
		return (EReference)subPropertyOfEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getSubPropertyOf_SuperProperty() {
		return (EReference)subPropertyOfEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getPropertyChain() {
		return propertyChainEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getPropertyChain_Properties() {
		return (EReference)propertyChainEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getPropertyChain_SuperProperty() {
		return (EReference)propertyChainEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getHasKey() {
		return hasKeyEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getHasKey_KeyClass() {
		return (EReference)hasKeyEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getHasKey_Properties() {
		return (EReference)hasKeyEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getClassAssertion() {
		return classAssertionEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getClassAssertion_Individual() {
		return (EReference)classAssertionEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getClassAssertion_Type() {
		return (EReference)classAssertionEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getObjectPropertyAssertion() {
		return objectPropertyAssertionEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getObjectPropertyAssertion_Subject() {
		return (EReference)objectPropertyAssertionEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getObjectPropertyAssertion_Property() {
		return (EReference)objectPropertyAssertionEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getObjectPropertyAssertion_Object() {
		return (EReference)objectPropertyAssertionEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getDataPropertyAssertion() {
		return dataPropertyAssertionEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getDataPropertyAssertion_Subject() {
		return (EReference)dataPropertyAssertionEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getDataPropertyAssertion_Property() {
		return (EReference)dataPropertyAssertionEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getDataPropertyAssertion_Value() {
		return (EReference)dataPropertyAssertionEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getSameIndividual() {
		return sameIndividualEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getSameIndividual_Individuals() {
		return (EReference)sameIndividualEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getDifferentIndividuals() {
		return differentIndividualsEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getDifferentIndividuals_Individuals() {
		return (EReference)differentIndividualsEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public DLFactory getDLFactory() {
		return (DLFactory)getEFactoryInstance();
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
		axiomEClass = createEClass(AXIOM);

		tBoxAxiomEClass = createEClass(TBOX_AXIOM);

		aBoxAxiomEClass = createEClass(ABOX_AXIOM);

		subClassOfEClass = createEClass(SUB_CLASS_OF);
		createEReference(subClassOfEClass, SUB_CLASS_OF__SUB_CLASS);
		createEReference(subClassOfEClass, SUB_CLASS_OF__SUPER_CLASS);

		equivalentClassesEClass = createEClass(EQUIVALENT_CLASSES);
		createEReference(equivalentClassesEClass, EQUIVALENT_CLASSES__CLASSES);

		disjointClassesEClass = createEClass(DISJOINT_CLASSES);
		createEReference(disjointClassesEClass, DISJOINT_CLASSES__CLASSES);

		subPropertyOfEClass = createEClass(SUB_PROPERTY_OF);
		createEReference(subPropertyOfEClass, SUB_PROPERTY_OF__SUB_PROPERTY);
		createEReference(subPropertyOfEClass, SUB_PROPERTY_OF__SUPER_PROPERTY);

		propertyChainEClass = createEClass(PROPERTY_CHAIN);
		createEReference(propertyChainEClass, PROPERTY_CHAIN__PROPERTIES);
		createEReference(propertyChainEClass, PROPERTY_CHAIN__SUPER_PROPERTY);

		hasKeyEClass = createEClass(HAS_KEY);
		createEReference(hasKeyEClass, HAS_KEY__KEY_CLASS);
		createEReference(hasKeyEClass, HAS_KEY__PROPERTIES);

		classAssertionEClass = createEClass(CLASS_ASSERTION);
		createEReference(classAssertionEClass, CLASS_ASSERTION__INDIVIDUAL);
		createEReference(classAssertionEClass, CLASS_ASSERTION__TYPE);

		objectPropertyAssertionEClass = createEClass(OBJECT_PROPERTY_ASSERTION);
		createEReference(objectPropertyAssertionEClass, OBJECT_PROPERTY_ASSERTION__SUBJECT);
		createEReference(objectPropertyAssertionEClass, OBJECT_PROPERTY_ASSERTION__PROPERTY);
		createEReference(objectPropertyAssertionEClass, OBJECT_PROPERTY_ASSERTION__OBJECT);

		dataPropertyAssertionEClass = createEClass(DATA_PROPERTY_ASSERTION);
		createEReference(dataPropertyAssertionEClass, DATA_PROPERTY_ASSERTION__SUBJECT);
		createEReference(dataPropertyAssertionEClass, DATA_PROPERTY_ASSERTION__PROPERTY);
		createEReference(dataPropertyAssertionEClass, DATA_PROPERTY_ASSERTION__VALUE);

		sameIndividualEClass = createEClass(SAME_INDIVIDUAL);
		createEReference(sameIndividualEClass, SAME_INDIVIDUAL__INDIVIDUALS);

		differentIndividualsEClass = createEClass(DIFFERENT_INDIVIDUALS);
		createEReference(differentIndividualsEClass, DIFFERENT_INDIVIDUALS__INDIVIDUALS);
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
		OntologyPackage theOntologyPackage = (OntologyPackage)EPackage.Registry.INSTANCE.getEPackage(OntologyPackage.eNS_URI);

		// Create type parameters

		// Set bounds for type parameters

		// Add supertypes to classes
		axiomEClass.getESuperTypes().add(theOntologyPackage.getKnowledgeElement());
		tBoxAxiomEClass.getESuperTypes().add(this.getAxiom());
		aBoxAxiomEClass.getESuperTypes().add(this.getAxiom());
		subClassOfEClass.getESuperTypes().add(this.getTBoxAxiom());
		equivalentClassesEClass.getESuperTypes().add(this.getTBoxAxiom());
		disjointClassesEClass.getESuperTypes().add(this.getTBoxAxiom());
		subPropertyOfEClass.getESuperTypes().add(this.getTBoxAxiom());
		propertyChainEClass.getESuperTypes().add(this.getTBoxAxiom());
		hasKeyEClass.getESuperTypes().add(this.getTBoxAxiom());
		classAssertionEClass.getESuperTypes().add(this.getABoxAxiom());
		objectPropertyAssertionEClass.getESuperTypes().add(this.getABoxAxiom());
		dataPropertyAssertionEClass.getESuperTypes().add(this.getABoxAxiom());
		sameIndividualEClass.getESuperTypes().add(this.getABoxAxiom());
		differentIndividualsEClass.getESuperTypes().add(this.getABoxAxiom());

		// Initialize classes and features; add operations and parameters
		initEClass(axiomEClass, Axiom.class, "Axiom", IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);

		initEClass(tBoxAxiomEClass, TBoxAxiom.class, "TBoxAxiom", IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);

		initEClass(aBoxAxiomEClass, ABoxAxiom.class, "ABoxAxiom", IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);

		initEClass(subClassOfEClass, SubClassOf.class, "SubClassOf", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getSubClassOf_SubClass(), theOntologyPackage.getClass_(), null, "subClass", null, 1, 1, SubClassOf.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getSubClassOf_SuperClass(), theOntologyPackage.getClass_(), null, "superClass", null, 1, 1, SubClassOf.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(equivalentClassesEClass, EquivalentClasses.class, "EquivalentClasses", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getEquivalentClasses_Classes(), theOntologyPackage.getClass_(), null, "classes", null, 2, -1, EquivalentClasses.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(disjointClassesEClass, DisjointClasses.class, "DisjointClasses", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getDisjointClasses_Classes(), theOntologyPackage.getClass_(), null, "classes", null, 2, -1, DisjointClasses.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(subPropertyOfEClass, SubPropertyOf.class, "SubPropertyOf", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getSubPropertyOf_SubProperty(), theOntologyPackage.getProperty(), null, "subProperty", null, 1, 1, SubPropertyOf.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getSubPropertyOf_SuperProperty(), theOntologyPackage.getProperty(), null, "superProperty", null, 1, 1, SubPropertyOf.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(propertyChainEClass, PropertyChain.class, "PropertyChain", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getPropertyChain_Properties(), theOntologyPackage.getObjectProperty(), null, "properties", null, 2, -1, PropertyChain.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, !IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEReference(getPropertyChain_SuperProperty(), theOntologyPackage.getObjectProperty(), null, "superProperty", null, 1, 1, PropertyChain.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(hasKeyEClass, HasKey.class, "HasKey", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getHasKey_KeyClass(), theOntologyPackage.getClass_(), null, "keyClass", null, 1, 1, HasKey.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getHasKey_Properties(), theOntologyPackage.getProperty(), null, "properties", null, 1, -1, HasKey.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(classAssertionEClass, ClassAssertion.class, "ClassAssertion", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getClassAssertion_Individual(), theOntologyPackage.getIndividual(), null, "individual", null, 1, 1, ClassAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getClassAssertion_Type(), theOntologyPackage.getClass_(), null, "type", null, 1, 1, ClassAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(objectPropertyAssertionEClass, ObjectPropertyAssertion.class, "ObjectPropertyAssertion", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getObjectPropertyAssertion_Subject(), theOntologyPackage.getIndividual(), null, "subject", null, 1, 1, ObjectPropertyAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getObjectPropertyAssertion_Property(), theOntologyPackage.getObjectProperty(), null, "property", null, 1, 1, ObjectPropertyAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getObjectPropertyAssertion_Object(), theOntologyPackage.getIndividual(), null, "object", null, 1, 1, ObjectPropertyAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(dataPropertyAssertionEClass, DataPropertyAssertion.class, "DataPropertyAssertion", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getDataPropertyAssertion_Subject(), theOntologyPackage.getIndividual(), null, "subject", null, 1, 1, DataPropertyAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getDataPropertyAssertion_Property(), theOntologyPackage.getDataTypeProperty(), null, "property", null, 1, 1, DataPropertyAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getDataPropertyAssertion_Value(), theOntologyPackage.getLiteral(), null, "value", null, 1, 1, DataPropertyAssertion.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, IS_COMPOSITE, !IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(sameIndividualEClass, SameIndividual.class, "SameIndividual", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getSameIndividual_Individuals(), theOntologyPackage.getIndividual(), null, "individuals", null, 2, -1, SameIndividual.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(differentIndividualsEClass, DifferentIndividuals.class, "DifferentIndividuals", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getDifferentIndividuals_Individuals(), theOntologyPackage.getIndividual(), null, "individuals", null, 2, -1, DifferentIndividuals.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		// Create resource
		createResource(eNS_URI);
	}

} //DLPackageImpl
