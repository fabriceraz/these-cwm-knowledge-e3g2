/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Cardinality Restriction</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getKind <em>Kind</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getCardinality <em>Cardinality</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getOnClass <em>On Class</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getCardinalityRestriction()
 * @model
 * @generated
 */
public interface CardinalityRestriction extends Restriction {
	/**
	 * Returns the value of the '<em><b>Kind</b></em>' attribute.
	 * The literals are from the enumeration {@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Kind</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind
	 * @see #setKind(CardinalityKind)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getCardinalityRestriction_Kind()
	 * @model required="true"
	 * @generated
	 */
	CardinalityKind getKind();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getKind <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Kind</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind
	 * @see #getKind()
	 * @generated
	 */
	void setKind(CardinalityKind value);

	/**
	 * Returns the value of the '<em><b>Cardinality</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Cardinality</em>' attribute.
	 * @see #setCardinality(Integer)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getCardinalityRestriction_Cardinality()
	 * @model dataType="CWM.Core.Integer" required="true"
	 * @generated
	 */
	Integer getCardinality();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getCardinality <em>Cardinality</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Cardinality</em>' attribute.
	 * @see #getCardinality()
	 * @generated
	 */
	void setCardinality(Integer value);

	/**
	 * Returns the value of the '<em><b>On Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>On Class</em>' reference.
	 * @see #setOnClass(OntologyElement)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getCardinalityRestriction_OnClass()
	 * @model ordered="false"
	 * @generated
	 */
	OntologyElement getOnClass();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction#getOnClass <em>On Class</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>On Class</em>' reference.
	 * @see #getOnClass()
	 * @generated
	 */
	void setOnClass(OntologyElement value);

} // CardinalityRestriction
