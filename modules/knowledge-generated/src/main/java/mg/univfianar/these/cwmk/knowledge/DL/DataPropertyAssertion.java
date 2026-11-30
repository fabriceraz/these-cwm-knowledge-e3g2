/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.DataTypeProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;
import mg.univfianar.these.cwmk.knowledge.Ontology.Literal;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Data Property Assertion</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getSubject <em>Subject</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getProperty <em>Property</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getValue <em>Value</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getDataPropertyAssertion()
 * @model
 * @generated
 */
public interface DataPropertyAssertion extends ABoxAxiom {
	/**
	 * Returns the value of the '<em><b>Subject</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Subject</em>' reference.
	 * @see #setSubject(Individual)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getDataPropertyAssertion_Subject()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Individual getSubject();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getSubject <em>Subject</em>}' reference.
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
	 * @see #setProperty(DataTypeProperty)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getDataPropertyAssertion_Property()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	DataTypeProperty getProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getProperty <em>Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Property</em>' reference.
	 * @see #getProperty()
	 * @generated
	 */
	void setProperty(DataTypeProperty value);

	/**
	 * Returns the value of the '<em><b>Value</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Value</em>' containment reference.
	 * @see #setValue(Literal)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getDataPropertyAssertion_Value()
	 * @model containment="true" required="true" ordered="false"
	 * @generated
	 */
	Literal getValue();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion#getValue <em>Value</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Value</em>' containment reference.
	 * @see #getValue()
	 * @generated
	 */
	void setValue(Literal value);

} // DataPropertyAssertion
