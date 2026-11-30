/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.Property;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Sub Property Of</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSubProperty <em>Sub Property</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSuperProperty <em>Super Property</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getSubPropertyOf()
 * @model
 * @generated
 */
public interface SubPropertyOf extends TBoxAxiom {
	/**
	 * Returns the value of the '<em><b>Sub Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Sub Property</em>' reference.
	 * @see #setSubProperty(Property)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getSubPropertyOf_SubProperty()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Property getSubProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSubProperty <em>Sub Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Sub Property</em>' reference.
	 * @see #getSubProperty()
	 * @generated
	 */
	void setSubProperty(Property value);

	/**
	 * Returns the value of the '<em><b>Super Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Super Property</em>' reference.
	 * @see #setSuperProperty(Property)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getSubPropertyOf_SuperProperty()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Property getSuperProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf#getSuperProperty <em>Super Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Super Property</em>' reference.
	 * @see #getSuperProperty()
	 * @generated
	 */
	void setSuperProperty(Property value);

} // SubPropertyOf
