/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Complement</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Complement#getOperand <em>Operand</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getComplement()
 * @model
 * @generated
 */
public interface Complement extends BooleanCombination {
	/**
	 * Returns the value of the '<em><b>Operand</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Operand</em>' reference.
	 * @see #setOperand(mg.univfianar.these.cwmk.knowledge.Ontology.Class)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getComplement_Operand()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	mg.univfianar.these.cwmk.knowledge.Ontology.Class getOperand();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Complement#getOperand <em>Operand</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Operand</em>' reference.
	 * @see #getOperand()
	 * @generated
	 */
	void setOperand(mg.univfianar.these.cwmk.knowledge.Ontology.Class value);

} // Complement
