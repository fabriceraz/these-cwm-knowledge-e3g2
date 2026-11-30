/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Element</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement#getUri <em>Uri</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntologyElement()
 * @model abstract="true"
 * @generated
 */
public interface OntologyElement extends KnowledgeElement {
	/**
	 * Returns the value of the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Uri</em>' attribute.
	 * @see #setUri(String)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntologyElement_Uri()
	 * @model dataType="CWM.Core.String"
	 * @generated
	 */
	String getUri();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement#getUri <em>Uri</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Uri</em>' attribute.
	 * @see #getUri()
	 * @generated
	 */
	void setUri(String value);

} // OntologyElement
