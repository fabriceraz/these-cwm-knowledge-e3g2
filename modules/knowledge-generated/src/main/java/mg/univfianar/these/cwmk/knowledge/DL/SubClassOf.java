/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Sub Class Of</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSubClass <em>Sub Class</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSuperClass <em>Super Class</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getSubClassOf()
 * @model
 * @generated
 */
public interface SubClassOf extends TBoxAxiom {
	/**
	 * Returns the value of the '<em><b>Sub Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Sub Class</em>' reference.
	 * @see #setSubClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getSubClassOf_SubClass()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	mg.univfianar.these.cwmk.knowledge.Ontology.Class getSubClass();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSubClass <em>Sub Class</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Sub Class</em>' reference.
	 * @see #getSubClass()
	 * @generated
	 */
	void setSubClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class value);

	/**
	 * Returns the value of the '<em><b>Super Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Super Class</em>' reference.
	 * @see #setSuperClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getSubClassOf_SuperClass()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	mg.univfianar.these.cwmk.knowledge.Ontology.Class getSuperClass();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.SubClassOf#getSuperClass <em>Super Class</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Super Class</em>' reference.
	 * @see #getSuperClass()
	 * @generated
	 */
	void setSuperClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class value);

} // SubClassOf
