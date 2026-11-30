/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;

import CWM.Core.ModelElement;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

import mg.univfianar.these.cwmk.knowledge.Ontology.KnowledgeElement;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Correspondence</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getSource <em>Source</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getTarget <em>Target</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getCorrespondence()
 * @model abstract="true"
 * @generated
 */
public interface Correspondence extends AnnotatedElement {
	/**
	 * Returns the value of the '<em><b>Source</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Source</em>' reference.
	 * @see #setSource(ModelElement)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getCorrespondence_Source()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	ModelElement getSource();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getSource <em>Source</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Source</em>' reference.
	 * @see #getSource()
	 * @generated
	 */
	void setSource(ModelElement value);

	/**
	 * Returns the value of the '<em><b>Target</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Target</em>' reference.
	 * @see #setTarget(KnowledgeElement)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getCorrespondence_Target()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	KnowledgeElement getTarget();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence#getTarget <em>Target</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Target</em>' reference.
	 * @see #getTarget()
	 * @generated
	 */
	void setTarget(KnowledgeElement value);

} // Correspondence
