/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;
import mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Object Property Assertion</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getSubject <em>Subject</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getProperty <em>Property</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getObject <em>Object</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getObjectPropertyAssertion()
 * @model
 * @generated
 */
public interface ObjectPropertyAssertion extends ABoxAxiom {
	/**
	 * Returns the value of the '<em><b>Subject</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Subject</em>' reference.
	 * @see #setSubject(Individual)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getObjectPropertyAssertion_Subject()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Individual getSubject();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getSubject <em>Subject</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Subject</em>' reference.
	 * @see #getSubject()
	 * @generated
	 */
	void setSubject(Individual value);

	/**
	 * Returns the value of the '<em><b>Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Property</em>' reference.
	 * @see #setProperty(ObjectProperty)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getObjectPropertyAssertion_Property()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	ObjectProperty getProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getProperty <em>Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Property</em>' reference.
	 * @see #getProperty()
	 * @generated
	 */
	void setProperty(ObjectProperty value);

	/**
	 * Returns the value of the '<em><b>Object</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Object</em>' reference.
	 * @see #setObject(Individual)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getObjectPropertyAssertion_Object()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Individual getObject();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.ObjectPropertyAssertion#getObject <em>Object</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Object</em>' reference.
	 * @see #getObject()
	 * @generated
	 */
	void setObject(Individual value);

} // ObjectPropertyAssertion
