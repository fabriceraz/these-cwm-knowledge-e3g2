/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Enumerated Class</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.EnumeratedClass#getOneOf <em>One Of</em>}</li>
 * </ul>
 *
 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getEnumeratedClass()
 * @model
 * @generated
 */
public interface EnumeratedClass extends mg.univfianar.these.cwmk.knowledge.Ontology.Class {
	/**
	 * Returns the value of the '<em><b>One Of</b></em>' reference list.
	 * The list contents are of type {@link mg.univfianar.these.cwmk.knowledge.Ontology.Individual}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>One Of</em>' reference list.
	 * @see mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage#getEnumeratedClass_OneOf()
	 * @model required="true" ordered="false"
	 * @generated
	 */
	EList<Individual> getOneOf();

} // EnumeratedClass
