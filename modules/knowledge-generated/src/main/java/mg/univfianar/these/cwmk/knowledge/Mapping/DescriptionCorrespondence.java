/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Description Correspondence</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence#getAlignment <em>Alignment</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getDescriptionCorrespondence()
 * @model
 * @generated
 */
public interface DescriptionCorrespondence extends Correspondence {
	/**
	 * Returns the value of the '<em><b>Alignment</b></em>' attribute.
	 * The literals are from the enumeration {@link mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Alignment</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree
	 * @see #setAlignment(AlignmentDegree)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getDescriptionCorrespondence_Alignment()
	 * @model required="true"
	 * @generated
	 */
	AlignmentDegree getAlignment();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.DescriptionCorrespondence#getAlignment <em>Alignment</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Alignment</em>' attribute.
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.AlignmentDegree
	 * @see #getAlignment()
	 * @generated
	 */
	void setAlignment(AlignmentDegree value);

} // DescriptionCorrespondence
