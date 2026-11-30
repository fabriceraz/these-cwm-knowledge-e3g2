/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Equivalent Classes</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.EquivalentClasses#getClasses <em>Classes</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getEquivalentClasses()
 * @model
 * @generated
 */
public interface EquivalentClasses extends TBoxAxiom {
	/**
	 * Returns the value of the '<em><b>Classes</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.Class}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Classes</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getEquivalentClasses_Classes()
	 * @model lower="2" ordered="false"
	 * @generated
	 */
	EList<mg.univfianar.these.cwmk.knowledge.Ontology.Class> getClasses();

} // EquivalentClasses
