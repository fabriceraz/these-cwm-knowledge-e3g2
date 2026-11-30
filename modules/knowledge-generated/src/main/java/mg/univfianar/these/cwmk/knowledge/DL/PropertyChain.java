/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Property Chain</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getProperties <em>Properties</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getSuperProperty <em>Super Property</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getPropertyChain()
 * @model
 * @generated
 */
public interface PropertyChain extends TBoxAxiom {
	/**
	 * Returns the value of the '<em><b>Properties</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Properties</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getPropertyChain_Properties()
	 * @model lower="2"
	 * @generated
	 */
	EList<ObjectProperty> getProperties();

	/**
	 * Returns the value of the '<em><b>Super Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Super Property</em>' reference.
	 * @see #setSuperProperty(ObjectProperty)
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getPropertyChain_SuperProperty()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	ObjectProperty getSuperProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.DL.PropertyChain#getSuperProperty <em>Super Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Super Property</em>' reference.
	 * @see #getSuperProperty()
	 * @generated
	 */
	void setSuperProperty(ObjectProperty value);

} // PropertyChain
