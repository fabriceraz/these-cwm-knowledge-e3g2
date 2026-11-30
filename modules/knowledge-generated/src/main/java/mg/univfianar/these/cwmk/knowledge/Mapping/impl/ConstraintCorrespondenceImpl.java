/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping.impl;

import mg.univfianar.these.cwmk.knowledge.Mapping.ConstraintCorrespondence;
import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Constraint Correspondence</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.ConstraintCorrespondenceImpl#getLastCheck <em>Last Check</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.ConstraintCorrespondenceImpl#getViolations <em>Violations</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ConstraintCorrespondenceImpl extends CorrespondenceImpl implements ConstraintCorrespondence {
	/**
	 * The default value of the '{@link #getLastCheck() <em>Last Check</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getLastCheck()
	 * @generated
	 * @ordered
	 */
	protected static final String LAST_CHECK_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getLastCheck() <em>Last Check</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getLastCheck()
	 * @generated
	 * @ordered
	 */
	protected String lastCheck = LAST_CHECK_EDEFAULT;

	/**
	 * The default value of the '{@link #getViolations() <em>Violations</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getViolations()
	 * @generated
	 * @ordered
	 */
	protected static final Integer VIOLATIONS_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getViolations() <em>Violations</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getViolations()
	 * @generated
	 * @ordered
	 */
	protected Integer violations = VIOLATIONS_EDEFAULT;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ConstraintCorrespondenceImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return MappingPackage.Literals.CONSTRAINT_CORRESPONDENCE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getLastCheck() {
		return lastCheck;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setLastCheck(String newLastCheck) {
		String oldLastCheck = lastCheck;
		lastCheck = newLastCheck;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, MappingPackage.CONSTRAINT_CORRESPONDENCE__LAST_CHECK, oldLastCheck, lastCheck));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Integer getViolations() {
		return violations;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setViolations(Integer newViolations) {
		Integer oldViolations = violations;
		violations = newViolations;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, MappingPackage.CONSTRAINT_CORRESPONDENCE__VIOLATIONS, oldViolations, violations));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__LAST_CHECK:
				return getLastCheck();
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__VIOLATIONS:
				return getViolations();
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
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__LAST_CHECK:
				setLastCheck((String)newValue);
				return;
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__VIOLATIONS:
				setViolations((Integer)newValue);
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
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__LAST_CHECK:
				setLastCheck(LAST_CHECK_EDEFAULT);
				return;
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__VIOLATIONS:
				setViolations(VIOLATIONS_EDEFAULT);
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
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__LAST_CHECK:
				return LAST_CHECK_EDEFAULT == null ? lastCheck != null : !LAST_CHECK_EDEFAULT.equals(lastCheck);
			case MappingPackage.CONSTRAINT_CORRESPONDENCE__VIOLATIONS:
				return VIOLATIONS_EDEFAULT == null ? violations != null : !VIOLATIONS_EDEFAULT.equals(violations);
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
		result.append(" (lastCheck: ");
		result.append(lastCheck);
		result.append(", violations: ");
		result.append(violations);
		result.append(')');
		return result.toString();
	}

} //ConstraintCorrespondenceImpl
