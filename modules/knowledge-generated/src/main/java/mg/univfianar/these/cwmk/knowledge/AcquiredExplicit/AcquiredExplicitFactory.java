/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit;

import org.eclipse.emf.ecore.EFactory;

/**
 * <!-- begin-user-doc -->
 * The <b>Factory</b> for the model.
 * It provides a create method for each non-abstract class of the model.
 * <!-- end-user-doc -->
 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage
 * @generated
 */
public interface AcquiredExplicitFactory extends EFactory {
	/**
	 * The singleton instance of the factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	AcquiredExplicitFactory eINSTANCE = mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredExplicitFactoryImpl.init();

	/**
	 * Returns a new object of class '<em>Explicit Knowledge</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Explicit Knowledge</em>'.
	 * @generated
	 */
	ExplicitKnowledge createExplicitKnowledge();

	/**
	 * Returns a new object of class '<em>Acquired Knowledge</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Acquired Knowledge</em>'.
	 * @generated
	 */
	AcquiredKnowledge createAcquiredKnowledge();

	/**
	 * Returns a new object of class '<em>Provenance</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Provenance</em>'.
	 * @generated
	 */
	Provenance createProvenance();

	/**
	 * Returns the package supported by this factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the package supported by this factory.
	 * @generated
	 */
	AcquiredExplicitPackage getAcquiredExplicitPackage();

} //AcquiredExplicitFactory
