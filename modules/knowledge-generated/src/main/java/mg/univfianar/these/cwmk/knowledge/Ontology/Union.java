/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Union</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.Union#getOperand <em>Operand</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getUnion()
 * @model
 * @generated
 */
public interface Union extends BooleanCombination {
	/**
	 * Returns the value of the '<em><b>Operand</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.Class}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Operand</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getUnion_Operand()
	 * @model lower="2" ordered="false"
	 * @generated
	 */
	EList<mg.univfianar.these.cwmk.knowledge.Ontology.Class> getOperand();

} // Union
