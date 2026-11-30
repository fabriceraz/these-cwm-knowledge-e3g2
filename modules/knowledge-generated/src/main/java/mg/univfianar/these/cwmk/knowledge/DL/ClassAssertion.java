/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Class Assertion</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getIndividual <em>Individual</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getType <em>Type</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getClassAssertion()
 * @model
 * @generated
 */
public interface ClassAssertion extends ABoxAxiom {
	/**
	 * Returns the value of the '<em><b>Individual</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Individual</em>' reference.
	 * @see #setIndividual(Individual)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getClassAssertion_Individual()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Individual getIndividual();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getIndividual <em>Individual</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Individual</em>' reference.
	 * @see #getIndividual()
	 * @generated
	 */
	void setIndividual(Individual value);

	/**
	 * Returns the value of the '<em><b>Type</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Type</em>' reference.
	 * @see #setType(mg.univfianar.these.cwmk.knowledge.Ontology.Class)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getClassAssertion_Type()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	mg.univfianar.these.cwmk.knowledge.Ontology.Class getType();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.ClassAssertion#getType <em>Type</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Type</em>' reference.
	 * @see #getType()
	 * @generated
	 */
	void setType(mg.univfianar.these.cwmk.knowledge.Ontology.Class value);

} // ClassAssertion
