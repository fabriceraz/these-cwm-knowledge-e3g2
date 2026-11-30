/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Restriction</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Restriction#getOnProperty <em>On Property</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getRestriction()
 * @model abstract="true"
 * @generated
 */
public interface Restriction extends mg.univfianar.these.cwmk.knowledge.Ontology.Class {
	/**
	 * Returns the value of the '<em><b>On Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>On Property</em>' reference.
	 * @see #setOnProperty(Property)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getRestriction_OnProperty()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Property getOnProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Restriction#getOnProperty <em>On Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>On Property</em>' reference.
	 * @see #getOnProperty()
	 * @generated
	 */
	void setOnProperty(Property value);

} // Restriction
