/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;

/**
 * <!-- begin-user-doc -->
 * The <b>Package</b> for the model.
 * It contains accessors for the meta objects to represent
 * <ul>
 *   <li>each class,</li>
 *   <li>each feature of each class,</li>
 *   <li>each enum,</li>
 *   <li>and each data type</li>
 * </ul>
 * <!-- end-user-doc -->
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLFactory
 * @model kind="package"
 * @generated
 */
public interface DLPackage extends EPackage {
	/**
	 * The package name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNAME = "DL";

	/**
	 * The package namespace URI.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_URI = "http://www.univ-fianarantsoa.mg/these/cwmk/DL";

	/**
	 * The package namespace name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_PREFIX = "dL";

	/**
	 * The singleton instance of the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	DLPackage eINSTANCE = mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl.init();

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.AxiomImpl <em>Axiom</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.AxiomImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getAxiom()
	 * @generated
	 */
	int AXIOM = 0;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__NAME = OntologyPackage.KNOWLEDGE_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__VISIBILITY = OntologyPackage.KNOWLEDGE_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__CLIENT_DEPENDENCY = OntologyPackage.KNOWLEDGE_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__CONSTRAINT = OntologyPackage.KNOWLEDGE_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__IMPORTER = OntologyPackage.KNOWLEDGE_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__NAMESPACE = OntologyPackage.KNOWLEDGE_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM__TAGGED_VALUE = OntologyPackage.KNOWLEDGE_ELEMENT__TAGGED_VALUE;

	/**
	 * The number of structural features of the '<em>Axiom</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int AXIOM_FEATURE_COUNT = OntologyPackage.KNOWLEDGE_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.TBoxAxiomImpl <em>TBox Axiom</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.TBoxAxiomImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getTBoxAxiom()
	 * @generated
	 */
	int TBOX_AXIOM = 1;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__NAME = AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__VISIBILITY = AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__CLIENT_DEPENDENCY = AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__CONSTRAINT = AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__IMPORTER = AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__NAMESPACE = AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM__TAGGED_VALUE = AXIOM__TAGGED_VALUE;

	/**
	 * The number of structural features of the '<em>TBox Axiom</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TBOX_AXIOM_FEATURE_COUNT = AXIOM_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.ABoxAxiomImpl <em>ABox Axiom</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.ABoxAxiomImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getABoxAxiom()
	 * @generated
	 */
	int ABOX_AXIOM = 2;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__NAME = AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__VISIBILITY = AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__CLIENT_DEPENDENCY = AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__CONSTRAINT = AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__IMPORTER = AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__NAMESPACE = AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM__TAGGED_VALUE = AXIOM__TAGGED_VALUE;

	/**
	 * The number of structural features of the '<em>ABox Axiom</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ABOX_AXIOM_FEATURE_COUNT = AXIOM_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SubClassOfImpl <em>Sub Class Of</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.SubClassOfImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getSubClassOf()
	 * @generated
	 */
	int SUB_CLASS_OF = 3;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__NAME = TBOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__VISIBILITY = TBOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__CLIENT_DEPENDENCY = TBOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__CONSTRAINT = TBOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__IMPORTER = TBOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__NAMESPACE = TBOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__TAGGED_VALUE = TBOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Sub Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__SUB_CLASS = TBOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Super Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF__SUPER_CLASS = TBOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Sub Class Of</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_CLASS_OF_FEATURE_COUNT = TBOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.EquivalentClassesImpl <em>Equivalent Classes</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.EquivalentClassesImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getEquivalentClasses()
	 * @generated
	 */
	int EQUIVALENT_CLASSES = 4;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__NAME = TBOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__VISIBILITY = TBOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__CLIENT_DEPENDENCY = TBOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__CONSTRAINT = TBOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__IMPORTER = TBOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__NAMESPACE = TBOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__TAGGED_VALUE = TBOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Classes</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES__CLASSES = TBOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Equivalent Classes</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EQUIVALENT_CLASSES_FEATURE_COUNT = TBOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DisjointClassesImpl <em>Disjoint Classes</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DisjointClassesImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getDisjointClasses()
	 * @generated
	 */
	int DISJOINT_CLASSES = 5;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__NAME = TBOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__VISIBILITY = TBOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__CLIENT_DEPENDENCY = TBOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__CONSTRAINT = TBOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__IMPORTER = TBOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__NAMESPACE = TBOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__TAGGED_VALUE = TBOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Classes</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES__CLASSES = TBOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Disjoint Classes</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DISJOINT_CLASSES_FEATURE_COUNT = TBOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SubPropertyOfImpl <em>Sub Property Of</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.SubPropertyOfImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getSubPropertyOf()
	 * @generated
	 */
	int SUB_PROPERTY_OF = 6;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__NAME = TBOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__VISIBILITY = TBOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__CLIENT_DEPENDENCY = TBOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__CONSTRAINT = TBOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__IMPORTER = TBOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__NAMESPACE = TBOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__TAGGED_VALUE = TBOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Sub Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__SUB_PROPERTY = TBOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Super Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF__SUPER_PROPERTY = TBOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Sub Property Of</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SUB_PROPERTY_OF_FEATURE_COUNT = TBOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.PropertyChainImpl <em>Property Chain</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.PropertyChainImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getPropertyChain()
	 * @generated
	 */
	int PROPERTY_CHAIN = 7;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__NAME = TBOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__VISIBILITY = TBOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__CLIENT_DEPENDENCY = TBOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__CONSTRAINT = TBOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__IMPORTER = TBOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__NAMESPACE = TBOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__TAGGED_VALUE = TBOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Properties</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__PROPERTIES = TBOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Super Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN__SUPER_PROPERTY = TBOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Property Chain</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_CHAIN_FEATURE_COUNT = TBOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.HasKeyImpl <em>Has Key</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.HasKeyImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getHasKey()
	 * @generated
	 */
	int HAS_KEY = 8;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__NAME = TBOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__VISIBILITY = TBOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__CLIENT_DEPENDENCY = TBOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__CONSTRAINT = TBOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__IMPORTER = TBOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__NAMESPACE = TBOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__TAGGED_VALUE = TBOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Key Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__KEY_CLASS = TBOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Properties</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY__PROPERTIES = TBOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Has Key</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HAS_KEY_FEATURE_COUNT = TBOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.ClassAssertionImpl <em>Class Assertion</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.ClassAssertionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getClassAssertion()
	 * @generated
	 */
	int CLASS_ASSERTION = 9;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__NAME = ABOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__VISIBILITY = ABOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__CLIENT_DEPENDENCY = ABOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__CONSTRAINT = ABOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__IMPORTER = ABOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__NAMESPACE = ABOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__TAGGED_VALUE = ABOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Individual</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__INDIVIDUAL = ABOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Type</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION__TYPE = ABOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Class Assertion</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_ASSERTION_FEATURE_COUNT = ABOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.ObjectPropertyAssertionImpl <em>Object Property Assertion</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.ObjectPropertyAssertionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getObjectPropertyAssertion()
	 * @generated
	 */
	int OBJECT_PROPERTY_ASSERTION = 10;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__NAME = ABOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__VISIBILITY = ABOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__CLIENT_DEPENDENCY = ABOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__CONSTRAINT = ABOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__IMPORTER = ABOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__NAMESPACE = ABOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__TAGGED_VALUE = ABOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Subject</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__SUBJECT = ABOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__PROPERTY = ABOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Object</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION__OBJECT = ABOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The number of structural features of the '<em>Object Property Assertion</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_ASSERTION_FEATURE_COUNT = ABOX_AXIOM_FEATURE_COUNT + 3;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl <em>Data Property Assertion</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getDataPropertyAssertion()
	 * @generated
	 */
	int DATA_PROPERTY_ASSERTION = 11;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__NAME = ABOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__VISIBILITY = ABOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__CLIENT_DEPENDENCY = ABOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__CONSTRAINT = ABOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__IMPORTER = ABOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__NAMESPACE = ABOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__TAGGED_VALUE = ABOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Subject</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__SUBJECT = ABOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__PROPERTY = ABOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Value</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION__VALUE = ABOX_AXIOM_FEATURE_COUNT + 2;

	/**
	 * The number of structural features of the '<em>Data Property Assertion</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_PROPERTY_ASSERTION_FEATURE_COUNT = ABOX_AXIOM_FEATURE_COUNT + 3;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SameIndividualImpl <em>Same Individual</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.SameIndividualImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getSameIndividual()
	 * @generated
	 */
	int SAME_INDIVIDUAL = 12;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__NAME = ABOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__VISIBILITY = ABOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__CLIENT_DEPENDENCY = ABOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__CONSTRAINT = ABOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__IMPORTER = ABOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__NAMESPACE = ABOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__TAGGED_VALUE = ABOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Individuals</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL__INDIVIDUALS = ABOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Same Individual</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SAME_INDIVIDUAL_FEATURE_COUNT = ABOX_AXIOM_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DifferentIndividualsImpl <em>Different Individuals</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DifferentIndividualsImpl
	 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getDifferentIndividuals()
	 * @generated
	 */
	int DIFFERENT_INDIVIDUALS = 13;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__NAME = ABOX_AXIOM__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__VISIBILITY = ABOX_AXIOM__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__CLIENT_DEPENDENCY = ABOX_AXIOM__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__CONSTRAINT = ABOX_AXIOM__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__IMPORTER = ABOX_AXIOM__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__NAMESPACE = ABOX_AXIOM__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__TAGGED_VALUE = ABOX_AXIOM__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Individuals</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS__INDIVIDUALS = ABOX_AXIOM_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Different Individuals</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIFFERENT_INDIVIDUALS_FEATURE_COUNT = ABOX_AXIOM_FEATURE_COUNT + 1;


	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.Axiom <em>Axiom</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Axiom</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.Axiom
	 * @generated
	 */
	EClass getAxiom();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.TBoxAxiom <em>TBox Axiom</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>TBox Axiom</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.TBoxAxiom
	 * @generated
	 */
	EClass getTBoxAxiom();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.ABoxAxiom <em>ABox Axiom</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>ABox Axiom</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ABoxAxiom
	 * @generated
	 */
	EClass getABoxAxiom();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf <em>Sub Class Of</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Sub Class Of</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SubClassOf
	 * @generated
	 */
	EClass getSubClassOf();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSubClass <em>Sub Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Sub Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSubClass()
	 * @see #getSubClassOf()
	 * @generated
	 */
	EReference getSubClassOf_SubClass();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSuperClass <em>Super Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Super Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSuperClass()
	 * @see #getSubClassOf()
	 * @generated
	 */
	EReference getSubClassOf_SuperClass();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.EquivalentClasses <em>Equivalent Classes</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Equivalent Classes</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.EquivalentClasses
	 * @generated
	 */
	EClass getEquivalentClasses();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.DL.EquivalentClasses#getClasses <em>Classes</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Classes</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.EquivalentClasses#getClasses()
	 * @see #getEquivalentClasses()
	 * @generated
	 */
	EReference getEquivalentClasses_Classes();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.DisjointClasses <em>Disjoint Classes</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Disjoint Classes</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DisjointClasses
	 * @generated
	 */
	EClass getDisjointClasses();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.DL.DisjointClasses#getClasses <em>Classes</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Classes</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DisjointClasses#getClasses()
	 * @see #getDisjointClasses()
	 * @generated
	 */
	EReference getDisjointClasses_Classes();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf <em>Sub Property Of</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Sub Property Of</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf
	 * @generated
	 */
	EClass getSubPropertyOf();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSubProperty <em>Sub Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Sub Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSubProperty()
	 * @see #getSubPropertyOf()
	 * @generated
	 */
	EReference getSubPropertyOf_SubProperty();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSuperProperty <em>Super Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Super Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSuperProperty()
	 * @see #getSubPropertyOf()
	 * @generated
	 */
	EReference getSubPropertyOf_SuperProperty();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.PropertyChain <em>Property Chain</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Property Chain</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.PropertyChain
	 * @generated
	 */
	EClass getPropertyChain();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getProperties <em>Properties</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Properties</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getProperties()
	 * @see #getPropertyChain()
	 * @generated
	 */
	EReference getPropertyChain_Properties();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getSuperProperty <em>Super Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Super Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getSuperProperty()
	 * @see #getPropertyChain()
	 * @generated
	 */
	EReference getPropertyChain_SuperProperty();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.HasKey <em>Has Key</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Has Key</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.HasKey
	 * @generated
	 */
	EClass getHasKey();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.HasKey#getKeyClass <em>Key Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Key Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.HasKey#getKeyClass()
	 * @see #getHasKey()
	 * @generated
	 */
	EReference getHasKey_KeyClass();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.DL.HasKey#getProperties <em>Properties</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Properties</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.HasKey#getProperties()
	 * @see #getHasKey()
	 * @generated
	 */
	EReference getHasKey_Properties();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion <em>Class Assertion</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Class Assertion</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion
	 * @generated
	 */
	EClass getClassAssertion();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getIndividual <em>Individual</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Individual</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getIndividual()
	 * @see #getClassAssertion()
	 * @generated
	 */
	EReference getClassAssertion_Individual();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getType <em>Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Type</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getType()
	 * @see #getClassAssertion()
	 * @generated
	 */
	EReference getClassAssertion_Type();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion <em>Object Property Assertion</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Object Property Assertion</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion
	 * @generated
	 */
	EClass getObjectPropertyAssertion();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getSubject <em>Subject</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Subject</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getSubject()
	 * @see #getObjectPropertyAssertion()
	 * @generated
	 */
	EReference getObjectPropertyAssertion_Subject();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getProperty <em>Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getProperty()
	 * @see #getObjectPropertyAssertion()
	 * @generated
	 */
	EReference getObjectPropertyAssertion_Property();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getObject <em>Object</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Object</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getObject()
	 * @see #getObjectPropertyAssertion()
	 * @generated
	 */
	EReference getObjectPropertyAssertion_Object();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion <em>Data Property Assertion</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Data Property Assertion</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion
	 * @generated
	 */
	EClass getDataPropertyAssertion();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getSubject <em>Subject</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Subject</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getSubject()
	 * @see #getDataPropertyAssertion()
	 * @generated
	 */
	EReference getDataPropertyAssertion_Subject();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getProperty <em>Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getProperty()
	 * @see #getDataPropertyAssertion()
	 * @generated
	 */
	EReference getDataPropertyAssertion_Property();

	/**
	 * Returns the meta object for the containment reference '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference '<em>Value</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getValue()
	 * @see #getDataPropertyAssertion()
	 * @generated
	 */
	EReference getDataPropertyAssertion_Value();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.SameIndividual <em>Same Individual</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Same Individual</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SameIndividual
	 * @generated
	 */
	EClass getSameIndividual();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.DL.SameIndividual#getIndividuals <em>Individuals</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Individuals</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.SameIndividual#getIndividuals()
	 * @see #getSameIndividual()
	 * @generated
	 */
	EReference getSameIndividual_Individuals();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.DL.DifferentIndividuals <em>Different Individuals</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Different Individuals</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DifferentIndividuals
	 * @generated
	 */
	EClass getDifferentIndividuals();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.DL.DifferentIndividuals#getIndividuals <em>Individuals</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Individuals</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DifferentIndividuals#getIndividuals()
	 * @see #getDifferentIndividuals()
	 * @generated
	 */
	EReference getDifferentIndividuals_Individuals();

	/**
	 * Returns the factory that creates the instances of the model.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the factory that creates the instances of the model.
	 * @generated
	 */
	DLFactory getDLFactory();

	/**
	 * <!-- begin-user-doc -->
	 * Defines literals for the meta objects that represent
	 * <ul>
	 *   <li>each class,</li>
	 *   <li>each feature of each class,</li>
	 *   <li>each enum,</li>
	 *   <li>and each data type</li>
	 * </ul>
	 * <!-- end-user-doc -->
	 * @generated
	 */
	interface Literals {
		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.AxiomImpl <em>Axiom</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.AxiomImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getAxiom()
		 * @generated
		 */
		EClass AXIOM = eINSTANCE.getAxiom();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.TBoxAxiomImpl <em>TBox Axiom</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.TBoxAxiomImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getTBoxAxiom()
		 * @generated
		 */
		EClass TBOX_AXIOM = eINSTANCE.getTBoxAxiom();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.ABoxAxiomImpl <em>ABox Axiom</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.ABoxAxiomImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getABoxAxiom()
		 * @generated
		 */
		EClass ABOX_AXIOM = eINSTANCE.getABoxAxiom();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SubClassOfImpl <em>Sub Class Of</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.SubClassOfImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getSubClassOf()
		 * @generated
		 */
		EClass SUB_CLASS_OF = eINSTANCE.getSubClassOf();

		/**
		 * The meta object literal for the '<em><b>Sub Class</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference SUB_CLASS_OF__SUB_CLASS = eINSTANCE.getSubClassOf_SubClass();

		/**
		 * The meta object literal for the '<em><b>Super Class</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference SUB_CLASS_OF__SUPER_CLASS = eINSTANCE.getSubClassOf_SuperClass();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.EquivalentClassesImpl <em>Equivalent Classes</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.EquivalentClassesImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getEquivalentClasses()
		 * @generated
		 */
		EClass EQUIVALENT_CLASSES = eINSTANCE.getEquivalentClasses();

		/**
		 * The meta object literal for the '<em><b>Classes</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference EQUIVALENT_CLASSES__CLASSES = eINSTANCE.getEquivalentClasses_Classes();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DisjointClassesImpl <em>Disjoint Classes</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DisjointClassesImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getDisjointClasses()
		 * @generated
		 */
		EClass DISJOINT_CLASSES = eINSTANCE.getDisjointClasses();

		/**
		 * The meta object literal for the '<em><b>Classes</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DISJOINT_CLASSES__CLASSES = eINSTANCE.getDisjointClasses_Classes();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SubPropertyOfImpl <em>Sub Property Of</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.SubPropertyOfImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getSubPropertyOf()
		 * @generated
		 */
		EClass SUB_PROPERTY_OF = eINSTANCE.getSubPropertyOf();

		/**
		 * The meta object literal for the '<em><b>Sub Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference SUB_PROPERTY_OF__SUB_PROPERTY = eINSTANCE.getSubPropertyOf_SubProperty();

		/**
		 * The meta object literal for the '<em><b>Super Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference SUB_PROPERTY_OF__SUPER_PROPERTY = eINSTANCE.getSubPropertyOf_SuperProperty();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.PropertyChainImpl <em>Property Chain</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.PropertyChainImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getPropertyChain()
		 * @generated
		 */
		EClass PROPERTY_CHAIN = eINSTANCE.getPropertyChain();

		/**
		 * The meta object literal for the '<em><b>Properties</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference PROPERTY_CHAIN__PROPERTIES = eINSTANCE.getPropertyChain_Properties();

		/**
		 * The meta object literal for the '<em><b>Super Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference PROPERTY_CHAIN__SUPER_PROPERTY = eINSTANCE.getPropertyChain_SuperProperty();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.HasKeyImpl <em>Has Key</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.HasKeyImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getHasKey()
		 * @generated
		 */
		EClass HAS_KEY = eINSTANCE.getHasKey();

		/**
		 * The meta object literal for the '<em><b>Key Class</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference HAS_KEY__KEY_CLASS = eINSTANCE.getHasKey_KeyClass();

		/**
		 * The meta object literal for the '<em><b>Properties</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference HAS_KEY__PROPERTIES = eINSTANCE.getHasKey_Properties();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.ClassAssertionImpl <em>Class Assertion</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.ClassAssertionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getClassAssertion()
		 * @generated
		 */
		EClass CLASS_ASSERTION = eINSTANCE.getClassAssertion();

		/**
		 * The meta object literal for the '<em><b>Individual</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CLASS_ASSERTION__INDIVIDUAL = eINSTANCE.getClassAssertion_Individual();

		/**
		 * The meta object literal for the '<em><b>Type</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CLASS_ASSERTION__TYPE = eINSTANCE.getClassAssertion_Type();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.ObjectPropertyAssertionImpl <em>Object Property Assertion</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.ObjectPropertyAssertionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getObjectPropertyAssertion()
		 * @generated
		 */
		EClass OBJECT_PROPERTY_ASSERTION = eINSTANCE.getObjectPropertyAssertion();

		/**
		 * The meta object literal for the '<em><b>Subject</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference OBJECT_PROPERTY_ASSERTION__SUBJECT = eINSTANCE.getObjectPropertyAssertion_Subject();

		/**
		 * The meta object literal for the '<em><b>Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference OBJECT_PROPERTY_ASSERTION__PROPERTY = eINSTANCE.getObjectPropertyAssertion_Property();

		/**
		 * The meta object literal for the '<em><b>Object</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference OBJECT_PROPERTY_ASSERTION__OBJECT = eINSTANCE.getObjectPropertyAssertion_Object();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl <em>Data Property Assertion</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getDataPropertyAssertion()
		 * @generated
		 */
		EClass DATA_PROPERTY_ASSERTION = eINSTANCE.getDataPropertyAssertion();

		/**
		 * The meta object literal for the '<em><b>Subject</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DATA_PROPERTY_ASSERTION__SUBJECT = eINSTANCE.getDataPropertyAssertion_Subject();

		/**
		 * The meta object literal for the '<em><b>Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DATA_PROPERTY_ASSERTION__PROPERTY = eINSTANCE.getDataPropertyAssertion_Property();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' containment reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DATA_PROPERTY_ASSERTION__VALUE = eINSTANCE.getDataPropertyAssertion_Value();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SameIndividualImpl <em>Same Individual</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.SameIndividualImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getSameIndividual()
		 * @generated
		 */
		EClass SAME_INDIVIDUAL = eINSTANCE.getSameIndividual();

		/**
		 * The meta object literal for the '<em><b>Individuals</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference SAME_INDIVIDUAL__INDIVIDUALS = eINSTANCE.getSameIndividual_Individuals();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DifferentIndividualsImpl <em>Different Individuals</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DifferentIndividualsImpl
		 * @see mg.univfianar.these.cwmk.knowledge.DL.impl.DLPackageImpl#getDifferentIndividuals()
		 * @generated
		 */
		EClass DIFFERENT_INDIVIDUALS = eINSTANCE.getDifferentIndividuals();

		/**
		 * The meta object literal for the '<em><b>Individuals</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DIFFERENT_INDIVIDUALS__INDIVIDUALS = eINSTANCE.getDifferentIndividuals_Individuals();

	}

} //DLPackage
