/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Annotation</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getSubject <em>Subject</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getProperty <em>Property</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValue <em>Value</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValueUri <em>Value Uri</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getAnnotation()
 * @model
 * @generated
 */
public interface Annotation extends AnnotatedElement {
	/**
	 * Returns the value of the '<em><b>Subject</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Subject</em>' reference.
	 * @see #setSubject(AnnotatedElement)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getAnnotation_Subject()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	AnnotatedElement getSubject();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getSubject <em>Subject</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Subject</em>' reference.
	 * @see #getSubject()
	 * @generated
	 */
	void setSubject(AnnotatedElement value);

	/**
	 * Returns the value of the '<em><b>Property</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Property</em>' reference.
	 * @see #setProperty(AnnotationProperty)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getAnnotation_Property()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	AnnotationProperty getProperty();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getProperty <em>Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Property</em>' reference.
	 * @see #getProperty()
	 * @generated
	 */
	void setProperty(AnnotationProperty value);

	/**
	 * Returns the value of the '<em><b>Value</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Value</em>' containment reference.
	 * @see #setValue(Literal)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getAnnotation_Value()
	 * @model containment="true" ordered="false"
	 * @generated
	 */
	Literal getValue();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValue <em>Value</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Value</em>' containment reference.
	 * @see #getValue()
	 * @generated
	 */
	void setValue(Literal value);

	/**
	 * Returns the value of the '<em><b>Value Uri</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Value Uri</em>' attribute.
	 * @see #setValueUri(String)
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getAnnotation_ValueUri()
	 * @model dataType="CWM.Core.String"
	 * @generated
	 */
	String getValueUri();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Ontology.Annotation#getValueUri <em>Value Uri</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Value Uri</em>' attribute.
	 * @see #getValueUri()
	 * @generated
	 */
	void setValueUri(String value);

} // Annotation
