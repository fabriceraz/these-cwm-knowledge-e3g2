/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Constraint Correspondence</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getLastCheck <em>Last Check</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getViolations <em>Violations</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getConstraintCorrespondence()
 * @model
 * @generated
 */
public interface ConstraintCorrespondence extends Correspondence {
	/**
	 * Returns the value of the '<em><b>Last Check</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Last Check</em>' attribute.
	 * @see #setLastCheck(String)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getConstraintCorrespondence_LastCheck()
	 * @model dataType="CWM.Core.Time"
	 * @generated
	 */
	String getLastCheck();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getLastCheck <em>Last Check</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Last Check</em>' attribute.
	 * @see #getLastCheck()
	 * @generated
	 */
	void setLastCheck(String value);

	/**
	 * Returns the value of the '<em><b>Violations</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Violations</em>' attribute.
	 * @see #setViolations(Integer)
	 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getConstraintCorrespondence_Violations()
	 * @model dataType="CWM.Core.Integer"
	 * @generated
	 */
	Integer getViolations();

	/**
	 * Sets the value of the '{@link mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence#getViolations <em>Violations</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Violations</em>' attribute.
	 * @see #getViolations()
	 * @generated
	 */
	void setViolations(Integer value);

} // ConstraintCorrespondence
