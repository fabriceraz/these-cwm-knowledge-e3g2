/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.CoreExtension.impl;

import CWM.CWMPackage;

import CWM.Core.CorePackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;
import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionFactory;
import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;

import mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl;

import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;

import mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl;

import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;

import org.eclipse.emf.ecore.impl.EPackageImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model <b>Package</b>.
 * <!-- end-user-doc -->
 * @generated
 */
public class CoreExtensionPackageImpl extends EPackageImpl implements CoreExtensionPackage {
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass annotatedElementEClass = null;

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
	 * @see mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage#eNS_URI
	 * @see #init()
	 * @generated
	 */
	private CoreExtensionPackageImpl() {
		super(eNS_URI, CoreExtensionFactory.eINSTANCE);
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
	 * <p>This method is used to initialize {@link CoreExtensionPackage#eINSTANCE} when that field is accessed.
	 * Clients should not invoke it directly. Instead, they should simply access that field to obtain the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #eNS_URI
	 * @see #createPackageContents()
	 * @see #initializePackageContents()
	 * @generated
	 */
	public static CoreExtensionPackage init() {
		if (isInited) return (CoreExtensionPackage)EPackage.Registry.INSTANCE.getEPackage(CoreExtensionPackage.eNS_URI);

		// Obtain or create and register package
		Object registeredCoreExtensionPackage = EPackage.Registry.INSTANCE.get(eNS_URI);
		CoreExtensionPackageImpl theCoreExtensionPackage = registeredCoreExtensionPackage instanceof CoreExtensionPackageImpl ? (CoreExtensionPackageImpl)registeredCoreExtensionPackage : new CoreExtensionPackageImpl();

		isInited = true;

		// Initialize simple dependencies
		CWMPackage.eINSTANCE.eClass();

		// Obtain or create and register interdependencies
		Object registeredPackage = EPackage.Registry.INSTANCE.getEPackage(OntologyPackage.eNS_URI);
		OntologyPackageImpl theOntologyPackage = (OntologyPackageImpl)(registeredPackage instanceof OntologyPackageImpl ? registeredPackage : OntologyPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(DLPackage.eNS_URI);
		DLPackageImpl theDLPackage = (DLPackageImpl)(registeredPackage instanceof DLPackageImpl ? registeredPackage : DLPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(AcquiredExplicitPackage.eNS_URI);
		AcquiredExplicitPackageImpl theAcquiredExplicitPackage = (AcquiredExplicitPackageImpl)(registeredPackage instanceof AcquiredExplicitPackageImpl ? registeredPackage : AcquiredExplicitPackage.eINSTANCE);
		registeredPackage = EPackage.Registry.INSTANCE.getEPackage(MappingPackage.eNS_URI);
		MappingPackageImpl theMappingPackage = (MappingPackageImpl)(registeredPackage instanceof MappingPackageImpl ? registeredPackage : MappingPackage.eINSTANCE);

		// Create package meta-data objects
		theCoreExtensionPackage.createPackageContents();
		theOntologyPackage.createPackageContents();
		theDLPackage.createPackageContents();
		theAcquiredExplicitPackage.createPackageContents();
		theMappingPackage.createPackageContents();

		// Initialize created meta-data
		theCoreExtensionPackage.initializePackageContents();
		theOntologyPackage.initializePackageContents();
		theDLPackage.initializePackageContents();
		theAcquiredExplicitPackage.initializePackageContents();
		theMappingPackage.initializePackageContents();

		// Mark meta-data to indicate it can't be changed
		theCoreExtensionPackage.freeze();

		// Update the registry and return the package
		EPackage.Registry.INSTANCE.put(CoreExtensionPackage.eNS_URI, theCoreExtensionPackage);
		return theCoreExtensionPackage;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getAnnotatedElement() {
		return annotatedElementEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public CoreExtensionFactory getCoreExtensionFactory() {
		return (CoreExtensionFactory)getEFactoryInstance();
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
		annotatedElementEClass = createEClass(ANNOTATED_ELEMENT);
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
		CorePackage theCorePackage = (CorePackage)EPackage.Registry.INSTANCE.getEPackage(CorePackage.eNS_URI);

		// Create type parameters

		// Set bounds for type parameters

		// Add supertypes to classes
		annotatedElementEClass.getESuperTypes().add(theCorePackage.getModelElement());

		// Initialize classes and features; add operations and parameters
		initEClass(annotatedElementEClass, AnnotatedElement.class, "AnnotatedElement", IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);

		// Create resource
		createResource(eNS_URI);
	}

} //CoreExtensionPackageImpl
