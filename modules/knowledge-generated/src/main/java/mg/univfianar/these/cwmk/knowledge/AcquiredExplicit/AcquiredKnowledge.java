/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Acquired Knowledge</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getConfidence <em>Confidence</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getSupport <em>Support</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getStatus <em>Status</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getProvenance <em>Provenance</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getAcquiredKnowledge()
 * @model
 * @generated
 */
public interface AcquiredKnowledge extends KnowledgeUnit {
	/**
	 * Returns the value of the '<em><b>Confidence</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Confidence</em>' attribute.
	 * @see #setConfidence(Float)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getAcquiredKnowledge_Confidence()
	 * @model dataType="CWM.Core.Float" required="true"
	 * @generated
	 */
	Float getConfidence();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getConfidence <em>Confidence</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Confidence</em>' attribute.
	 * @see #getConfidence()
	 * @generated
	 */
	void setConfidence(Float value);

	/**
	 * Returns the value of the '<em><b>Support</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Support</em>' attribute.
	 * @see #setSupport(Float)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getAcquiredKnowledge_Support()
	 * @model dataType="CWM.Core.Float"
	 * @generated
	 */
	Float getSupport();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getSupport <em>Support</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Support</em>' attribute.
	 * @see #getSupport()
	 * @generated
	 */
	void setSupport(Float value);

	/**
	 * Returns the value of the '<em><b>Status</b></em>' attribute.
	 * The literals are from the enumeration {@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Status</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus
	 * @see #setStatus(KnowledgeStatus)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getAcquiredKnowledge_Status()
	 * @model required="true"
	 * @generated
	 */
	KnowledgeStatus getStatus();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getStatus <em>Status</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Status</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus
	 * @see #getStatus()
	 * @generated
	 */
	void setStatus(KnowledgeStatus value);

	/**
	 * Returns the value of the '<em><b>Provenance</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Provenance</em>' containment reference.
	 * @see #setProvenance(Provenance)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getAcquiredKnowledge_Provenance()
	 * @model containment="true" required="true" ordered="false"
	 * @generated
	 */
	Provenance getProvenance();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge#getProvenance <em>Provenance</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Provenance</em>' containment reference.
	 * @see #getProvenance()
	 * @generated
	 */
	void setProvenance(Provenance value);

} // AcquiredKnowledge
