/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL.util;

import CWM.Core.Element;
import CWM.Core.ModelElement;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

import mg.univfianar.these.cwmk.knowledge.DL.*;

import mg.univfianar.these.cwmk.knowledge.Ontology.KnowledgeElement;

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
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage
 * @generated
 */
public class DLSwitch<T> extends Switch<T> {
	/**
	 * The cached model package
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected static DLPackage modelPackage;

	/**
	 * Creates an instance of the switch.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public DLSwitch() {
		if (modelPackage == null) {
			modelPackage = DLPackage.eINSTANCE;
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
			case DLPackage.AXIOM: {
				Axiom axiom = (Axiom)theEObject;
				T result = caseAxiom(axiom);
				if (result == null) result = caseKnowledgeElement(axiom);
				if (result == null) result = caseAnnotatedElement(axiom);
				if (result == null) result = caseModelElement(axiom);
				if (result == null) result = caseElement(axiom);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.TBOX_AXIOM: {
				TBoxAxiom tBoxAxiom = (TBoxAxiom)theEObject;
				T result = caseTBoxAxiom(tBoxAxiom);
				if (result == null) result = caseAxiom(tBoxAxiom);
				if (result == null) result = caseKnowledgeElement(tBoxAxiom);
				if (result == null) result = caseAnnotatedElement(tBoxAxiom);
				if (result == null) result = caseModelElement(tBoxAxiom);
				if (result == null) result = caseElement(tBoxAxiom);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.ABOX_AXIOM: {
				ABoxAxiom aBoxAxiom = (ABoxAxiom)theEObject;
				T result = caseABoxAxiom(aBoxAxiom);
				if (result == null) result = caseAxiom(aBoxAxiom);
				if (result == null) result = caseKnowledgeElement(aBoxAxiom);
				if (result == null) result = caseAnnotatedElement(aBoxAxiom);
				if (result == null) result = caseModelElement(aBoxAxiom);
				if (result == null) result = caseElement(aBoxAxiom);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.SUB_CLASS_OF: {
				SubClassOf subClassOf = (SubClassOf)theEObject;
				T result = caseSubClassOf(subClassOf);
				if (result == null) result = caseTBoxAxiom(subClassOf);
				if (result == null) result = caseAxiom(subClassOf);
				if (result == null) result = caseKnowledgeElement(subClassOf);
				if (result == null) result = caseAnnotatedElement(subClassOf);
				if (result == null) result = caseModelElement(subClassOf);
				if (result == null) result = caseElement(subClassOf);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.EQUIVALENT_CLASSES: {
				EquivalentClasses equivalentClasses = (EquivalentClasses)theEObject;
				T result = caseEquivalentClasses(equivalentClasses);
				if (result == null) result = caseTBoxAxiom(equivalentClasses);
				if (result == null) result = caseAxiom(equivalentClasses);
				if (result == null) result = caseKnowledgeElement(equivalentClasses);
				if (result == null) result = caseAnnotatedElement(equivalentClasses);
				if (result == null) result = caseModelElement(equivalentClasses);
				if (result == null) result = caseElement(equivalentClasses);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.DISJOINT_CLASSES: {
				DisjointClasses disjointClasses = (DisjointClasses)theEObject;
				T result = caseDisjointClasses(disjointClasses);
				if (result == null) result = caseTBoxAxiom(disjointClasses);
				if (result == null) result = caseAxiom(disjointClasses);
				if (result == null) result = caseKnowledgeElement(disjointClasses);
				if (result == null) result = caseAnnotatedElement(disjointClasses);
				if (result == null) result = caseModelElement(disjointClasses);
				if (result == null) result = caseElement(disjointClasses);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.SUB_PROPERTY_OF: {
				SubPropertyOf subPropertyOf = (SubPropertyOf)theEObject;
				T result = caseSubPropertyOf(subPropertyOf);
				if (result == null) result = caseTBoxAxiom(subPropertyOf);
				if (result == null) result = caseAxiom(subPropertyOf);
				if (result == null) result = caseKnowledgeElement(subPropertyOf);
				if (result == null) result = caseAnnotatedElement(subPropertyOf);
				if (result == null) result = caseModelElement(subPropertyOf);
				if (result == null) result = caseElement(subPropertyOf);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.PROPERTY_CHAIN: {
				PropertyChain propertyChain = (PropertyChain)theEObject;
				T result = casePropertyChain(propertyChain);
				if (result == null) result = caseTBoxAxiom(propertyChain);
				if (result == null) result = caseAxiom(propertyChain);
				if (result == null) result = caseKnowledgeElement(propertyChain);
				if (result == null) result = caseAnnotatedElement(propertyChain);
				if (result == null) result = caseModelElement(propertyChain);
				if (result == null) result = caseElement(propertyChain);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.HAS_KEY: {
				HasKey hasKey = (HasKey)theEObject;
				T result = caseHasKey(hasKey);
				if (result == null) result = caseTBoxAxiom(hasKey);
				if (result == null) result = caseAxiom(hasKey);
				if (result == null) result = caseKnowledgeElement(hasKey);
				if (result == null) result = caseAnnotatedElement(hasKey);
				if (result == null) result = caseModelElement(hasKey);
				if (result == null) result = caseElement(hasKey);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.CLASS_ASSERTION: {
				ClassAssertion classAssertion = (ClassAssertion)theEObject;
				T result = caseClassAssertion(classAssertion);
				if (result == null) result = caseABoxAxiom(classAssertion);
				if (result == null) result = caseAxiom(classAssertion);
				if (result == null) result = caseKnowledgeElement(classAssertion);
				if (result == null) result = caseAnnotatedElement(classAssertion);
				if (result == null) result = caseModelElement(classAssertion);
				if (result == null) result = caseElement(classAssertion);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.OBJECT_PROPERTY_ASSERTION: {
				ObjectPropertyAssertion objectPropertyAssertion = (ObjectPropertyAssertion)theEObject;
				T result = caseObjectPropertyAssertion(objectPropertyAssertion);
				if (result == null) result = caseABoxAxiom(objectPropertyAssertion);
				if (result == null) result = caseAxiom(objectPropertyAssertion);
				if (result == null) result = caseKnowledgeElement(objectPropertyAssertion);
				if (result == null) result = caseAnnotatedElement(objectPropertyAssertion);
				if (result == null) result = caseModelElement(objectPropertyAssertion);
				if (result == null) result = caseElement(objectPropertyAssertion);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.DATA_PROPERTY_ASSERTION: {
				DataPropertyAssertion dataPropertyAssertion = (DataPropertyAssertion)theEObject;
				T result = caseDataPropertyAssertion(dataPropertyAssertion);
				if (result == null) result = caseABoxAxiom(dataPropertyAssertion);
				if (result == null) result = caseAxiom(dataPropertyAssertion);
				if (result == null) result = caseKnowledgeElement(dataPropertyAssertion);
				if (result == null) result = caseAnnotatedElement(dataPropertyAssertion);
				if (result == null) result = caseModelElement(dataPropertyAssertion);
				if (result == null) result = caseElement(dataPropertyAssertion);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.SAME_INDIVIDUAL: {
				SameIndividual sameIndividual = (SameIndividual)theEObject;
				T result = caseSameIndividual(sameIndividual);
				if (result == null) result = caseABoxAxiom(sameIndividual);
				if (result == null) result = caseAxiom(sameIndividual);
				if (result == null) result = caseKnowledgeElement(sameIndividual);
				if (result == null) result = caseAnnotatedElement(sameIndividual);
				if (result == null) result = caseModelElement(sameIndividual);
				if (result == null) result = caseElement(sameIndividual);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			case DLPackage.DIFFERENT_INDIVIDUALS: {
				DifferentIndividuals differentIndividuals = (DifferentIndividuals)theEObject;
				T result = caseDifferentIndividuals(differentIndividuals);
				if (result == null) result = caseABoxAxiom(differentIndividuals);
				if (result == null) result = caseAxiom(differentIndividuals);
				if (result == null) result = caseKnowledgeElement(differentIndividuals);
				if (result == null) result = caseAnnotatedElement(differentIndividuals);
				if (result == null) result = caseModelElement(differentIndividuals);
				if (result == null) result = caseElement(differentIndividuals);
				if (result == null) result = defaultCase(theEObject);
				return result;
			}
			default: return defaultCase(theEObject);
		}
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Axiom</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Axiom</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseAxiom(Axiom object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>TBox Axiom</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>TBox Axiom</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseTBoxAxiom(TBoxAxiom object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>ABox Axiom</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>ABox Axiom</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseABoxAxiom(ABoxAxiom object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Sub Class Of</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Sub Class Of</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseSubClassOf(SubClassOf object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Equivalent Classes</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Equivalent Classes</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseEquivalentClasses(EquivalentClasses object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Disjoint Classes</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Disjoint Classes</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDisjointClasses(DisjointClasses object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Sub Property Of</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Sub Property Of</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseSubPropertyOf(SubPropertyOf object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Property Chain</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Property Chain</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T casePropertyChain(PropertyChain object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Has Key</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Has Key</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseHasKey(HasKey object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Class Assertion</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Class Assertion</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseClassAssertion(ClassAssertion object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Object Property Assertion</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Object Property Assertion</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseObjectPropertyAssertion(ObjectPropertyAssertion object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Data Property Assertion</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Data Property Assertion</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDataPropertyAssertion(DataPropertyAssertion object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Same Individual</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Same Individual</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseSameIndividual(SameIndividual object) {
		return null;
	}

	/**
	 * Returns the result of interpreting the object as an instance of '<em>Different Individuals</em>'.
	 * <!-- begin-user-doc -->
	 * This implementation returns null;
	 * returning a non-null result will terminate the switch.
	 * <!-- end-user-doc -->
	 * @param object the target of the switch.
	 * @return the result of interpreting the object as an instance of '<em>Different Individuals</em>'.
	 * @see #doSwitch(org.eclipse.emf.ecore.EObject) doSwitch(EObject)
	 * @generated
	 */
	public T caseDifferentIndividuals(DifferentIndividuals object) {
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

} //DLSwitch
