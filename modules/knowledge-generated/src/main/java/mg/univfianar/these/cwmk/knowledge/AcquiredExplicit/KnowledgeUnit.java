/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

import mg.univfianar.these.cwmk.knowledge.DL.Axiom;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Knowledge Unit</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getKind <em>Kind</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getContent <em>Content</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getKnowledgeUnit()
 * @model abstract="true"
 * @generated
 */
public interface KnowledgeUnit extends AnnotatedElement {
	/**
	 * Returns the value of the '<em><b>Kind</b></em>' attribute.
	 * The literals are from the enumeration {@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Kind</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind
	 * @see #setKind(KnowledgeKind)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getKnowledgeUnit_Kind()
	 * @model required="true"
	 * @generated
	 */
	KnowledgeKind getKind();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit#getKind <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Kind</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind
	 * @see #getKind()
	 * @generated
	 */
	void setKind(KnowledgeKind value);

	/**
	 * Returns the value of the '<em><b>Content</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.DL.Axiom}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Content</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getKnowledgeUnit_Content()
	 * @model ordered="false"
	 * @generated
	 */
	EList<Axiom> getContent();

} // KnowledgeUnit
