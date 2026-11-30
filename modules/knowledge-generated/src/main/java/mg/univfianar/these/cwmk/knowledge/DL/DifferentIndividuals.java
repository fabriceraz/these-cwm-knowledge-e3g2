/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL;

import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Different Individuals</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.DifferentIndividuals#getIndividuals <em>Individuals</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getDifferentIndividuals()
 * @model
 * @generated
 */
public interface DifferentIndividuals extends ABoxAxiom {
	/**
	 * Returns the value of the '<em><b>Individuals</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.Individual}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Individuals</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.DL.DLPackage#getDifferentIndividuals_Individuals()
	 * @model lower="2" ordered="false"
	 * @generated
	 */
	EList<Individual> getIndividuals();

} // DifferentIndividuals
