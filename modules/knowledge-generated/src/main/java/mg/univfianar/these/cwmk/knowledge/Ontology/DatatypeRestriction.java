/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Datatype Restriction</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getOnDatatype <em>On Datatype</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getFacet <em>Facet</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getDatatypeRestriction()
 * @model
 * @generated
 */
public interface DatatypeRestriction extends DataRange {
	/**
	 * Returns the value of the '<em><b>On Datatype</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>On Datatype</em>' reference.
	 * @see #setOnDatatype(Datatype)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getDatatypeRestriction_OnDatatype()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	Datatype getOnDatatype();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction#getOnDatatype <em>On Datatype</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>On Datatype</em>' reference.
	 * @see #getOnDatatype()
	 * @generated
	 */
	void setOnDatatype(Datatype value);

	/**
	 * Returns the value of the '<em><b>Facet</b></em>' containment reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Facet</em>' containment reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getDatatypeRestriction_Facet()
	 * @model containment="true" required="true" ordered="false"
	 * @generated
	 */
	EList<FacetRestriction> getFacet();

} // DatatypeRestriction
