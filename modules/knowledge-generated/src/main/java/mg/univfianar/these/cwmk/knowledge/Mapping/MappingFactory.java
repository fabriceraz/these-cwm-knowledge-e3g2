/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;

import org.eclipse.emf.ecore.EFactory;

/**
 * <!-- begin-user-doc -->
 * The <b>Factory</b> for the model.
 * It provides a create method for each non-abstract class of the model.
 * <!-- end-user-doc -->
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage
 * @generated
 */
public interface MappingFactory extends EFactory {
	/**
	 * The singleton instance of the factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	MappingFactory eINSTANCE = mg.univfianar.these.cwmk.knowledge.Mapping.impl.MappingFactoryImpl.init();

	/**
	 * Returns a new object of class '<em>Realization Correspondence</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Realization Correspondence</em>'.
	 * @generated
	 */
	RealizationCorrespondence createRealizationCorrespondence();

	/**
	 * Returns a new object of class '<em>Description Correspondence</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Description Correspondence</em>'.
	 * @generated
	 */
	DescriptionCorrespondence createDescriptionCorrespondence();

	/**
	 * Returns a new object of class '<em>Constraint Correspondence</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Constraint Correspondence</em>'.
	 * @generated
	 */
	ConstraintCorrespondence createConstraintCorrespondence();

	/**
	 * Returns a new object of class '<em>Transformation Trace</em>'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return a new object of class '<em>Transformation Trace</em>'.
	 * @generated
	 */
	TransformationTrace createTransformationTrace();

	/**
	 * Returns the package supported by this factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the package supported by this factory.
	 * @generated
	 */
	MappingPackage getMappingPackage();

} //MappingFactory
