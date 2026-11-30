/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.impl;

import mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Object Property</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl#getTransitive <em>Transitive</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl#getSymmetric <em>Symmetric</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.ObjectPropertyImpl#getInverseFunctional <em>Inverse Functional</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ObjectPropertyImpl extends PropertyImpl implements ObjectProperty {
	/**
	 * The default value of the '{@link #getTransitive() <em>Transitive</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTransitive()
	 * @generated
	 * @ordered
	 */
	protected static final Boolean TRANSITIVE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getTransitive() <em>Transitive</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTransitive()
	 * @generated
	 * @ordered
	 */
	protected Boolean transitive = TRANSITIVE_EDEFAULT;

	/**
	 * The default value of the '{@link #getSymmetric() <em>Symmetric</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSymmetric()
	 * @generated
	 * @ordered
	 */
	protected static final Boolean SYMMETRIC_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getSymmetric() <em>Symmetric</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSymmetric()
	 * @generated
	 * @ordered
	 */
	protected Boolean symmetric = SYMMETRIC_EDEFAULT;

	/**
	 * The default value of the '{@link #getInverseFunctional() <em>Inverse Functional</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getInverseFunctional()
	 * @generated
	 * @ordered
	 */
	protected static final Boolean INVERSE_FUNCTIONAL_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getInverseFunctional() <em>Inverse Functional</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getInverseFunctional()
	 * @generated
	 * @ordered
	 */
	protected Boolean inverseFunctional = INVERSE_FUNCTIONAL_EDEFAULT;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ObjectPropertyImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return OntologyPackage.Literals.OBJECT_PROPERTY;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Boolean getTransitive() {
		return transitive;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setTransitive(Boolean newTransitive) {
		Boolean oldTransitive = transitive;
		transitive = newTransitive;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.OBJECT_PROPERTY__TRANSITIVE, oldTransitive, transitive));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Boolean getSymmetric() {
		return symmetric;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSymmetric(Boolean newSymmetric) {
		Boolean oldSymmetric = symmetric;
		symmetric = newSymmetric;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.OBJECT_PROPERTY__SYMMETRIC, oldSymmetric, symmetric));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Boolean getInverseFunctional() {
		return inverseFunctional;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setInverseFunctional(Boolean newInverseFunctional) {
		Boolean oldInverseFunctional = inverseFunctional;
		inverseFunctional = newInverseFunctional;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.OBJECT_PROPERTY__INVERSE_FUNCTIONAL, oldInverseFunctional, inverseFunctional));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case OntologyPackage.OBJECT_PROPERTY__TRANSITIVE:
				return getTransitive();
			case OntologyPackage.OBJECT_PROPERTY__SYMMETRIC:
				return getSymmetric();
			case OntologyPackage.OBJECT_PROPERTY__INVERSE_FUNCTIONAL:
				return getInverseFunctional();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case OntologyPackage.OBJECT_PROPERTY__TRANSITIVE:
				setTransitive((Boolean)newValue);
				return;
			case OntologyPackage.OBJECT_PROPERTY__SYMMETRIC:
				setSymmetric((Boolean)newValue);
				return;
			case OntologyPackage.OBJECT_PROPERTY__INVERSE_FUNCTIONAL:
				setInverseFunctional((Boolean)newValue);
				return;
		}
		super.eSet(featureID, newValue);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eUnset(int featureID) {
		switch (featureID) {
			case OntologyPackage.OBJECT_PROPERTY__TRANSITIVE:
				setTransitive(TRANSITIVE_EDEFAULT);
				return;
			case OntologyPackage.OBJECT_PROPERTY__SYMMETRIC:
				setSymmetric(SYMMETRIC_EDEFAULT);
				return;
			case OntologyPackage.OBJECT_PROPERTY__INVERSE_FUNCTIONAL:
				setInverseFunctional(INVERSE_FUNCTIONAL_EDEFAULT);
				return;
		}
		super.eUnset(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean eIsSet(int featureID) {
		switch (featureID) {
			case OntologyPackage.OBJECT_PROPERTY__TRANSITIVE:
				return TRANSITIVE_EDEFAULT == null ? transitive != null : !TRANSITIVE_EDEFAULT.equals(transitive);
			case OntologyPackage.OBJECT_PROPERTY__SYMMETRIC:
				return SYMMETRIC_EDEFAULT == null ? symmetric != null : !SYMMETRIC_EDEFAULT.equals(symmetric);
			case OntologyPackage.OBJECT_PROPERTY__INVERSE_FUNCTIONAL:
				return INVERSE_FUNCTIONAL_EDEFAULT == null ? inverseFunctional != null : !INVERSE_FUNCTIONAL_EDEFAULT.equals(inverseFunctional);
		}
		return super.eIsSet(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		if (eIsProxy()) return super.toString();

		StringBuilder result = new StringBuilder(super.toString());
		result.append(" (transitive: ");
		result.append(transitive);
		result.append(", symmetric: ");
		result.append(symmetric);
		result.append(", inverseFunctional: ");
		result.append(inverseFunctional);
		result.append(')');
		return result.toString();
	}

} //ObjectPropertyImpl
