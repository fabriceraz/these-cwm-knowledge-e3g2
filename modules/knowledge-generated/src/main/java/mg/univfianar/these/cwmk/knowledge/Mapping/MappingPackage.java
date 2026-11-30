/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;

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
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingFactory
 * @model kind="package"
 * @generated
 */
public interface MappingPackage extends EPackage {
	/**
	 * The package name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNAME = "Mapping";

	/**
	 * The package namespace URI.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_URI = "http://www.univ-fianarantsoa.mg/these/cwmk/Mapping";

	/**
	 * The package namespace name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_PREFIX = "mapping";

	/**
	 * The singleton instance of the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	MappingPackage eINSTANCE = mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl.init();

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.CorrespondenceImpl <em>Correspondence</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.CorrespondenceImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getCorrespondence()
	 * @generated
	 */
	int CORRESPONDENCE = 0;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Source</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__SOURCE = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Target</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE__TARGET = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Correspondence</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CORRESPONDENCE_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.RealizationCorrespondenceImpl <em>Realization Correspondence</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.RealizationCorrespondenceImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getRealizationCorrespondence()
	 * @generated
	 */
	int REALIZATION_CORRESPONDENCE = 1;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__NAME = CORRESPONDENCE__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__VISIBILITY = CORRESPONDENCE__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__CLIENT_DEPENDENCY = CORRESPONDENCE__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__CONSTRAINT = CORRESPONDENCE__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__IMPORTER = CORRESPONDENCE__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__NAMESPACE = CORRESPONDENCE__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__TAGGED_VALUE = CORRESPONDENCE__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Source</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__SOURCE = CORRESPONDENCE__SOURCE;

	/**
	 * The feature id for the '<em><b>Target</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE__TARGET = CORRESPONDENCE__TARGET;

	/**
	 * The number of structural features of the '<em>Realization Correspondence</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REALIZATION_CORRESPONDENCE_FEATURE_COUNT = CORRESPONDENCE_FEATURE_COUNT + 0;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.DescriptionCorrespondenceImpl <em>Description Correspondence</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.DescriptionCorrespondenceImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getDescriptionCorrespondence()
	 * @generated
	 */
	int DESCRIPTION_CORRESPONDENCE = 2;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__NAME = CORRESPONDENCE__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__VISIBILITY = CORRESPONDENCE__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__CLIENT_DEPENDENCY = CORRESPONDENCE__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__CONSTRAINT = CORRESPONDENCE__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__IMPORTER = CORRESPONDENCE__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__NAMESPACE = CORRESPONDENCE__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__TAGGED_VALUE = CORRESPONDENCE__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Source</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__SOURCE = CORRESPONDENCE__SOURCE;

	/**
	 * The feature id for the '<em><b>Target</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__TARGET = CORRESPONDENCE__TARGET;

	/**
	 * The feature id for the '<em><b>Alignment</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE__ALIGNMENT = CORRESPONDENCE_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Description Correspondence</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DESCRIPTION_CORRESPONDENCE_FEATURE_COUNT = CORRESPONDENCE_FEATURE_COUNT + 1;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.ConstraintCorrespondenceImpl <em>Constraint Correspondence</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.ConstraintCorrespondenceImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getConstraintCorrespondence()
	 * @generated
	 */
	int CONSTRAINT_CORRESPONDENCE = 3;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__NAME = CORRESPONDENCE__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__VISIBILITY = CORRESPONDENCE__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__CLIENT_DEPENDENCY = CORRESPONDENCE__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__CONSTRAINT = CORRESPONDENCE__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__IMPORTER = CORRESPONDENCE__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__NAMESPACE = CORRESPONDENCE__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__TAGGED_VALUE = CORRESPONDENCE__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Source</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__SOURCE = CORRESPONDENCE__SOURCE;

	/**
	 * The feature id for the '<em><b>Target</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__TARGET = CORRESPONDENCE__TARGET;

	/**
	 * The feature id for the '<em><b>Last Check</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__LAST_CHECK = CORRESPONDENCE_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Violations</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE__VIOLATIONS = CORRESPONDENCE_FEATURE_COUNT + 1;

	/**
	 * The number of structural features of the '<em>Constraint Correspondence</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CONSTRAINT_CORRESPONDENCE_FEATURE_COUNT = CORRESPONDENCE_FEATURE_COUNT + 2;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl <em>Transformation Trace</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getTransformationTrace()
	 * @generated
	 */
	int TRANSFORMATION_TRACE = 4;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__NAME = CoreExtensionPackage.ANNOTATED_ELEMENT__NAME;

	/**
	 * The feature id for the '<em><b>Visibility</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__VISIBILITY = CoreExtensionPackage.ANNOTATED_ELEMENT__VISIBILITY;

	/**
	 * The feature id for the '<em><b>Client Dependency</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__CLIENT_DEPENDENCY = CoreExtensionPackage.ANNOTATED_ELEMENT__CLIENT_DEPENDENCY;

	/**
	 * The feature id for the '<em><b>Constraint</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__CONSTRAINT = CoreExtensionPackage.ANNOTATED_ELEMENT__CONSTRAINT;

	/**
	 * The feature id for the '<em><b>Importer</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__IMPORTER = CoreExtensionPackage.ANNOTATED_ELEMENT__IMPORTER;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__NAMESPACE = CoreExtensionPackage.ANNOTATED_ELEMENT__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Tagged Value</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__TAGGED_VALUE = CoreExtensionPackage.ANNOTATED_ELEMENT__TAGGED_VALUE;

	/**
	 * The feature id for the '<em><b>Timestamp</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__TIMESTAMP = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 0;

	/**
	 * The feature id for the '<em><b>Operation</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__OPERATION = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 1;

	/**
	 * The feature id for the '<em><b>Inputs</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__INPUTS = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 2;

	/**
	 * The feature id for the '<em><b>Outputs</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__OUTPUTS = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 3;

	/**
	 * The feature id for the '<em><b>Produced</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE__PRODUCED = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 4;

	/**
	 * The number of structural features of the '<em>Transformation Trace</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TRANSFORMATION_TRACE_FEATURE_COUNT = CoreExtensionPackage.ANNOTATED_ELEMENT_FEATURE_COUNT + 5;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree <em>Alignment Degree</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getAlignmentDegree()
	 * @generated
	 */
	int ALIGNMENT_DEGREE = 5;

	/**
	 * The meta object id for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind <em>Trace Kind</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getTraceKind()
	 * @generated
	 */
	int TRACE_KIND = 6;


	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence <em>Correspondence</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Correspondence</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence
	 * @generated
	 */
	EClass getCorrespondence();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getSource <em>Source</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Source</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getSource()
	 * @see #getCorrespondence()
	 * @generated
	 */
	EReference getCorrespondence_Source();

	/**
	 * Returns the meta object for the reference '{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getTarget <em>Target</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Target</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getTarget()
	 * @see #getCorrespondence()
	 * @generated
	 */
	EReference getCorrespondence_Target();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Mapping.RealizationCorrespondence <em>Realization Correspondence</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Realization Correspondence</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.RealizationCorrespondence
	 * @generated
	 */
	EClass getRealizationCorrespondence();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence <em>Description Correspondence</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Description Correspondence</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence
	 * @generated
	 */
	EClass getDescriptionCorrespondence();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence#getAlignment <em>Alignment</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Alignment</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence#getAlignment()
	 * @see #getDescriptionCorrespondence()
	 * @generated
	 */
	EAttribute getDescriptionCorrespondence_Alignment();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence <em>Constraint Correspondence</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Constraint Correspondence</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence
	 * @generated
	 */
	EClass getConstraintCorrespondence();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getLastCheck <em>Last Check</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Last Check</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getLastCheck()
	 * @see #getConstraintCorrespondence()
	 * @generated
	 */
	EAttribute getConstraintCorrespondence_LastCheck();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getViolations <em>Violations</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Violations</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getViolations()
	 * @see #getConstraintCorrespondence()
	 * @generated
	 */
	EAttribute getConstraintCorrespondence_Violations();

	/**
	 * Returns the meta object for class '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace <em>Transformation Trace</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Transformation Trace</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace
	 * @generated
	 */
	EClass getTransformationTrace();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getTimestamp <em>Timestamp</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Timestamp</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getTimestamp()
	 * @see #getTransformationTrace()
	 * @generated
	 */
	EAttribute getTransformationTrace_Timestamp();

	/**
	 * Returns the meta object for the attribute '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOperation <em>Operation</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Operation</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOperation()
	 * @see #getTransformationTrace()
	 * @generated
	 */
	EAttribute getTransformationTrace_Operation();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getInputs <em>Inputs</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Inputs</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getInputs()
	 * @see #getTransformationTrace()
	 * @generated
	 */
	EReference getTransformationTrace_Inputs();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOutputs <em>Outputs</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Outputs</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOutputs()
	 * @see #getTransformationTrace()
	 * @generated
	 */
	EReference getTransformationTrace_Outputs();

	/**
	 * Returns the meta object for the reference list '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getProduced <em>Produced</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Produced</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getProduced()
	 * @see #getTransformationTrace()
	 * @generated
	 */
	EReference getTransformationTrace_Produced();

	/**
	 * Returns the meta object for enum '{@link mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree <em>Alignment Degree</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Alignment Degree</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree
	 * @generated
	 */
	EEnum getAlignmentDegree();

	/**
	 * Returns the meta object for enum '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind <em>Trace Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Trace Kind</em>'.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind
	 * @generated
	 */
	EEnum getTraceKind();

	/**
	 * Returns the factory that creates the instances of the model.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the factory that creates the instances of the model.
	 * @generated
	 */
	MappingFactory getMappingFactory();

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
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.CorrespondenceImpl <em>Correspondence</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.CorrespondenceImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getCorrespondence()
		 * @generated
		 */
		EClass CORRESPONDENCE = eINSTANCE.getCorrespondence();

		/**
		 * The meta object literal for the '<em><b>Source</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CORRESPONDENCE__SOURCE = eINSTANCE.getCorrespondence_Source();

		/**
		 * The meta object literal for the '<em><b>Target</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CORRESPONDENCE__TARGET = eINSTANCE.getCorrespondence_Target();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.RealizationCorrespondenceImpl <em>Realization Correspondence</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.RealizationCorrespondenceImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getRealizationCorrespondence()
		 * @generated
		 */
		EClass REALIZATION_CORRESPONDENCE = eINSTANCE.getRealizationCorrespondence();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.DescriptionCorrespondenceImpl <em>Description Correspondence</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.DescriptionCorrespondenceImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getDescriptionCorrespondence()
		 * @generated
		 */
		EClass DESCRIPTION_CORRESPONDENCE = eINSTANCE.getDescriptionCorrespondence();

		/**
		 * The meta object literal for the '<em><b>Alignment</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DESCRIPTION_CORRESPONDENCE__ALIGNMENT = eINSTANCE.getDescriptionCorrespondence_Alignment();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.ConstraintCorrespondenceImpl <em>Constraint Correspondence</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.ConstraintCorrespondenceImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getConstraintCorrespondence()
		 * @generated
		 */
		EClass CONSTRAINT_CORRESPONDENCE = eINSTANCE.getConstraintCorrespondence();

		/**
		 * The meta object literal for the '<em><b>Last Check</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CONSTRAINT_CORRESPONDENCE__LAST_CHECK = eINSTANCE.getConstraintCorrespondence_LastCheck();

		/**
		 * The meta object literal for the '<em><b>Violations</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CONSTRAINT_CORRESPONDENCE__VIOLATIONS = eINSTANCE.getConstraintCorrespondence_Violations();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl <em>Transformation Trace</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getTransformationTrace()
		 * @generated
		 */
		EClass TRANSFORMATION_TRACE = eINSTANCE.getTransformationTrace();

		/**
		 * The meta object literal for the '<em><b>Timestamp</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TRANSFORMATION_TRACE__TIMESTAMP = eINSTANCE.getTransformationTrace_Timestamp();

		/**
		 * The meta object literal for the '<em><b>Operation</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TRANSFORMATION_TRACE__OPERATION = eINSTANCE.getTransformationTrace_Operation();

		/**
		 * The meta object literal for the '<em><b>Inputs</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference TRANSFORMATION_TRACE__INPUTS = eINSTANCE.getTransformationTrace_Inputs();

		/**
		 * The meta object literal for the '<em><b>Outputs</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference TRANSFORMATION_TRACE__OUTPUTS = eINSTANCE.getTransformationTrace_Outputs();

		/**
		 * The meta object literal for the '<em><b>Produced</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference TRANSFORMATION_TRACE__PRODUCED = eINSTANCE.getTransformationTrace_Produced();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree <em>Alignment Degree</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getAlignmentDegree()
		 * @generated
		 */
		EEnum ALIGNMENT_DEGREE = eINSTANCE.getAlignmentDegree();

		/**
		 * The meta object literal for the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind <em>Trace Kind</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind
		 * @see mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingPackageImpl#getTraceKind()
		 * @generated
		 */
		EEnum TRACE_KIND = eINSTANCE.getTraceKind();

	}

} //MappingPackage
