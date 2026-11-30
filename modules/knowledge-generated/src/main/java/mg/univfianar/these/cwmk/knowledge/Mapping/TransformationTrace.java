/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;

import CWM.Core.ModelElement;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.AnnotatedElement;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Transformation Trace</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getTimestamp <em>Timestamp</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOperation <em>Operation</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getInputs <em>Inputs</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOutputs <em>Outputs</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getProduced <em>Produced</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTransformationTrace()
 * @model
 * @generated
 */
public interface TransformationTrace extends AnnotatedElement {
	/**
	 * Returns the value of the '<em><b>Timestamp</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Timestamp</em>' attribute.
	 * @see #setTimestamp(String)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTransformationTrace_Timestamp()
	 * @model dataType="CWM.Core.Time" required="true"
	 * @generated
	 */
	String getTimestamp();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getTimestamp <em>Timestamp</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Timestamp</em>' attribute.
	 * @see #getTimestamp()
	 * @generated
	 */
	void setTimestamp(String value);

	/**
	 * Returns the value of the '<em><b>Operation</b></em>' attribute.
	 * The literals are from the enumeration {@link mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Operation</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind
	 * @see #setOperation(TraceKind)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTransformationTrace_Operation()
	 * @model required="true"
	 * @generated
	 */
	TraceKind getOperation();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace#getOperation <em>Operation</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Operation</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind
	 * @see #getOperation()
	 * @generated
	 */
	void setOperation(TraceKind value);

	/**
	 * Returns the value of the '<em><b>Inputs</b></em>' reference list.
	 * The list contents are of type {@link CWM.Core.ModelElement}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Inputs</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTransformationTrace_Inputs()
	 * @model ordered="false"
	 * @generated
	 */
	EList<ModelElement> getInputs();

	/**
	 * Returns the value of the '<em><b>Outputs</b></em>' reference list.
	 * The list contents are of type {@link CWM.Core.ModelElement}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Outputs</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTransformationTrace_Outputs()
	 * @model ordered="false"
	 * @generated
	 */
	EList<ModelElement> getOutputs();

	/**
	 * Returns the value of the '<em><b>Produced</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Produced</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTransformationTrace_Produced()
	 * @model ordered="false"
	 * @generated
	 */
	EList<Correspondence> getProduced();

} // TransformationTrace
