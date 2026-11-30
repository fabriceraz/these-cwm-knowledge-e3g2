/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import org.eclipse.emf.ecore.EFactory;

/**
 * <!-- begin-user-doc -->
 * The <b>Factory</b> for the model.
 * It provides a create method for each non-abstract class of the model.
 * <!-- end-user-doc -->
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage
 * @generated
 */
public interface DLFactory extends EFactory {
	/**
	 * The singleton instance of the factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	DLFactory eINSTANCE = mg.univfianar.these.cwmk.knowledge.DL.impl.DLFactoryImpl.init();

	/**
	 * Returns a new object of class '<em>Sub Class Of</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Sub Class Of</em>'.
	 * @generated
	 */
	SubClassOf createSubClassOf();

	/**
	 * Returns a new object of class '<em>Equivalent Classes</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Equivalent Classes</em>'.
	 * @generated
	 */
	EquivalentClasses createEquivalentClasses();

	/**
	 * Returns a new object of class '<em>Disjoint Classes</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Disjoint Classes</em>'.
	 * @generated
	 */
	DisjointClasses createDisjointClasses();

	/**
	 * Returns a new object of class '<em>Sub Property Of</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Sub Property Of</em>'.
	 * @generated
	 */
	SubPropertyOf createSubPropertyOf();

	/**
	 * Returns a new object of class '<em>Property Chain</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Property Chain</em>'.
	 * @generated
	 */
	PropertyChain createPropertyChain();

	/**
	 * Returns a new object of class '<em>Has Key</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Has Key</em>'.
	 * @generated
	 */
	HasKey createHasKey();

	/**
	 * Returns a new object of class '<em>Class Assertion</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Class Assertion</em>'.
	 * @generated
	 */
	ClassAssertion createClassAssertion();

	/**
	 * Returns a new object of class '<em>Object Property Assertion</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Object Property Assertion</em>'.
	 * @generated
	 */
	ObjectPropertyAssertion createObjectPropertyAssertion();

	/**
	 * Returns a new object of class '<em>Data Property Assertion</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Data Property Assertion</em>'.
	 * @generated
	 */
	DataPropertyAssertion createDataPropertyAssertion();

	/**
	 * Returns a new object of class '<em>Same Individual</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Same Individual</em>'.
	 * @generated
	 */
	SameIndividual createSameIndividual();

	/**
	 * Returns a new object of class '<em>Different Individuals</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Different Individuals</em>'.
	 * @generated
	 */
	DifferentIndividuals createDifferentIndividuals();

	/**
	 * Returns the package supported by this factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the package supported by this factory.
	 * @generated
	 */
	DLPackage getDLPackage();

} //DLFactory
