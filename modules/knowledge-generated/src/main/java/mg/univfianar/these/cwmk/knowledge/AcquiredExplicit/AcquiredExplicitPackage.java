/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit;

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
 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitFactory
 * @model kind="package"
 * @generated
 */
public interface AcquiredExplicitPackage extends EPackage {
	/**
	 * The package name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNAME = "AcquiredExplicit";

	/**
	 * The package namespace URI.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_URI = "http://www.univ-fianarantsoa.mg/these/cwmk/AcquiredExplicit";

	/**
	 * The package namespace name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_PREFIX = "acquiredExplicit";

	/**
	 * The singleton instance of the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	AcquiredExplicitPackage eINSTANCE = mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl.init();

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.KnowledgeUnitImpl <em>Knowledge Unit</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.KnowledgeUnitImpl
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getKnowledgeUnit()
	 * @generated
	 */
	int KNOWLEDGE_UNIT = 0;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Kind</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__KIND = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Content</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT__CONTENT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Knowledge Unit</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int KNOWLEDGE_UNIT_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ExplicitKnowledgeImpl <em>Explicit Knowledge</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ExplicitKnowledgeImpl
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getExplicitKnowledge()
	 * @generated
	 */
	int EXPLICIT_KNOWLEDGE = 1;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__NAME = KNOWLEDGE_UNIT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__VISIBILITY = KNOWLEDGE_UNIT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__CLIENT_DEPENDENCY = KNOWLEDGE_UNIT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__CONSTRAINT = KNOWLEDGE_UNIT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__IMPORTER = KNOWLEDGE_UNIT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__NAMESPACE = KNOWLEDGE_UNIT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__TAGGED_VALUE = KNOWLEDGE_UNIT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Kind</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__KIND = KNOWLEDGE_UNIT__KIND;

	/**
	 * The feature id for the '<em><b>Content</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__CONTENT = KNOWLEDGE_UNIT__CONTENT;

	/**
	 * The feature id for the '<em><b>Author</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__AUTHOR = KNOWLEDGE_UNIT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Source</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE__SOURCE = KNOWLEDGE_UNIT_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Explicit Knowledge</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int EXPLICIT_KNOWLEDGE_FEATURE_COUNT = KNOWLEDGE_UNIT_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl <em>Acquired Knowledge</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getAcquiredKnowledge()
	 * @generated
	 */
	int ACQUIRED_KNOWLEDGE = 2;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__NAME = KNOWLEDGE_UNIT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__VISIBILITY = KNOWLEDGE_UNIT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__CLIENT_DEPENDENCY = KNOWLEDGE_UNIT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__CONSTRAINT = KNOWLEDGE_UNIT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__IMPORTER = KNOWLEDGE_UNIT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__NAMESPACE = KNOWLEDGE_UNIT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__TAGGED_VALUE = KNOWLEDGE_UNIT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Kind</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__KIND = KNOWLEDGE_UNIT__KIND;

	/**
	 * The feature id for the '<em><b>Content</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__CONTENT = KNOWLEDGE_UNIT__CONTENT;

	/**
	 * The feature id for the '<em><b>Confidence</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__CONFIDENCE = KNOWLEDGE_UNIT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Support</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__SUPPORT = KNOWLEDGE_UNIT_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Status</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__STATUS = KNOWLEDGE_UNIT_FEATURE_COUNT + 2;

	/**
	 * The feature id for the '<em><b>Provenance</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE__PROVENANCE = KNOWLEDGE_UNIT_FEATURE_COUNT + 3;

	/**
	 * The number of structural features of the '<em>Acquired Knowledge</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ACQUIRED_KNOWLEDGE_FEATURE_COUNT = KNOWLEDGE_UNIT_FEATURE_COUNT + 4;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl <em>Provenance</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getProvenance()
	 * @generated
	 */
	int PROVENANCE = 3;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Cycle</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__CYCLE = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Timestamp</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__TIMESTAMP = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Strategy</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__STRATEGY = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The feature id for the '<em><b>Data</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE__DATA = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 3;

	/**
	 * The number of structural features of the '<em>Provenance</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int PROVENANCE_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 4;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind <em>Knowledge Kind</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getKnowledgeKind()
	 * @generated
	 */
	int KNOWLEDGE_KIND = 4;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus <em>Knowledge Status</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getKnowledgeStatus()
	 * @generated
	 */
	int KNOWLEDGE_STATUS = 5;


	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit <em>Knowledge Unit</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Knowledge Unit</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit
	 * @generated
	 */
	EClass getKnowledgeUnit();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getKind <em>Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Kind</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getKind()
	 * @see #getKnowledgeUnit()
	 * @generated
	 */
	EAttribute getKnowledgeUnit_Kind();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getContent <em>Content</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Content</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getContent()
	 * @see #getKnowledgeUnit()
	 * @generated
	 */
	EReference getKnowledgeUnit_Content();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge <em>Explicit Knowledge</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Explicit Knowledge</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge
	 * @generated
	 */
	EClass getExplicitKnowledge();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getAuthor <em>Author</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Author</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getAuthor()
	 * @see #getExplicitKnowledge()
	 * @generated
	 */
	EAttribute getExplicitKnowledge_Author();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getSource <em>Source</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Source</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getSource()
	 * @see #getExplicitKnowledge()
	 * @generated
	 */
	EAttribute getExplicitKnowledge_Source();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge <em>Acquired Knowledge</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Acquired Knowledge</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge
	 * @generated
	 */
	EClass getAcquiredKnowledge();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getConfidence <em>Confidence</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Confidence</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getConfidence()
	 * @see #getAcquiredKnowledge()
	 * @generated
	 */
	EAttribute getAcquiredKnowledge_Confidence();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getSupport <em>Support</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Support</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getSupport()
	 * @see #getAcquiredKnowledge()
	 * @generated
	 */
	EAttribute getAcquiredKnowledge_Support();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getStatus <em>Status</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Status</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getStatus()
	 * @see #getAcquiredKnowledge()
	 * @generated
	 */
	EAttribute getAcquiredKnowledge_Status();

	/**
	 * Returns the meta object for the containment reference '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getProvenance <em>Provenance</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference '<em>Provenance</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getProvenance()
	 * @see #getAcquiredKnowledge()
	 * @generated
	 */
	EReference getAcquiredKnowledge_Provenance();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance <em>Provenance</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Provenance</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance
	 * @generated
	 */
	EClass getProvenance();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getCycle <em>Cycle</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Cycle</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getCycle()
	 * @see #getProvenance()
	 * @generated
	 */
	EAttribute getProvenance_Cycle();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getTimestamp <em>Timestamp</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Timestamp</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getTimestamp()
	 * @see #getProvenance()
	 * @generated
	 */
	EAttribute getProvenance_Timestamp();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getStrategy <em>Strategy</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Strategy</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getStrategy()
	 * @see #getProvenance()
	 * @generated
	 */
	EReference getProvenance_Strategy();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getData <em>Data</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Data</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance#getData()
	 * @see #getProvenance()
	 * @generated
	 */
	EReference getProvenance_Data();

	/**
	 * Returns the meta object for enum '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind <em>Knowledge Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Knowledge Kind</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind
	 * @generated
	 */
	EEnum getKnowledgeKind();

	/**
	 * Returns the meta object for enum '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus <em>Knowledge Status</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Knowledge Status</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus
	 * @generated
	 */
	EEnum getKnowledgeStatus();

	/**
	 * Returns the factory that creates the instances of the model.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the factory that creates the instances of the model.
	 * @generated
	 */
	AcquiredExplicitFactory getAcquiredExplicitFactory();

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
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.KnowledgeUnitImpl <em>Knowledge Unit</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.KnowledgeUnitImpl
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getKnowledgeUnit()
		 * @generated
		 */
		EClass KNOWLEDGE_UNIT = eINSTANCE.getKnowledgeUnit();

		/**
		 * The meta object literal for the '<em><b>Kind</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute KNOWLEDGE_UNIT__KIND = eINSTANCE.getKnowledgeUnit_Kind();

		/**
		 * The meta object literal for the '<em><b>Content</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference KNOWLEDGE_UNIT__CONTENT = eINSTANCE.getKnowledgeUnit_Content();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ExplicitKnowledgeImpl <em>Explicit Knowledge</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ExplicitKnowledgeImpl
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getExplicitKnowledge()
		 * @generated
		 */
		EClass EXPLICIT_KNOWLEDGE = eINSTANCE.getExplicitKnowledge();

		/**
		 * The meta object literal for the '<em><b>Author</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute EXPLICIT_KNOWLEDGE__AUTHOR = eINSTANCE.getExplicitKnowledge_Author();

		/**
		 * The meta object literal for the '<em><b>Source</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute EXPLICIT_KNOWLEDGE__SOURCE = eINSTANCE.getExplicitKnowledge_Source();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl <em>Acquired Knowledge</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getAcquiredKnowledge()
		 * @generated
		 */
		EClass ACQUIRED_KNOWLEDGE = eINSTANCE.getAcquiredKnowledge();

		/**
		 * The meta object literal for the '<em><b>Confidence</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ACQUIRED_KNOWLEDGE__CONFIDENCE = eINSTANCE.getAcquiredKnowledge_Confidence();

		/**
		 * The meta object literal for the '<em><b>Support</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ACQUIRED_KNOWLEDGE__SUPPORT = eINSTANCE.getAcquiredKnowledge_Support();

		/**
		 * The meta object literal for the '<em><b>Status</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ACQUIRED_KNOWLEDGE__STATUS = eINSTANCE.getAcquiredKnowledge_Status();

		/**
		 * The meta object literal for the '<em><b>Provenance</b></em>' containment reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ACQUIRED_KNOWLEDGE__PROVENANCE = eINSTANCE.getAcquiredKnowledge_Provenance();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl <em>Provenance</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getProvenance()
		 * @generated
		 */
		EClass PROVENANCE = eINSTANCE.getProvenance();

		/**
		 * The meta object literal for the '<em><b>Cycle</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute PROVENANCE__CYCLE = eINSTANCE.getProvenance_Cycle();

		/**
		 * The meta object literal for the '<em><b>Timestamp</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute PROVENANCE__TIMESTAMP = eINSTANCE.getProvenance_Timestamp();

		/**
		 * The meta object literal for the '<em><b>Strategy</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference PROVENANCE__STRATEGY = eINSTANCE.getProvenance_Strategy();

		/**
		 * The meta object literal for the '<em><b>Data</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference PROVENANCE__DATA = eINSTANCE.getProvenance_Data();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind <em>Knowledge Kind</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getKnowledgeKind()
		 * @generated
		 */
		EEnum KNOWLEDGE_KIND = eINSTANCE.getKnowledgeKind();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus <em>Knowledge Status</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus
		 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitPackageImpl#getKnowledgeStatus()
		 * @generated
		 */
		EEnum KNOWLEDGE_STATUS = eINSTANCE.getKnowledgeStatus();

	}

} //AcquiredExplicitPackage
