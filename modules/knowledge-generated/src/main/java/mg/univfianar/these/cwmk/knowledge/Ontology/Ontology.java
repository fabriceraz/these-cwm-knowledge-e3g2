/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Ontology</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getUri <em>Uri</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getVersionInfo <em>Version Info</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getElement <em>Element</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getAnnotation <em>Annotation</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntology()
 * @model
 * @generated
 */
public interface Ontology extends AnnotatedElement {
	/**
	 * Returns the value of the '<em><b>Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Uri</em>' attribute.
	 * @see #setUri(String)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntology_Uri()
	 * @model dataType="CWM.Core.String" required="true"
	 * @generated
	 */
	String getUri();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getUri <em>Uri</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Uri</em>' attribute.
	 * @see #getUri()
	 * @generated
	 */
	void setUri(String value);

	/**
	 * Returns the value of the '<em><b>Version Info</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Version Info</em>' attribute.
	 * @see #setVersionInfo(String)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntology_VersionInfo()
	 * @model dataType="CWM.Core.String"
	 * @generated
	 */
	String getVersionInfo();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Ontology#getVersionInfo <em>Version Info</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Version Info</em>' attribute.
	 * @see #getVersionInfo()
	 * @generated
	 */
	void setVersionInfo(String value);

	/**
	 * Returns the value of the '<em><b>Element</b></em>' containment reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.KnowledgeElement}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Element</em>' containment reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntology_Element()
	 * @model containment="true" ordered="false"
	 * @generated
	 */
	EList<KnowledgeElement> getElement();

	/**
	 * Returns the value of the '<em><b>Annotation</b></em>' containment reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Annotation</em>' containment reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getOntology_Annotation()
	 * @model containment="true" ordered="false"
	 * @generated
	 */
	EList<Annotation> getAnnotation();

} // Ontology
