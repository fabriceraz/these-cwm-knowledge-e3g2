/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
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
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyFactory
 * @model kind="package"
 * @generated
 */
public interface OntologyPackage extends EPackage {
	/**
	 * The package name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNAME = "Ontology";

	/**
	 * The package namespace URI.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_URI = "http://www.univ-fianarantsoa.mg/these/cwmk/Ontology";

	/**
	 * The package namespace name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_PREFIX = "ontology";

	/**
	 * The singleton instance of the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	OntologyPackage eINSTANCE = mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl.init();

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.KnowledgeElementImpl <em>Knowledge Element</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.KnowledgeElementImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getKnowledgeElement()
	 * @generated
	 */
	int KNOWLEDGE_ELEMENT = 0;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The number of structural features of the '<em>Knowledge Element</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_ELEMENT_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyImpl <em>Ontology</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getOntology()
	 * @generated
	 */
	int ONTOLOGY = 1;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__URI = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Version Info</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__VERSION_INFO = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Element</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__ELEMENT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The feature id for the '<em><b>Annotation</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY__ANNOTATION = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 3;

	/**
	 * The number of structural features of the '<em>Ontology</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 4;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyElementImpl <em>Element</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyElementImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getOntologyElement()
	 * @generated
	 */
	int ONTOLOGY_ELEMENT = 2;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__NAME = KNOWLEDGE_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__VISIBILITY = KNOWLEDGE_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__CLIENT_DEPENDENCY = KNOWLEDGE_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__CONSTRAINT = KNOWLEDGE_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__IMPORTER = KNOWLEDGE_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__NAMESPACE = KNOWLEDGE_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__TAGGED_VALUE = KNOWLEDGE_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT__URI = KNOWLEDGE_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Element</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ONTOLOGY_ELEMENT_FEATURE_COUNT = KNOWLEDGE_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ClassImpl <em>Class</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.ClassImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getClass_()
	 * @generated
	 */
	int CLASS = 3;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__NAME = ONTOLOGY_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__VISIBILITY = ONTOLOGY_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__CLIENT_DEPENDENCY = ONTOLOGY_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__CONSTRAINT = ONTOLOGY_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__IMPORTER = ONTOLOGY_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__NAMESPACE = ONTOLOGY_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__TAGGED_VALUE = ONTOLOGY_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS__URI = ONTOLOGY_ELEMENT__URI;

	/**
	 * The number of structural features of the '<em>Class</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CLASS_FEATURE_COUNT = ONTOLOGY_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.PropertyImpl <em>Property</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.PropertyImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getProperty()
	 * @generated
	 */
	int PROPERTY = 4;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__NAME = ONTOLOGY_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__VISIBILITY = ONTOLOGY_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__CLIENT_DEPENDENCY = ONTOLOGY_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__CONSTRAINT = ONTOLOGY_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__IMPORTER = ONTOLOGY_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__NAMESPACE = ONTOLOGY_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__TAGGED_VALUE = ONTOLOGY_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__URI = ONTOLOGY_ELEMENT__URI;

	/**
	 * The feature id for the '<em><b>Functional</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__FUNCTIONAL = ONTOLOGY_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY__DEPRECATED = ONTOLOGY_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Property</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROPERTY_FEATURE_COUNT = ONTOLOGY_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataRangeImpl <em>Data Range</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataRangeImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDataRange()
	 * @generated
	 */
	int DATA_RANGE = 5;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__NAME = ONTOLOGY_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__VISIBILITY = ONTOLOGY_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__CLIENT_DEPENDENCY = ONTOLOGY_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__CONSTRAINT = ONTOLOGY_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__IMPORTER = ONTOLOGY_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__NAMESPACE = ONTOLOGY_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__TAGGED_VALUE = ONTOLOGY_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE__URI = ONTOLOGY_ELEMENT__URI;

	/**
	 * The number of structural features of the '<em>Data Range</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_RANGE_FEATURE_COUNT = ONTOLOGY_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.IndividualImpl <em>Individual</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.IndividualImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getIndividual()
	 * @generated
	 */
	int INDIVIDUAL = 6;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__NAME = ONTOLOGY_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__VISIBILITY = ONTOLOGY_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__CLIENT_DEPENDENCY = ONTOLOGY_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__CONSTRAINT = ONTOLOGY_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__IMPORTER = ONTOLOGY_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__NAMESPACE = ONTOLOGY_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__TAGGED_VALUE = ONTOLOGY_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL__URI = ONTOLOGY_ELEMENT__URI;

	/**
	 * The number of structural features of the '<em>Individual</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INDIVIDUAL_FEATURE_COUNT = ONTOLOGY_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationPropertyImpl <em>Annotation Property</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationPropertyImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAnnotationProperty()
	 * @generated
	 */
	int ANNOTATION_PROPERTY = 7;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__NAME = ONTOLOGY_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__VISIBILITY = ONTOLOGY_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__CLIENT_DEPENDENCY = ONTOLOGY_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__CONSTRAINT = ONTOLOGY_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__IMPORTER = ONTOLOGY_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__NAMESPACE = ONTOLOGY_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__TAGGED_VALUE = ONTOLOGY_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY__URI = ONTOLOGY_ELEMENT__URI;

	/**
	 * The number of structural features of the '<em>Annotation Property</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_PROPERTY_FEATURE_COUNT = ONTOLOGY_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationImpl <em>Annotation</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAnnotation()
	 * @generated
	 */
	int ANNOTATION = 8;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Subject</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__SUBJECT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__PROPERTY = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Value</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The feature id for the '<em><b>Value Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION__VALUE_URI = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 3;

	/**
	 * The number of structural features of the '<em>Annotation</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ANNOTATION_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 4;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.LiteralImpl <em>Literal</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.LiteralImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getLiteral()
	 * @generated
	 */
	int LITERAL = 9;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Lexical Form</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__LEXICAL_FORM = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Datatype</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__DATATYPE = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Language</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL__LANGUAGE = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The number of structural features of the '<em>Literal</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int LITERAL_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 3;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.FacetRestrictionImpl <em>Facet Restriction</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.FacetRestrictionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getFacetRestriction()
	 * @generated
	 */
	int FACET_RESTRICTION = 10;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Facet</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__FACET = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Value</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION__VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Facet Restriction</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FACET_RESTRICTION_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AtomicClassImpl <em>Atomic Class</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AtomicClassImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAtomicClass()
	 * @generated
	 */
	int ATOMIC_CLASS = 11;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__NAME = CLASS__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__VISIBILITY = CLASS__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__CLIENT_DEPENDENCY = CLASS__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__CONSTRAINT = CLASS__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__IMPORTER = CLASS__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__NAMESPACE = CLASS__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__TAGGED_VALUE = CLASS__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS__URI = CLASS__URI;

	/**
	 * The number of structural features of the '<em>Atomic Class</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATOMIC_CLASS_FEATURE_COUNT = CLASS_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.RestrictionImpl <em>Restriction</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.RestrictionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getRestriction()
	 * @generated
	 */
	int RESTRICTION = 12;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__NAME = CLASS__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__VISIBILITY = CLASS__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__CLIENT_DEPENDENCY = CLASS__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__CONSTRAINT = CLASS__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__IMPORTER = CLASS__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__NAMESPACE = CLASS__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__TAGGED_VALUE = CLASS__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__URI = CLASS__URI;

	/**
	 * The feature id for the '<em><b>On Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION__ON_PROPERTY = CLASS_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Restriction</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RESTRICTION_FEATURE_COUNT = CLASS_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.SomeValuesFromImpl <em>Some Values From</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.SomeValuesFromImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getSomeValuesFrom()
	 * @generated
	 */
	int SOME_VALUES_FROM = 13;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__NAME = RESTRICTION__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__VISIBILITY = RESTRICTION__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__CLIENT_DEPENDENCY = RESTRICTION__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__CONSTRAINT = RESTRICTION__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__IMPORTER = RESTRICTION__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__NAMESPACE = RESTRICTION__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__TAGGED_VALUE = RESTRICTION__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__URI = RESTRICTION__URI;

	/**
	 * The feature id for the '<em><b>On Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__ON_PROPERTY = RESTRICTION__ON_PROPERTY;

	/**
	 * The feature id for the '<em><b>Some Values From</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM__SOME_VALUES_FROM = RESTRICTION_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Some Values From</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int SOME_VALUES_FROM_FEATURE_COUNT = RESTRICTION_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AllValuesFromImpl <em>All Values From</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AllValuesFromImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAllValuesFrom()
	 * @generated
	 */
	int ALL_VALUES_FROM = 14;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__NAME = RESTRICTION__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__VISIBILITY = RESTRICTION__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__CLIENT_DEPENDENCY = RESTRICTION__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__CONSTRAINT = RESTRICTION__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__IMPORTER = RESTRICTION__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__NAMESPACE = RESTRICTION__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__TAGGED_VALUE = RESTRICTION__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__URI = RESTRICTION__URI;

	/**
	 * The feature id for the '<em><b>On Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__ON_PROPERTY = RESTRICTION__ON_PROPERTY;

	/**
	 * The feature id for the '<em><b>All Values From</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM__ALL_VALUES_FROM = RESTRICTION_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>All Values From</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ALL_VALUES_FROM_FEATURE_COUNT = RESTRICTION_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl <em>Cardinality Restriction</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getCardinalityRestriction()
	 * @generated
	 */
	int CARDINALITY_RESTRICTION = 15;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__NAME = RESTRICTION__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__VISIBILITY = RESTRICTION__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__CLIENT_DEPENDENCY = RESTRICTION__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__CONSTRAINT = RESTRICTION__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__IMPORTER = RESTRICTION__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__NAMESPACE = RESTRICTION__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__TAGGED_VALUE = RESTRICTION__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__URI = RESTRICTION__URI;

	/**
	 * The feature id for the '<em><b>On Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__ON_PROPERTY = RESTRICTION__ON_PROPERTY;

	/**
	 * The feature id for the '<em><b>Kind</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__KIND = RESTRICTION_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Cardinality</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__CARDINALITY = RESTRICTION_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>On Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION__ON_CLASS = RESTRICTION_FEATURE_COUNT + 2;

	/**
	 * The number of structural features of the '<em>Cardinality Restriction</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CARDINALITY_RESTRICTION_FEATURE_COUNT = RESTRICTION_FEATURE_COUNT + 3;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.BooleanCombinationImpl <em>Boolean Combination</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.BooleanCombinationImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getBooleanCombination()
	 * @generated
	 */
	int BOOLEAN_COMBINATION = 16;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__NAME = CLASS__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__VISIBILITY = CLASS__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__CLIENT_DEPENDENCY = CLASS__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__CONSTRAINT = CLASS__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__IMPORTER = CLASS__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__NAMESPACE = CLASS__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__TAGGED_VALUE = CLASS__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION__URI = CLASS__URI;

	/**
	 * The number of structural features of the '<em>Boolean Combination</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int BOOLEAN_COMBINATION_FEATURE_COUNT = CLASS_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.IntersectionImpl <em>Intersection</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.IntersectionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getIntersection()
	 * @generated
	 */
	int INTERSECTION = 17;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__NAME = BOOLEAN_COMBINATION__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__VISIBILITY = BOOLEAN_COMBINATION__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__CLIENT_DEPENDENCY = BOOLEAN_COMBINATION__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__CONSTRAINT = BOOLEAN_COMBINATION__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__IMPORTER = BOOLEAN_COMBINATION__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__NAMESPACE = BOOLEAN_COMBINATION__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__TAGGED_VALUE = BOOLEAN_COMBINATION__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__URI = BOOLEAN_COMBINATION__URI;

	/**
	 * The feature id for the '<em><b>Operand</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION__OPERAND = BOOLEAN_COMBINATION_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Intersection</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int INTERSECTION_FEATURE_COUNT = BOOLEAN_COMBINATION_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.UnionImpl <em>Union</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.UnionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getUnion()
	 * @generated
	 */
	int UNION = 18;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__NAME = BOOLEAN_COMBINATION__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__VISIBILITY = BOOLEAN_COMBINATION__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__CLIENT_DEPENDENCY = BOOLEAN_COMBINATION__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__CONSTRAINT = BOOLEAN_COMBINATION__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__IMPORTER = BOOLEAN_COMBINATION__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__NAMESPACE = BOOLEAN_COMBINATION__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__TAGGED_VALUE = BOOLEAN_COMBINATION__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__URI = BOOLEAN_COMBINATION__URI;

	/**
	 * The feature id for the '<em><b>Operand</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION__OPERAND = BOOLEAN_COMBINATION_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Union</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int UNION_FEATURE_COUNT = BOOLEAN_COMBINATION_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ComplementImpl <em>Complement</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.ComplementImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getComplement()
	 * @generated
	 */
	int COMPLEMENT = 19;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__NAME = BOOLEAN_COMBINATION__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__VISIBILITY = BOOLEAN_COMBINATION__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__CLIENT_DEPENDENCY = BOOLEAN_COMBINATION__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__CONSTRAINT = BOOLEAN_COMBINATION__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__IMPORTER = BOOLEAN_COMBINATION__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__NAMESPACE = BOOLEAN_COMBINATION__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__TAGGED_VALUE = BOOLEAN_COMBINATION__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__URI = BOOLEAN_COMBINATION__URI;

	/**
	 * The feature id for the '<em><b>Operand</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT__OPERAND = BOOLEAN_COMBINATION_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Complement</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPLEMENT_FEATURE_COUNT = BOOLEAN_COMBINATION_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.EnumeratedClassImpl <em>Enumerated Class</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.EnumeratedClassImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getEnumeratedClass()
	 * @generated
	 */
	int ENUMERATED_CLASS = 20;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__NAME = CLASS__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__VISIBILITY = CLASS__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__CLIENT_DEPENDENCY = CLASS__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__CONSTRAINT = CLASS__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__IMPORTER = CLASS__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__NAMESPACE = CLASS__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__TAGGED_VALUE = CLASS__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__URI = CLASS__URI;

	/**
	 * The feature id for the '<em><b>One Of</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS__ONE_OF = CLASS_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Enumerated Class</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENUMERATED_CLASS_FEATURE_COUNT = CLASS_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl <em>Object Property</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getObjectProperty()
	 * @generated
	 */
	int OBJECT_PROPERTY = 21;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__NAME = PROPERTY__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__VISIBILITY = PROPERTY__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__CLIENT_DEPENDENCY = PROPERTY__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__CONSTRAINT = PROPERTY__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__IMPORTER = PROPERTY__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__NAMESPACE = PROPERTY__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__TAGGED_VALUE = PROPERTY__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__URI = PROPERTY__URI;

	/**
	 * The feature id for the '<em><b>Functional</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__FUNCTIONAL = PROPERTY__FUNCTIONAL;

	/**
	 * The feature id for the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__DEPRECATED = PROPERTY__DEPRECATED;

	/**
	 * The feature id for the '<em><b>Transitive</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__TRANSITIVE = PROPERTY_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Symmetric</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__SYMMETRIC = PROPERTY_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Inverse Functional</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY__INVERSE_FUNCTIONAL = PROPERTY_FEATURE_COUNT + 2;

	/**
	 * The number of structural features of the '<em>Object Property</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OBJECT_PROPERTY_FEATURE_COUNT = PROPERTY_FEATURE_COUNT + 3;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataTypePropertyImpl <em>Data Type Property</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataTypePropertyImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDataTypeProperty()
	 * @generated
	 */
	int DATA_TYPE_PROPERTY = 22;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__NAME = PROPERTY__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__VISIBILITY = PROPERTY__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__CLIENT_DEPENDENCY = PROPERTY__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__CONSTRAINT = PROPERTY__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__IMPORTER = PROPERTY__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__NAMESPACE = PROPERTY__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__TAGGED_VALUE = PROPERTY__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__URI = PROPERTY__URI;

	/**
	 * The feature id for the '<em><b>Functional</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__FUNCTIONAL = PROPERTY__FUNCTIONAL;

	/**
	 * The feature id for the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY__DEPRECATED = PROPERTY__DEPRECATED;

	/**
	 * The number of structural features of the '<em>Data Type Property</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_TYPE_PROPERTY_FEATURE_COUNT = PROPERTY_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeImpl <em>Datatype</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDatatype()
	 * @generated
	 */
	int DATATYPE = 23;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__NAME = DATA_RANGE__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__VISIBILITY = DATA_RANGE__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__CLIENT_DEPENDENCY = DATA_RANGE__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__CONSTRAINT = DATA_RANGE__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__IMPORTER = DATA_RANGE__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__NAMESPACE = DATA_RANGE__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__TAGGED_VALUE = DATA_RANGE__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE__URI = DATA_RANGE__URI;

	/**
	 * The number of structural features of the '<em>Datatype</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_FEATURE_COUNT = DATA_RANGE_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeRestrictionImpl <em>Datatype Restriction</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeRestrictionImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDatatypeRestriction()
	 * @generated
	 */
	int DATATYPE_RESTRICTION = 24;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__NAME = DATA_RANGE__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__VISIBILITY = DATA_RANGE__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__CLIENT_DEPENDENCY = DATA_RANGE__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__CONSTRAINT = DATA_RANGE__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__IMPORTER = DATA_RANGE__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__NAMESPACE = DATA_RANGE__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__TAGGED_VALUE = DATA_RANGE__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__URI = DATA_RANGE__URI;

	/**
	 * The feature id for the '<em><b>On Datatype</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__ON_DATATYPE = DATA_RANGE_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Facet</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION__FACET = DATA_RANGE_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Datatype Restriction</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATATYPE_RESTRICTION_FEATURE_COUNT = DATA_RANGE_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataOneOfImpl <em>Data One Of</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataOneOfImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDataOneOf()
	 * @generated
	 */
	int DATA_ONE_OF = 25;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__NAME = DATA_RANGE__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__VISIBILITY = DATA_RANGE__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__CLIENT_DEPENDENCY = DATA_RANGE__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__CONSTRAINT = DATA_RANGE__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__IMPORTER = DATA_RANGE__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__NAMESPACE = DATA_RANGE__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__TAGGED_VALUE = DATA_RANGE__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__URI = DATA_RANGE__URI;

	/**
	 * The feature id for the '<em><b>Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF__VALUE = DATA_RANGE_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Data One Of</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DATA_ONE_OF_FEATURE_COUNT = DATA_RANGE_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind <em>Cardinality Kind</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getCardinalityKind()
	 * @generated
	 */
	int CARDINALITY_KIND = 26;


	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.KnowledgeElement <em>Knowledge Element</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Knowledge Element</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.KnowledgeElement
	 * @generated
	 */
	EClass getKnowledgeElement();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology <em>Ontology</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Ontology</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Ontology
	 * @generated
	 */
	EClass getOntology();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getUri <em>Uri</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Uri</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getUri()
	 * @see #getOntology()
	 * @generated
	 */
	EAttribute getOntology_Uri();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getVersionInfo <em>Version Info</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Version Info</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getVersionInfo()
	 * @see #getOntology()
	 * @generated
	 */
	EAttribute getOntology_VersionInfo();

	/**
	 * Returns the meta object for the containment reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getElement <em>Element</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Element</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getElement()
	 * @see #getOntology()
	 * @generated
	 */
	EReference getOntology_Element();

	/**
	 * Returns the meta object for the containment reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getAnnotation <em>Annotation</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Annotation</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getAnnotation()
	 * @see #getOntology()
	 * @generated
	 */
	EReference getOntology_Annotation();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement <em>Element</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Element</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement
	 * @generated
	 */
	EClass getOntologyElement();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement#getUri <em>Uri</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Uri</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement#getUri()
	 * @see #getOntologyElement()
	 * @generated
	 */
	EAttribute getOntologyElement_Uri();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Class <em>Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Class
	 * @generated
	 */
	EClass getClass_();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Property <em>Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Property
	 * @generated
	 */
	EClass getProperty();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Property#getFunctional <em>Functional</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Functional</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Property#getFunctional()
	 * @see #getProperty()
	 * @generated
	 */
	EAttribute getProperty_Functional();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Property#getDeprecated <em>Deprecated</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Deprecated</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Property#getDeprecated()
	 * @see #getProperty()
	 * @generated
	 */
	EAttribute getProperty_Deprecated();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DataRange <em>Data Range</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Data Range</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DataRange
	 * @generated
	 */
	EClass getDataRange();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Individual <em>Individual</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Individual</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Individual
	 * @generated
	 */
	EClass getIndividual();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.AnnotationProperty <em>Annotation Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Annotation Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.AnnotationProperty
	 * @generated
	 */
	EClass getAnnotationProperty();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation <em>Annotation</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Annotation</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Annotation
	 * @generated
	 */
	EClass getAnnotation();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getSubject <em>Subject</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Subject</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getSubject()
	 * @see #getAnnotation()
	 * @generated
	 */
	EReference getAnnotation_Subject();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getProperty <em>Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getProperty()
	 * @see #getAnnotation()
	 * @generated
	 */
	EReference getAnnotation_Property();

	/**
	 * Returns the meta object for the containment reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference '<em>Value</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValue()
	 * @see #getAnnotation()
	 * @generated
	 */
	EReference getAnnotation_Value();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValueUri <em>Value Uri</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Value Uri</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValueUri()
	 * @see #getAnnotation()
	 * @generated
	 */
	EAttribute getAnnotation_ValueUri();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Literal <em>Literal</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Literal</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Literal
	 * @generated
	 */
	EClass getLiteral();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Literal#getLexicalForm <em>Lexical Form</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Lexical Form</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Literal#getLexicalForm()
	 * @see #getLiteral()
	 * @generated
	 */
	EAttribute getLiteral_LexicalForm();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Literal#getDatatype <em>Datatype</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Datatype</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Literal#getDatatype()
	 * @see #getLiteral()
	 * @generated
	 */
	EReference getLiteral_Datatype();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Literal#getLanguage <em>Language</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Language</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Literal#getLanguage()
	 * @see #getLiteral()
	 * @generated
	 */
	EAttribute getLiteral_Language();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction <em>Facet Restriction</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Facet Restriction</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction
	 * @generated
	 */
	EClass getFacetRestriction();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction#getFacet <em>Facet</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Facet</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction#getFacet()
	 * @see #getFacetRestriction()
	 * @generated
	 */
	EAttribute getFacetRestriction_Facet();

	/**
	 * Returns the meta object for the containment reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference '<em>Value</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction#getValue()
	 * @see #getFacetRestriction()
	 * @generated
	 */
	EReference getFacetRestriction_Value();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.AtomicClass <em>Atomic Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Atomic Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.AtomicClass
	 * @generated
	 */
	EClass getAtomicClass();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Restriction <em>Restriction</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Restriction</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Restriction
	 * @generated
	 */
	EClass getRestriction();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Restriction#getOnProperty <em>On Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>On Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Restriction#getOnProperty()
	 * @see #getRestriction()
	 * @generated
	 */
	EReference getRestriction_OnProperty();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom <em>Some Values From</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Some Values From</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom
	 * @generated
	 */
	EClass getSomeValuesFrom();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom#getSomeValuesFrom <em>Some Values From</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Some Values From</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom#getSomeValuesFrom()
	 * @see #getSomeValuesFrom()
	 * @generated
	 */
	EReference getSomeValuesFrom_SomeValuesFrom();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom <em>All Values From</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>All Values From</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom
	 * @generated
	 */
	EClass getAllValuesFrom();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom#getAllValuesFrom <em>All Values From</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>All Values From</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom#getAllValuesFrom()
	 * @see #getAllValuesFrom()
	 * @generated
	 */
	EReference getAllValuesFrom_AllValuesFrom();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction <em>Cardinality Restriction</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Cardinality Restriction</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction
	 * @generated
	 */
	EClass getCardinalityRestriction();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getKind <em>Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Kind</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getKind()
	 * @see #getCardinalityRestriction()
	 * @generated
	 */
	EAttribute getCardinalityRestriction_Kind();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getCardinality <em>Cardinality</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Cardinality</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getCardinality()
	 * @see #getCardinalityRestriction()
	 * @generated
	 */
	EAttribute getCardinalityRestriction_Cardinality();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getOnClass <em>On Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>On Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getOnClass()
	 * @see #getCardinalityRestriction()
	 * @generated
	 */
	EReference getCardinalityRestriction_OnClass();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.BooleanCombination <em>Boolean Combination</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Boolean Combination</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.BooleanCombination
	 * @generated
	 */
	EClass getBooleanCombination();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Intersection <em>Intersection</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Intersection</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Intersection
	 * @generated
	 */
	EClass getIntersection();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Intersection#getOperand <em>Operand</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Operand</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Intersection#getOperand()
	 * @see #getIntersection()
	 * @generated
	 */
	EReference getIntersection_Operand();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Union <em>Union</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Union</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Union
	 * @generated
	 */
	EClass getUnion();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Union#getOperand <em>Operand</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Operand</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Union#getOperand()
	 * @see #getUnion()
	 * @generated
	 */
	EReference getUnion_Operand();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Complement <em>Complement</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Complement</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Complement
	 * @generated
	 */
	EClass getComplement();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Complement#getOperand <em>Operand</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Operand</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Complement#getOperand()
	 * @see #getComplement()
	 * @generated
	 */
	EReference getComplement_Operand();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass <em>Enumerated Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Enumerated Class</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass
	 * @generated
	 */
	EClass getEnumeratedClass();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass#getOneOf <em>One Of</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>One Of</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass#getOneOf()
	 * @see #getEnumeratedClass()
	 * @generated
	 */
	EReference getEnumeratedClass_OneOf();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty <em>Object Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Object Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty
	 * @generated
	 */
	EClass getObjectProperty();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getTransitive <em>Transitive</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Transitive</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getTransitive()
	 * @see #getObjectProperty()
	 * @generated
	 */
	EAttribute getObjectProperty_Transitive();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getSymmetric <em>Symmetric</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Symmetric</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getSymmetric()
	 * @see #getObjectProperty()
	 * @generated
	 */
	EAttribute getObjectProperty_Symmetric();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getInverseFunctional <em>Inverse Functional</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Inverse Functional</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getInverseFunctional()
	 * @see #getObjectProperty()
	 * @generated
	 */
	EAttribute getObjectProperty_InverseFunctional();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DataTypeProperty <em>Data Type Property</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Data Type Property</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DataTypeProperty
	 * @generated
	 */
	EClass getDataTypeProperty();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Datatype <em>Datatype</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Datatype</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.Datatype
	 * @generated
	 */
	EClass getDatatype();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction <em>Datatype Restriction</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Datatype Restriction</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction
	 * @generated
	 */
	EClass getDatatypeRestriction();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getOnDatatype <em>On Datatype</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>On Datatype</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getOnDatatype()
	 * @see #getDatatypeRestriction()
	 * @generated
	 */
	EReference getDatatypeRestriction_OnDatatype();

	/**
	 * Returns the meta object for the containment reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getFacet <em>Facet</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Facet</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getFacet()
	 * @see #getDatatypeRestriction()
	 * @generated
	 */
	EReference getDatatypeRestriction_Facet();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DataOneOf <em>Data One Of</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Data One Of</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DataOneOf
	 * @generated
	 */
	EClass getDataOneOf();

	/**
	 * Returns the meta object for the containment reference list '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DataOneOf#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Value</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.DataOneOf#getValue()
	 * @see #getDataOneOf()
	 * @generated
	 */
	EReference getDataOneOf_Value();

	/**
	 * Returns the meta object for enum '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind <em>Cardinality Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Cardinality Kind</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind
	 * @generated
	 */
	EEnum getCardinalityKind();

	/**
	 * Returns the factory that creates the instances of the model.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the factory that creates the instances of the model.
	 * @generated
	 */
	OntologyFactory getOntologyFactory();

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
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.KnowledgeElementImpl <em>Knowledge Element</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.KnowledgeElementImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getKnowledgeElement()
		 * @generated
		 */
		EClass KNOWLEDGE_ELEMENT = eINSTANCE.getKnowledgeElement();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyImpl <em>Ontology</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getOntology()
		 * @generated
		 */
		EClass ONTOLOGY = eINSTANCE.getOntology();

		/**
		 * The meta object literal for the '<em><b>Uri</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ONTOLOGY__URI = eINSTANCE.getOntology_Uri();

		/**
		 * The meta object literal for the '<em><b>Version Info</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ONTOLOGY__VERSION_INFO = eINSTANCE.getOntology_VersionInfo();

		/**
		 * The meta object literal for the '<em><b>Element</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ONTOLOGY__ELEMENT = eINSTANCE.getOntology_Element();

		/**
		 * The meta object literal for the '<em><b>Annotation</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ONTOLOGY__ANNOTATION = eINSTANCE.getOntology_Annotation();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyElementImpl <em>Element</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyElementImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getOntologyElement()
		 * @generated
		 */
		EClass ONTOLOGY_ELEMENT = eINSTANCE.getOntologyElement();

		/**
		 * The meta object literal for the '<em><b>Uri</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ONTOLOGY_ELEMENT__URI = eINSTANCE.getOntologyElement_Uri();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ClassImpl <em>Class</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.ClassImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getClass_()
		 * @generated
		 */
		EClass CLASS = eINSTANCE.getClass_();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.PropertyImpl <em>Property</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.PropertyImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getProperty()
		 * @generated
		 */
		EClass PROPERTY = eINSTANCE.getProperty();

		/**
		 * The meta object literal for the '<em><b>Functional</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute PROPERTY__FUNCTIONAL = eINSTANCE.getProperty_Functional();

		/**
		 * The meta object literal for the '<em><b>Deprecated</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute PROPERTY__DEPRECATED = eINSTANCE.getProperty_Deprecated();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataRangeImpl <em>Data Range</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataRangeImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDataRange()
		 * @generated
		 */
		EClass DATA_RANGE = eINSTANCE.getDataRange();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.IndividualImpl <em>Individual</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.IndividualImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getIndividual()
		 * @generated
		 */
		EClass INDIVIDUAL = eINSTANCE.getIndividual();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationPropertyImpl <em>Annotation Property</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationPropertyImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAnnotationProperty()
		 * @generated
		 */
		EClass ANNOTATION_PROPERTY = eINSTANCE.getAnnotationProperty();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationImpl <em>Annotation</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AnnotationImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAnnotation()
		 * @generated
		 */
		EClass ANNOTATION = eINSTANCE.getAnnotation();

		/**
		 * The meta object literal for the '<em><b>Subject</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ANNOTATION__SUBJECT = eINSTANCE.getAnnotation_Subject();

		/**
		 * The meta object literal for the '<em><b>Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ANNOTATION__PROPERTY = eINSTANCE.getAnnotation_Property();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' containment reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ANNOTATION__VALUE = eINSTANCE.getAnnotation_Value();

		/**
		 * The meta object literal for the '<em><b>Value Uri</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ANNOTATION__VALUE_URI = eINSTANCE.getAnnotation_ValueUri();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.LiteralImpl <em>Literal</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.LiteralImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getLiteral()
		 * @generated
		 */
		EClass LITERAL = eINSTANCE.getLiteral();

		/**
		 * The meta object literal for the '<em><b>Lexical Form</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute LITERAL__LEXICAL_FORM = eINSTANCE.getLiteral_LexicalForm();

		/**
		 * The meta object literal for the '<em><b>Datatype</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference LITERAL__DATATYPE = eINSTANCE.getLiteral_Datatype();

		/**
		 * The meta object literal for the '<em><b>Language</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute LITERAL__LANGUAGE = eINSTANCE.getLiteral_Language();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.FacetRestrictionImpl <em>Facet Restriction</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.FacetRestrictionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getFacetRestriction()
		 * @generated
		 */
		EClass FACET_RESTRICTION = eINSTANCE.getFacetRestriction();

		/**
		 * The meta object literal for the '<em><b>Facet</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FACET_RESTRICTION__FACET = eINSTANCE.getFacetRestriction_Facet();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' containment reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference FACET_RESTRICTION__VALUE = eINSTANCE.getFacetRestriction_Value();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AtomicClassImpl <em>Atomic Class</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AtomicClassImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAtomicClass()
		 * @generated
		 */
		EClass ATOMIC_CLASS = eINSTANCE.getAtomicClass();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.RestrictionImpl <em>Restriction</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.RestrictionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getRestriction()
		 * @generated
		 */
		EClass RESTRICTION = eINSTANCE.getRestriction();

		/**
		 * The meta object literal for the '<em><b>On Property</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference RESTRICTION__ON_PROPERTY = eINSTANCE.getRestriction_OnProperty();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.SomeValuesFromImpl <em>Some Values From</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.SomeValuesFromImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getSomeValuesFrom()
		 * @generated
		 */
		EClass SOME_VALUES_FROM = eINSTANCE.getSomeValuesFrom();

		/**
		 * The meta object literal for the '<em><b>Some Values From</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference SOME_VALUES_FROM__SOME_VALUES_FROM = eINSTANCE.getSomeValuesFrom_SomeValuesFrom();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AllValuesFromImpl <em>All Values From</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.AllValuesFromImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getAllValuesFrom()
		 * @generated
		 */
		EClass ALL_VALUES_FROM = eINSTANCE.getAllValuesFrom();

		/**
		 * The meta object literal for the '<em><b>All Values From</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ALL_VALUES_FROM__ALL_VALUES_FROM = eINSTANCE.getAllValuesFrom_AllValuesFrom();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl <em>Cardinality Restriction</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getCardinalityRestriction()
		 * @generated
		 */
		EClass CARDINALITY_RESTRICTION = eINSTANCE.getCardinalityRestriction();

		/**
		 * The meta object literal for the '<em><b>Kind</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CARDINALITY_RESTRICTION__KIND = eINSTANCE.getCardinalityRestriction_Kind();

		/**
		 * The meta object literal for the '<em><b>Cardinality</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CARDINALITY_RESTRICTION__CARDINALITY = eINSTANCE.getCardinalityRestriction_Cardinality();

		/**
		 * The meta object literal for the '<em><b>On Class</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CARDINALITY_RESTRICTION__ON_CLASS = eINSTANCE.getCardinalityRestriction_OnClass();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.BooleanCombinationImpl <em>Boolean Combination</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.BooleanCombinationImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getBooleanCombination()
		 * @generated
		 */
		EClass BOOLEAN_COMBINATION = eINSTANCE.getBooleanCombination();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.IntersectionImpl <em>Intersection</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.IntersectionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getIntersection()
		 * @generated
		 */
		EClass INTERSECTION = eINSTANCE.getIntersection();

		/**
		 * The meta object literal for the '<em><b>Operand</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference INTERSECTION__OPERAND = eINSTANCE.getIntersection_Operand();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.UnionImpl <em>Union</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.UnionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getUnion()
		 * @generated
		 */
		EClass UNION = eINSTANCE.getUnion();

		/**
		 * The meta object literal for the '<em><b>Operand</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference UNION__OPERAND = eINSTANCE.getUnion_Operand();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ComplementImpl <em>Complement</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.ComplementImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getComplement()
		 * @generated
		 */
		EClass COMPLEMENT = eINSTANCE.getComplement();

		/**
		 * The meta object literal for the '<em><b>Operand</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPLEMENT__OPERAND = eINSTANCE.getComplement_Operand();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.EnumeratedClassImpl <em>Enumerated Class</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.EnumeratedClassImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getEnumeratedClass()
		 * @generated
		 */
		EClass ENUMERATED_CLASS = eINSTANCE.getEnumeratedClass();

		/**
		 * The meta object literal for the '<em><b>One Of</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ENUMERATED_CLASS__ONE_OF = eINSTANCE.getEnumeratedClass_OneOf();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl <em>Object Property</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getObjectProperty()
		 * @generated
		 */
		EClass OBJECT_PROPERTY = eINSTANCE.getObjectProperty();

		/**
		 * The meta object literal for the '<em><b>Transitive</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OBJECT_PROPERTY__TRANSITIVE = eINSTANCE.getObjectProperty_Transitive();

		/**
		 * The meta object literal for the '<em><b>Symmetric</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OBJECT_PROPERTY__SYMMETRIC = eINSTANCE.getObjectProperty_Symmetric();

		/**
		 * The meta object literal for the '<em><b>Inverse Functional</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OBJECT_PROPERTY__INVERSE_FUNCTIONAL = eINSTANCE.getObjectProperty_InverseFunctional();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataTypePropertyImpl <em>Data Type Property</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataTypePropertyImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDataTypeProperty()
		 * @generated
		 */
		EClass DATA_TYPE_PROPERTY = eINSTANCE.getDataTypeProperty();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeImpl <em>Datatype</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDatatype()
		 * @generated
		 */
		EClass DATATYPE = eINSTANCE.getDatatype();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeRestrictionImpl <em>Datatype Restriction</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeRestrictionImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDatatypeRestriction()
		 * @generated
		 */
		EClass DATATYPE_RESTRICTION = eINSTANCE.getDatatypeRestriction();

		/**
		 * The meta object literal for the '<em><b>On Datatype</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DATATYPE_RESTRICTION__ON_DATATYPE = eINSTANCE.getDatatypeRestriction_OnDatatype();

		/**
		 * The meta object literal for the '<em><b>Facet</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DATATYPE_RESTRICTION__FACET = eINSTANCE.getDatatypeRestriction_Facet();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataOneOfImpl <em>Data One Of</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.DataOneOfImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getDataOneOf()
		 * @generated
		 */
		EClass DATA_ONE_OF = eINSTANCE.getDataOneOf();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference DATA_ONE_OF__VALUE = eINSTANCE.getDataOneOf_Value();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind <em>Cardinality Kind</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind
		 * @see mg.univfianar.these.cwmk.knowledge.Ontology.impl.OntologyPackageImpl#getCardinalityKind()
		 * @generated
		 */
		EEnum CARDINALITY_KIND = eINSTANCE.getCardinalityKind();

	}

} //OntologyPackage
