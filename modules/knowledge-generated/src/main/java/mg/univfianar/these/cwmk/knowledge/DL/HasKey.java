/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.Property;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Has Key</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.HasKey#getKeyClass <em>Key Class</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.HasKey#getProperties <em>Properties</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getHasKey()
 * @model
 * @generated
 */
public interface HasKey extends TBoxAxiom {
	/**
	 * Returns the value of the '<em><b>Key Class</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Key Class</em>' reference.
	 * @see #setKeyClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getHasKey_KeyClass()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	mg.univfianar.these.cwmk.knowledge.Ontology.Class getKeyClass();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.HasKey#getKeyClass <em>Key Class</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Key Class</em>' reference.
	 * @see #getKeyClass()
	 * @generated
	 */
	void setKeyClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class value);

	/**
	 * Returns the value of the '<em><b>Properties</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.Property}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Properties</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getHasKey_Properties()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	EList<Property> getProperties();

} // HasKey
