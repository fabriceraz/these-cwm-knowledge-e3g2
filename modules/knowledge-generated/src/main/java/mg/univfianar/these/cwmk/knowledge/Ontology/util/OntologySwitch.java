/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.util;

import CWM.Core.Element;
import CWM.Core.ModelElement;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

import mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom;
import mg.univfianar.these.cwmk.knowledge.Ontology.Annotation;
import mg.univfianar.these.cwmk.knowledge.Ontology.AnnotationProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.AtomicClass;
import mg.univfianar.these.cwmk.knowledge.Ontology.BooleanCombination;
import mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.Complement;
import mg.univfianar.these.cwmk.knowledge.Ontology.DataOneOf;
import mg.univfianar.these.cwmk.knowledge.Ontology.DataRange;
import mg.univfianar.these.cwmk.knowledge.Ontology.DataTypeProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.Datatype;
import mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass;
import mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;
import mg.univfianar.these.cwmk.knowledge.Ontology.Intersection;
import mg.univfianar.these.cwmk.knowledge.Ontology.KnowledgeElement;
import mg.univfianar.these.cwmk.knowledge.Ontology.Literal;
import mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.Ontology;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;
import mg.univfianar.these.cwmk.knowledge.Ontology.Property;
import mg.univfianar.these.cwmk.knowledge.Ontology.Restriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom;
import mg.univfianar.these.cwmk.knowledge.Ontology.Union;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;

import org.eclipse.emf.ecore.util.Switch;

/**
 * <!-- begin-user-doc -->
 * The <b>Switch</b> for the model's inheritance hierarchy.
 * It supports the call {@link #doSwitch(EObject) doSwitch(object)}
 * to invoke the <code>caseXXX</code> method for each class of the model,
 * starting with the actual class of the object
 * and proceeding up the inheritance hierarchy
 * until a non-null result is returned,
 * which is the result of the switch.
 * <!-- end-user-doc -->
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage
 * @generated
 */
public class OntologySwitch<T> extends Switch<T> {
	/**
	 * The cached model package
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected static OntologyPackage modelPackage;

	/**
	 * Creates an instance of the switch.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public OntologySwitch() {
		if (modelPackage == null) {
			modelPackage = OntologyPackage.eINSTANCE;
		}
	}

	/**
	 * Checks whether this is a switch for the given package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param ePackage the package in question.
	 * @return whether this is a switch for the given package.
	 * @generated
	 */
	@Override
	protected boolean isSwitchFor(EPackage ePackage) {
		return ePackage == modelPackage;
	}

	/**
	 * Calls <code>caseXXX</code> for each class of the model until one returns a non null result; it yields that result.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the first non-null result returned by a <code>caseXXX</code> call.
	 * @generated
	 */
	@Override
	protected T doSwitch(int classifierID, EObject theEObject) {
		switch (classifierID) {
			case OntologyPackage.KNOWLEDGE_ELEMENT: {
				KnowledgeElement knowledgeElement = (KnowledgeElement)theEObject;
				T result = caseKnowledgeElement(knowledgeElement);
				if (result == null) result = caseAnnotatedElement(knowledgeElement);
				if (result == null) result = caseModelElement(knowledgeElement);
				if (result == null) result = caseElement(knowledgeElement);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ONTOLOGY: {
				Ontology ontology = (Ontology)theEObject;
				T result = caseOntology(ontology);
				if (result == null) result = caseAnnotatedElement(ontology);
				if (result == null) result = caseModelElement(ontology);
				if (result == null) result = caseElement(ontology);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ONTOLOGY_ELEMENT: {
				OntologyElement ontologyElement = (OntologyElement)theEObject;
				T result = caseOntologyElement(ontologyElement);
				if (result == null) result = caseKnowledgeElement(ontologyElement);
				if (result == null) result = caseAnnotatedElement(ontologyElement);
				if (result == null) result = caseModelElement(ontologyElement);
				if (result == null) result = caseElement(ontologyElement);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.CLASS: {
				mg.univfianar.these.cwmk.knowledge.Ontology.Class class_ = (mg.univfianar.these.cwmk.knowledge.Ontology.Class)theEObject;
				T result = caseClass(class_);
				if (result == null) result = caseOntologyElement(class_);
				if (result == null) result = caseKnowledgeElement(class_);
				if (result == null) result = caseAnnotatedElement(class_);
				if (result == null) result = caseModelElement(class_);
				if (result == null) result = caseElement(class_);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.PROPERTY: {
				Property property = (Property)theEObject;
				T result = caseProperty(property);
				if (result == null) result = caseOntologyElement(property);
				if (result == null) result = caseKnowledgeElement(property);
				if (result == null) result = caseAnnotatedElement(property);
				if (result == null) result = caseModelElement(property);
				if (result == null) result = caseElement(property);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.DATA_RANGE: {
				DataRange dataRange = (DataRange)theEObject;
				T result = caseDataRange(dataRange);
				if (result == null) result = caseOntologyElement(dataRange);
				if (result == null) result = caseKnowledgeElement(dataRange);
				if (result == null) result = caseAnnotatedElement(dataRange);
				if (result == null) result = caseModelElement(dataRange);
				if (result == null) result = caseElement(dataRange);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.INDIVIDUAL: {
				Individual individual = (Individual)theEObject;
				T result = caseIndividual(individual);
				if (result == null) result = caseOntologyElement(individual);
				if (result == null) result = caseKnowledgeElement(individual);
				if (result == null) result = caseAnnotatedElement(individual);
				if (result == null) result = caseModelElement(individual);
				if (result == null) result = caseElement(individual);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ANNOTATION_PROPERTY: {
				AnnotationProperty annotationProperty = (AnnotationProperty)theEObject;
				T result = caseAnnotationProperty(annotationProperty);
				if (result == null) result = caseOntologyElement(annotationProperty);
				if (result == null) result = caseKnowledgeElement(annotationProperty);
				if (result == null) result = caseAnnotatedElement(annotationProperty);
				if (result == null) result = caseModelElement(annotationProperty);
				if (result == null) result = caseElement(annotationProperty);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ANNOTATION: {
				Annotation annotation = (Annotation)theEObject;
				T result = caseAnnotation(annotation);
				if (result == null) result = caseAnnotatedElement(annotation);
				if (result == null) result = caseModelElement(annotation);
				if (result == null) result = caseElement(annotation);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.LITERAL: {
				Literal literal = (Literal)theEObject;
				T result = caseLiteral(literal);
				if (result == null) result = caseAnnotatedElement(literal);
				if (result == null) result = caseModelElement(literal);
				if (result == null) result = caseElement(literal);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.FACET_RESTRICTION: {
				FacetRestriction facetRestriction = (FacetRestriction)theEObject;
				T result = caseFacetRestriction(facetRestriction);
				if (result == null) result = caseAnnotatedElement(facetRestriction);
				if (result == null) result = caseModelElement(facetRestriction);
				if (result == null) result = caseElement(facetRestriction);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ATOMIC_CLASS: {
				AtomicClass atomicClass = (AtomicClass)theEObject;
				T result = caseAtomicClass(atomicClass);
				if (result == null) result = caseClass(atomicClass);
				if (result == null) result = caseOntologyElement(atomicClass);
				if (result == null) result = caseKnowledgeElement(atomicClass);
				if (result == null) result = caseAnnotatedElement(atomicClass);
				if (result == null) result = caseModelElement(atomicClass);
				if (result == null) result = caseElement(atomicClass);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.RESTRICTION: {
				Restriction restriction = (Restriction)theEObject;
				T result = caseRestriction(restriction);
				if (result == null) result = caseClass(restriction);
				if (result == null) result = caseOntologyElement(restriction);
				if (result == null) result = caseKnowledgeElement(restriction);
				if (result == null) result = caseAnnotatedElement(restriction);
				if (result == null) result = caseModelElement(restriction);
				if (result == null) result = caseElement(restriction);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.SOME_VALUES_FROM: {
				SomeValuesFrom someValuesFrom = (SomeValuesFrom)theEObject;
				T result = caseSomeValuesFrom(someValuesFrom);
				if (result == null) result = caseRestriction(someValuesFrom);
				if (result == null) result = caseClass(someValuesFrom);
				if (result == null) result = caseOntologyElement(someValuesFrom);
				if (result == null) result = caseKnowledgeElement(someValuesFrom);
				if (result == null) result = caseAnnotatedElement(someValuesFrom);
				if (result == null) result = caseModelElement(someValuesFrom);
				if (result == null) result = caseElement(someValuesFrom);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ALL_VALUES_FROM: {
				AllValuesFrom allValuesFrom = (AllValuesFrom)theEObject;
				T result = caseAllValuesFrom(allValuesFrom);
				if (result == null) result = caseRestriction(allValuesFrom);
				if (result == null) result = caseClass(allValuesFrom);
				if (result == null) result = caseOntologyElement(allValuesFrom);
				if (result == null) result = caseKnowledgeElement(allValuesFrom);
				if (result == null) result = caseAnnotatedElement(allValuesFrom);
				if (result == null) result = caseModelElement(allValuesFrom);
				if (result == null) result = caseElement(allValuesFrom);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.CARDINALITY_RESTRICTION: {
				CardinalityRestriction cardinalityRestriction = (CardinalityRestriction)theEObject;
				T result = caseCardinalityRestriction(cardinalityRestriction);
				if (result == null) result = caseRestriction(cardinalityRestriction);
				if (result == null) result = caseClass(cardinalityRestriction);
				if (result == null) result = caseOntologyElement(cardinalityRestriction);
				if (result == null) result = caseKnowledgeElement(cardinalityRestriction);
				if (result == null) result = caseAnnotatedElement(cardinalityRestriction);
				if (result == null) result = caseModelElement(cardinalityRestriction);
				if (result == null) result = caseElement(cardinalityRestriction);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.BOOLEAN_COMBINATION: {
				BooleanCombination booleanCombination = (BooleanCombination)theEObject;
				T result = caseBooleanCombination(booleanCombination);
				if (result == null) result = caseClass(booleanCombination);
				if (result == null) result = caseOntologyElement(booleanCombination);
				if (result == null) result = caseKnowledgeElement(booleanCombination);
				if (result == null) result = caseAnnotatedElement(booleanCombination);
				if (result == null) result = caseModelElement(booleanCombination);
				if (result == null) result = caseElement(booleanCombination);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.INTERSECTION: {
				Intersection intersection = (Intersection)theEObject;
				T result = caseIntersection(intersection);
				if (result == null) result = caseBooleanCombination(intersection);
				if (result == null) result = caseClass(intersection);
				if (result == null) result = caseOntologyElement(intersection);
				if (result == null) result = caseKnowledgeElement(intersection);
				if (result == null) result = caseAnnotatedElement(intersection);
				if (result == null) result = caseModelElement(intersection);
				if (result == null) result = caseElement(intersection);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.UNION: {
				Union union = (Union)theEObject;
				T result = caseUnion(union);
				if (result == null) result = caseBooleanCombination(union);
				if (result == null) result = caseClass(union);
				if (result == null) result = caseOntologyElement(union);
				if (result == null) result = caseKnowledgeElement(union);
				if (result == null) result = caseAnnotatedElement(union);
				if (result == null) result = caseModelElement(union);
				if (result == null) result = caseElement(union);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.COMPLEMENT: {
				Complement complement = (Complement)theEObject;
				T result = caseComplement(complement);
				if (result == null) result = caseBooleanCombination(complement);
				if (result == null) result = caseClass(complement);
				if (result == null) result = caseOntologyElement(complement);
				if (result == null) result = caseKnowledgeElement(complement);
				if (result == null) result = caseAnnotatedElement(complement);
				if (result == null) result = caseModelElement(complement);
				if (result == null) result = caseElement(complement);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.ENUMERATED_CLASS: {
				EnumeratedClass enumeratedClass = (EnumeratedClass)theEObject;
				T result = caseEnumeratedClass(enumeratedClass);
				if (result == null) result = caseClass(enumeratedClass);
				if (result == null) result = caseOntologyElement(enumeratedClass);
				if (result == null) result = caseKnowledgeElement(enumeratedClass);
				if (result == null) result = caseAnnotatedElement(enumeratedClass);
				if (result == null) result = caseModelElement(enumeratedClass);
				if (result == null) result = caseElement(enumeratedClass);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.OBJECT_PROPERTY: {
				ObjectProperty objectProperty = (ObjectProperty)theEObject;
				T result = caseObjectProperty(objectProperty);
				if (result == null) result = caseProperty(objectProperty);
				if (result == null) result = caseOntologyElement(objectProperty);
				if (result == null) result = caseKnowledgeElement(objectProperty);
				if (result == null) result = caseAnnotatedElement(objectProperty);
				if (result == null) result = caseModelElement(objectProperty);
				if (result == null) result = caseElement(objectProperty);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.DATA_TYPE_PROPERTY: {
				DataTypeProperty dataTypeProperty = (DataTypeProperty)theEObject;
				T result = caseDataTypeProperty(dataTypeProperty);
				if (result == null) result = caseProperty(dataTypeProperty);
				if (result == null) result = caseOntologyElement(dataTypeProperty);
				if (result == null) result = caseKnowledgeElement(dataTypeProperty);
				if (result == null) result = caseAnnotatedElement(dataTypeProperty);
				if (result == null) result = caseModelElement(dataTypeProperty);
				if (result == null) result = caseElement(dataTypeProperty);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.DATATYPE: {
				Datatype datatype = (Datatype)theEObject;
				T result = caseDatatype(datatype);
				if (result == null) result = caseDataRange(datatype);
				if (result == null) result = caseOntologyElement(datatype);
				if (result == null) result = caseKnowledgeElement(datatype);
				if (result == null) result = caseAnnotatedElement(datatype);
				if (result == null) result = caseModelElement(datatype);
				if (result == null) result = caseElement(datatype);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.DATATYPE_RESTRICTION: {
				DatatypeRestriction datatypeRestriction = (DatatypeRestriction)theEObject;
				T result = caseDatatypeRestriction(datatypeRestriction);
				if (result == null) result = caseDataRange(datatypeRestriction);
				if (result == null) result = caseOntologyElement(datatypeRestriction);
				if (result == null) result = caseKnowledgeElement(datatypeRestriction);
				if (result == null) result = caseAnnotatedElement(datatypeRestriction);
				if (result == null) result = caseModelElement(datatypeRestriction);
				if (result == null) result = caseElement(datatypeRestriction);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case OntologyPackage.DATA_ONE_OF: {
				DataOneOf dataOneOf = (DataOneOf)theEObject;
				T result = caseDataOneOf(dataOneOf);
				if (result == null) result = caseDataRange(dataOneOf);
				if (result == null) result = caseOntologyElement(dataOneOf);
				if (result == null) result = caseKnowledgeElement(dataOneOf);
				if (result == null) result = caseAnnotatedElement(dataOneOf);
				if (result == null) result = caseModelElement(dataOneOf);
				if (result == null) result = caseElement(dataOneOf);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			default: return defaultCase(theEObject);
		}
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Knowledge Element</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Knowledge Element</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseKnowledgeElement(KnowledgeElement object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Ontology</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Ontology</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseOntology(Ontology object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Element</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Element</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseOntologyElement(OntologyElement object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Class</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Class</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Property</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Property</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseProperty(Property object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Data Range</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Data Range</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDataRange(DataRange object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Individual</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Individual</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseIndividual(Individual object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Annotation Property</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Annotation Property</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseAnnotationProperty(AnnotationProperty object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Annotation</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Annotation</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseAnnotation(Annotation object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Literal</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Literal</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseLiteral(Literal object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Facet Restriction</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Facet Restriction</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseFacetRestriction(FacetRestriction object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Atomic Class</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Atomic Class</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseAtomicClass(AtomicClass object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Restriction</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Restriction</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseRestriction(Restriction object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Some Values From</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Some Values From</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseSomeValuesFrom(SomeValuesFrom object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>All Values From</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>All Values From</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseAllValuesFrom(AllValuesFrom object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Cardinality Restriction</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Cardinality Restriction</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseCardinalityRestriction(CardinalityRestriction object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Boolean Combination</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Boolean Combination</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseBooleanCombination(BooleanCombination object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Intersection</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Intersection</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseIntersection(Intersection object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Union</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Union</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseUnion(Union object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Complement</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Complement</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseComplement(Complement object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Enumerated Class</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Enumerated Class</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseEnumeratedClass(EnumeratedClass object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Object Property</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Object Property</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseObjectProperty(ObjectProperty object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Data Type Property</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Data Type Property</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDataTypeProperty(DataTypeProperty object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Datatype</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Datatype</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDatatype(Datatype object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Datatype Restriction</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Datatype Restriction</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDatatypeRestriction(DatatypeRestriction object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Data One Of</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Data One Of</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDataOneOf(DataOneOf object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Element</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Element</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseElement(Element object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Model Element</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Model Element</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseModelElement(ModelElement object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Annotated Element</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Annotated Element</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseAnnotatedElement(AnnotatedElement object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>EObject</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch, but this is the last case anyway.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>EObject</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject)
	 * @generated
	 */
	@Override
	public T defaultCase(EObject object) {
		return null;
	}

} //OntologySwitch
