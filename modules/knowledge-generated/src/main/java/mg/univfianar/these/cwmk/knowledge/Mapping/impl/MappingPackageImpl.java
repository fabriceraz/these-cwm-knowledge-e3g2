/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping.impl;

import CWM.CWMPackage;

import CWM.Core.CorePackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.CoreExtensionPackageImpl;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;

import mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl;

import mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree;
import mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence;
import mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence;
import mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence;
import mg.univfianar.these.cwmk.knowledge.Mapping.MappingFactory;
import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;
import mg.univfianar.these.cwmk.knowledge.Mapping.RealizationCorrespondence;
import mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind;
import mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace;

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
public class MappingPackageImpl extends EPackageImpl implements MappingPackage {
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass correspondenceEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass realizationCorrespondenceEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass descriptionCorrespondenceEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass constraintCorrespondenceEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass transformationTraceEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EEnum alignmentDegreeEEnum = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EEnum traceKindEEnum = null;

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
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#eNS_URI
	 * @see #init()
	 * @generated
	 */
	private MappingPackageImpl() {
		super(eNS_URI, MappingFactory.eINSTANCE);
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
	 * <p>This method is used to initialize {@link MappingPackage#eINSTANCE} when that field is accessed.
	 * Clients should not invoke it directly. Instead, they should simply access that field to obtain the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #eNS_URI
	 * @see #createPackageContents()
	 * @see #initializePackageContents()
	 * @generated
	 */
	public static MappingPackage init() {
		if (isInited) return (MappingPackage)EPackage.Registry.INSTANCE.getEPackage(MappingPackage.eNS_URI);

		// Obtain or create and register package
		Object registeredMappingPackage = EPackage.Registry.INSTANCE.get(eNS_URI);
		MappingPackageImpl theMappingPackage = registeredMappingPackage instanceof MappingPackageImpl ? (MappingPackageImpl)registeredMappingPackage : new MappingPackageImpl();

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
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(AcquiredExplicitPackage.eNS_URI);
		AcquiredExplicitPackageImpl theAcquiredExplicitPackage = (AcquiredExplicitPackageImpl)(registeredPackage instanceof AcquiredExplicitPackageImpl ? registeredPackage : AcquiredExplicitPackage.eINSTANCE);

		// Create package meta-data objects
		theMappingPackage.createPackageContents();
		theCoreExtensionPackage.createPackageContents();
		theOntologyPackage.createPackageContents();
		theDLPackage.createPackageContents();
		theAcquiredExplicitPackage.createPackageContents();

		// Initialize created meta-data
		theMappingPackage.initializePackageContents();
		theCoreExtensionPackage.initializePackageContents();
		theOntologyPackage.initializePackageContents();
		theDLPackage.initializePackageContents();
		theAcquiredExplicitPackage.initializePackageContents();

		// Mark meta-data to indicate it can't be changed
		theMappingPackage.freeze();

		// Update the registry and return the package
		EPackage.Registry.INSTANCE.put(MappingPackage.eNS_URI, theMappingPackage);
		return theMappingPackage;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getCorrespondence() {
		return correspondenceEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getCorrespondence_Source() {
		return (EReference)correspondenceEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getCorrespondence_Target() {
		return (EReference)correspondenceEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getRealizationCorrespondence() {
		return realizationCorrespondenceEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getDescriptionCorrespondence() {
		return descriptionCorrespondenceEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getDescriptionCorrespondence_Alignment() {
		return (EAttribute)descriptionCorrespondenceEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getConstraintCorrespondence() {
		return constraintCorrespondenceEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getConstraintCorrespondence_LastCheck() {
		return (EAttribute)constraintCorrespondenceEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getConstraintCorrespondence_Violations() {
		return (EAttribute)constraintCorrespondenceEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getTransformationTrace() {
		return transformationTraceEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getTransformationTrace_Timestamp() {
		return (EAttribute)transformationTraceEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getTransformationTrace_Operation() {
		return (EAttribute)transformationTraceEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getTransformationTrace_Inputs() {
		return (EReference)transformationTraceEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getTransformationTrace_Outputs() {
		return (EReference)transformationTraceEClass.getEStructuralFeatures().get(3);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EReference getTransformationTrace_Produced() {
		return (EReference)transformationTraceEClass.getEStructuralFeatures().get(4);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EEnum getAlignmentDegree() {
		return alignmentDegreeEEnum;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EEnum getTraceKind() {
		return traceKindEEnum;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public MappingFactory getMappingFactory() {
		return (MappingFactory)getEFactoryInstance();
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
		correspondenceEClass = createEClass(CORRESPONDENCE);
		createEReference(correspondenceEClass, CORRESPONDENCE__SOURCE);
		createEReference(correspondenceEClass, CORRESPONDENCE__TARGET);

		realizationCorrespondenceEClass = createEClass(REALIZATION_CORRESPONDENCE);

		descriptionCorrespondenceEClass = createEClass(DESCRIPTION_CORRESPONDENCE);
		createEAttribute(descriptionCorrespondenceEClass, DESCRIPTION_CORRESPONDENCE__ALIGNMENT);

		constraintCorrespondenceEClass = createEClass(CONSTRAINT_CORRESPONDENCE);
		createEAttribute(constraintCorrespondenceEClass, CONSTRAINT_CORRESPONDENCE__LAST_CHECK);
		createEAttribute(constraintCorrespondenceEClass, CONSTRAINT_CORRESPONDENCE__VIOLATIONS);

		transformationTraceEClass = createEClass(TRANSFORMATION_TRACE);
		createEAttribute(transformationTraceEClass, TRANSFORMATION_TRACE__TIMESTAMP);
		createEAttribute(transformationTraceEClass, TRANSFORMATION_TRACE__OPERATION);
		createEReference(transformationTraceEClass, TRANSFORMATION_TRACE__INPUTS);
		createEReference(transformationTraceEClass, TRANSFORMATION_TRACE__OUTPUTS);
		createEReference(transformationTraceEClass, TRANSFORMATION_TRACE__PRODUCED);

		// Create enums
		alignmentDegreeEEnum = createEEnum(ALIGNMENT_DEGREE);
		traceKindEEnum = createEEnum(TRACE_KIND);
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
		CorePackage theCorePackage = (CorePackage)EPackage.Registry.INSTANCE.getEPackage(CorePackage.eNS_URI);
		OntologyPackage theOntologyPackage = (OntologyPackage)EPackage.Registry.INSTANCE.getEPackage(OntologyPackage.eNS_URI);

		// Create type parameters

		// Set bounds for type parameters

		// Add supertypes to classes
		correspondenceEClass.getESuperTypes().add(theCoreExtensionPackage.getAnnotatedElement());
		realizationCorrespondenceEClass.getESuperTypes().add(this.getCorrespondence());
		descriptionCorrespondenceEClass.getESuperTypes().add(this.getCorrespondence());
		constraintCorrespondenceEClass.getESuperTypes().add(this.getCorrespondence());
		transformationTraceEClass.getESuperTypes().add(theCoreExtensionPackage.getAnnotatedElement());

		// Initialize classes and features; add operations and parameters
		initEClass(correspondenceEClass, Correspondence.class, "Correspondence", IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEReference(getCorrespondence_Source(), theCorePackage.getModelElement(), null, "source", null, 1, 1, Correspondence.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getCorrespondence_Target(), theOntologyPackage.getKnowledgeElement(), null, "target", null, 1, 1, Correspondence.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		initEClass(realizationCorrespondenceEClass, RealizationCorrespondence.class, "RealizationCorrespondence", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);

		initEClass(descriptionCorrespondenceEClass, DescriptionCorrespondence.class, "DescriptionCorrespondence", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getDescriptionCorrespondence_Alignment(), this.getAlignmentDegree(), "alignment", null, 1, 1, DescriptionCorrespondence.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);

		initEClass(constraintCorrespondenceEClass, ConstraintCorrespondence.class, "ConstraintCorrespondence", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getConstraintCorrespondence_LastCheck(), theCorePackage.getTime(), "lastCheck", null, 0, 1, ConstraintCorrespondence.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getConstraintCorrespondence_Violations(), theCorePackage.getInteger(), "violations", null, 0, 1, ConstraintCorrespondence.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);

		initEClass(transformationTraceEClass, TransformationTrace.class, "TransformationTrace", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getTransformationTrace_Timestamp(), theCorePackage.getTime(), "timestamp", null, 1, 1, TransformationTrace.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getTransformationTrace_Operation(), this.getTraceKind(), "operation", null, 1, 1, TransformationTrace.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEReference(getTransformationTrace_Inputs(), theCorePackage.getModelElement(), null, "inputs", null, 0, -1, TransformationTrace.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getTransformationTrace_Outputs(), theCorePackage.getModelElement(), null, "outputs", null, 0, -1, TransformationTrace.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);
		initEReference(getTransformationTrace_Produced(), this.getCorrespondence(), null, "produced", null, 0, -1, TransformationTrace.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_COMPOSITE, IS_RESOLVE_PROXIES, !IS_UNSETTABLE, IS_UNIQUE, !IS_DERIVED, !IS_ORDERED);

		// Initialize enums and add enum literals
		initEEnum(alignmentDegreeEEnum, AlignmentDegree.class, "AlignmentDegree");
		addEEnumLiteral(alignmentDegreeEEnum, AlignmentDegree.UNCHECKED);
		addEEnumLiteral(alignmentDegreeEEnum, AlignmentDegree.ALIGNED);
		addEEnumLiteral(alignmentDegreeEEnum, AlignmentDegree.COMPATIBLE);
		addEEnumLiteral(alignmentDegreeEEnum, AlignmentDegree.CONFLICT);

		initEEnum(traceKindEEnum, TraceKind.class, "TraceKind");
		addEEnumLiteral(traceKindEEnum, TraceKind.K2MD);
		addEEnumLiteral(traceKindEEnum, TraceKind.MD2K);
		addEEnumLiteral(traceKindEEnum, TraceKind.CREATE_CORRESPONDENCE);
		addEEnumLiteral(traceKindEEnum, TraceKind.DELETE_CORRESPONDENCE);
		addEEnumLiteral(traceKindEEnum, TraceKind.REVISION);

		// Create resource
		createResource(eNS_URI);
	}

} //MappingPackageImpl
