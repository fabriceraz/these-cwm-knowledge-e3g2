/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.impl;

import mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom;
import mg.univfianar.these.cwmk.knowledge.Ontology.Annotation;
import mg.univfianar.these.cwmk.knowledge.Ontology.AnnotationProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.AtomicClass;
import mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind;
import mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.Complement;
import mg.univfianar.these.cwmk.knowledge.Ontology.DataOneOf;
import mg.univfianar.these.cwmk.knowledge.Ontology.DataTypeProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.Datatype;
import mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass;
import mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;
import mg.univfianar.these.cwmk.knowledge.Ontology.Intersection;
import mg.univfianar.these.cwmk.knowledge.Ontology.Literal;
import mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.Ontology;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyFactory;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;
import mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom;
import mg.univfianar.these.cwmk.knowledge.Ontology.Union;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;

import org.eclipse.emf.ecore.impl.EFactoryImpl;

import org.eclipse.emf.ecore.plugin.EcorePlugin;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model <b>Factory</b>.
 * <!-- end-user-doc -->
 * @generated
 */
public class OntologyFactoryImpl extends EFactoryImpl implements OntologyFactory {
	/**
	 * Creates the default factory implementation.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public static OntologyFactory init() {
		try {
			OntologyFactory theOntologyFactory = (OntologyFactory)EPackage.Registry.INSTANCE.getEFactory(OntologyPackage.eNS_URI);
			if (theOntologyFactory != null) {
				return theOntologyFactory;
			}
		}
		catch (Exception exception) {
			EcorePlugin.INSTANCE.log(exception);
		}
		return new OntologyFactoryImpl();
	}

	/**
	 * Creates an instance of the factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public OntologyFactoryImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EObject create(EClass eClass) {
		switch (eClass.getClassifierID()) {
			case OntologyPackage.ONTOLOGY: return createOntology();
			case OntologyPackage.INDIVIDUAL: return createIndividual();
			case OntologyPackage.ANNOTATION_PROPERTY: return createAnnotationProperty();
			case OntologyPackage.ANNOTATION: return createAnnotation();
			case OntologyPackage.LITERAL: return createLiteral();
			case OntologyPackage.FACET_RESTRICTION: return createFacetRestriction();
			case OntologyPackage.ATOMIC_CLASS: return createAtomicClass();
			case OntologyPackage.SOME_VALUES_FROM: return createSomeValuesFrom();
			case OntologyPackage.ALL_VALUES_FROM: return createAllValuesFrom();
			case OntologyPackage.CARDINALITY_RESTRICTION: return createCardinalityRestriction();
			case OntologyPackage.INTERSECTION: return createIntersection();
			case OntologyPackage.UNION: return createUnion();
			case OntologyPackage.COMPLEMENT: return createComplement();
			case OntologyPackage.ENUMERATED_CLASS: return createEnumeratedClass();
			case OntologyPackage.OBJECT_PROPERTY: return createObjectProperty();
			case OntologyPackage.DATA_TYPE_PROPERTY: return createDataTypeProperty();
			case OntologyPackage.DATATYPE: return createDatatype();
			case OntologyPackage.DATATYPE_RESTRICTION: return createDatatypeRestriction();
			case OntologyPackage.DATA_ONE_OF: return createDataOneOf();
			default:
				throw new IllegalArgumentException("The class '" + eClass.getName() + "' is not a valid classifier");
		}
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object createFromString(EDataType eDataType, String initialValue) {
		switch (eDataType.getClassifierID()) {
			case OntologyPackage.CARDINALITY_KIND:
				return createCardinalityKindFromString(eDataType, initialValue);
			default:
				throw new IllegalArgumentException("The datatype '" + eDataType.getName() + "' is not a valid classifier");
		}
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String convertToString(EDataType eDataType, Object instanceValue) {
		switch (eDataType.getClassifierID()) {
			case OntologyPackage.CARDINALITY_KIND:
				return convertCardinalityKindToString(eDataType, instanceValue);
			default:
				throw new IllegalArgumentException("The datatype '" + eDataType.getName() + "' is not a valid classifier");
		}
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Ontology createOntology() {
		OntologyImpl ontology = new OntologyImpl();
		return ontology;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Individual createIndividual() {
		IndividualImpl individual = new IndividualImpl();
		return individual;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public AnnotationProperty createAnnotationProperty() {
		AnnotationPropertyImpl annotationProperty = new AnnotationPropertyImpl();
		return annotationProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Annotation createAnnotation() {
		AnnotationImpl annotation = new AnnotationImpl();
		return annotation;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Literal createLiteral() {
		LiteralImpl literal = new LiteralImpl();
		return literal;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public FacetRestriction createFacetRestriction() {
		FacetRestrictionImpl facetRestriction = new FacetRestrictionImpl();
		return facetRestriction;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public AtomicClass createAtomicClass() {
		AtomicClassImpl atomicClass = new AtomicClassImpl();
		return atomicClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public SomeValuesFrom createSomeValuesFrom() {
		SomeValuesFromImpl someValuesFrom = new SomeValuesFromImpl();
		return someValuesFrom;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public AllValuesFrom createAllValuesFrom() {
		AllValuesFromImpl allValuesFrom = new AllValuesFromImpl();
		return allValuesFrom;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public CardinalityRestriction createCardinalityRestriction() {
		CardinalityRestrictionImpl cardinalityRestriction = new CardinalityRestrictionImpl();
		return cardinalityRestriction;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Intersection createIntersection() {
		IntersectionImpl intersection = new IntersectionImpl();
		return intersection;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Union createUnion() {
		UnionImpl union = new UnionImpl();
		return union;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Complement createComplement() {
		ComplementImpl complement = new ComplementImpl();
		return complement;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EnumeratedClass createEnumeratedClass() {
		EnumeratedClassImpl enumeratedClass = new EnumeratedClassImpl();
		return enumeratedClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ObjectProperty createObjectProperty() {
		ObjectPropertyImpl objectProperty = new ObjectPropertyImpl();
		return objectProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public DataTypeProperty createDataTypeProperty() {
		DataTypePropertyImpl dataTypeProperty = new DataTypePropertyImpl();
		return dataTypeProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Datatype createDatatype() {
		DatatypeImpl datatype = new DatatypeImpl();
		return datatype;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public DatatypeRestriction createDatatypeRestriction() {
		DatatypeRestrictionImpl datatypeRestriction = new DatatypeRestrictionImpl();
		return datatypeRestriction;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public DataOneOf createDataOneOf() {
		DataOneOfImpl dataOneOf = new DataOneOfImpl();
		return dataOneOf;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public CardinalityKind createCardinalityKindFromString(EDataType eDataType, String initialValue) {
		CardinalityKind result = CardinalityKind.get(initialValue);
		if (result == null) throw new IllegalArgumentException("The value '" + initialValue + "' is not a valid enumerator of '" + eDataType.getName() + "'");
		return result;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public String convertCardinalityKindToString(EDataType eDataType, Object instanceValue) {
		return instanceValue == null ? null : instanceValue.toString();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public OntologyPackage getOntologyPackage() {
		return (OntologyPackage)getEPackage();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @deprecated
	 * @generated
	 */
	@Deprecated
	public static OntologyPackage getPackage() {
		return OntologyPackage.eINSTANCE;
	}

} //OntologyFactoryImpl
