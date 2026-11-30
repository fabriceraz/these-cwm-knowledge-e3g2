/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Object Property</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getTransitive <em>Transitive</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getSymmetric <em>Symmetric</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getInverseFunctional <em>Inverse Functional</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getObjectProperty()
 * @model
 * @generated
 */
public interface ObjectProperty extends Property {
	/**
	 * Returns the value of the '<em><b>Transitive</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Transitive</em>' attribute.
	 * @see #setTransitive(Boolean)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getObjectProperty_Transitive()
	 * @model dataType="CWM.Core.Boolean"
	 * @generated
	 */
	Boolean getTransitive();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getTransitive <em>Transitive</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Transitive</em>' attribute.
	 * @see #getTransitive()
	 * @generated
	 */
	void setTransitive(Boolean value);

	/**
	 * Returns the value of the '<em><b>Symmetric</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Symmetric</em>' attribute.
	 * @see #setSymmetric(Boolean)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getObjectProperty_Symmetric()
	 * @model dataType="CWM.Core.Boolean"
	 * @generated
	 */
	Boolean getSymmetric();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getSymmetric <em>Symmetric</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Symmetric</em>' attribute.
	 * @see #getSymmetric()
	 * @generated
	 */
	void setSymmetric(Boolean value);

	/**
	 * Returns the value of the '<em><b>Inverse Functional</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Inverse Functional</em>' attribute.
	 * @see #setInverseFunctional(Boolean)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getObjectProperty_InverseFunctional()
	 * @model dataType="CWM.Core.Boolean"
	 * @generated
	 */
	Boolean getInverseFunctional();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty#getInverseFunctional <em>Inverse Functional</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Inverse Functional</em>' attribute.
	 * @see #getInverseFunctional()
	 * @generated
	 */
	void setInverseFunctional(Boolean value);

} // ObjectProperty
