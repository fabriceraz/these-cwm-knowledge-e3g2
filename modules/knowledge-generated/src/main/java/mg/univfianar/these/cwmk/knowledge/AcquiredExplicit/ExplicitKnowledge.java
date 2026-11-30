/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Explicit Knowledge</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getAuthor <em>Author</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getSource <em>Source</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getExplicitKnowledge()
 * @model
 * @generated
 */
public interface ExplicitKnowledge extends KnowledgeUnit {
	/**
	 * Returns the value of the '<em><b>Author</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Author</em>' attribute.
	 * @see #setAuthor(String)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getExplicitKnowledge_Author()
	 * @model dataType="CWM.Core.String"
	 * @generated
	 */
	String getAuthor();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getAuthor <em>Author</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Author</em>' attribute.
	 * @see #getAuthor()
	 * @generated
	 */
	void setAuthor(String value);

	/**
	 * Returns the value of the '<em><b>Source</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Source</em>' attribute.
	 * @see #setSource(String)
	 * @see mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage#getExplicitKnowledge_Source()
	 * @model dataType="CWM.Core.String"
	 * @generated
	 */
	String getSource();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.ExplicitKnowledge#getSource <em>Source</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Source</em>' attribute.
	 * @see #getSource()
	 * @generated
	 */
	void setSource(String value);

} // ExplicitKnowledge
