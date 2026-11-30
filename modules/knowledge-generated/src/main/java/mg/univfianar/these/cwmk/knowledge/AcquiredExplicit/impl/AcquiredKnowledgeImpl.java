/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredKnowledge;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeStatus;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Acquired Knowledge</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl#getConfidence <em>Confidence</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl#getSupport <em>Support</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl#getStatus <em>Status</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.AcquiredKnowledgeImpl#getProvenance <em>Provenance</em>}</li>
 * </ul>
 *
 * @generated
 */
public class AcquiredKnowledgeImpl extends KnowledgeUnitImpl implements AcquiredKnowledge {
	/**
	 * The default value of the '{@link #getConfidence() <em>Confidence</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getConfidence()
	 * @generated
	 * @ordered
	 */
	protected static final Float CONFIDENCE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getConfidence() <em>Confidence</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getConfidence()
	 * @generated
	 * @ordered
	 */
	protected Float confidence = CONFIDENCE_EDEFAULT;

	/**
	 * The default value of the '{@link #getSupport() <em>Support</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSupport()
	 * @generated
	 * @ordered
	 */
	protected static final Float SUPPORT_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getSupport() <em>Support</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSupport()
	 * @generated
	 * @ordered
	 */
	protected Float support = SUPPORT_EDEFAULT;

	/**
	 * The default value of the '{@link #getStatus() <em>Status</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getStatus()
	 * @generated
	 * @ordered
	 */
	protected static final KnowledgeStatus STATUS_EDEFAULT = KnowledgeStatus.TENTATIVE;

	/**
	 * The cached value of the '{@link #getStatus() <em>Status</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getStatus()
	 * @generated
	 * @ordered
	 */
	protected KnowledgeStatus status = STATUS_EDEFAULT;

	/**
	 * The cached value of the '{@link #getProvenance() <em>Provenance</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getProvenance()
	 * @generated
	 * @ordered
	 */
	protected Provenance provenance;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected AcquiredKnowledgeImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return AcquiredExplicitPackage.Literals.ACQUIRED_KNOWLEDGE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Float getConfidence() {
		return confidence;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setConfidence(Float newConfidence) {
		Float oldConfidence = confidence;
		confidence = newConfidence;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__CONFIDENCE, oldConfidence, confidence));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Float getSupport() {
		return support;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSupport(Float newSupport) {
		Float oldSupport = support;
		support = newSupport;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__SUPPORT, oldSupport, support));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public KnowledgeStatus getStatus() {
		return status;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setStatus(KnowledgeStatus newStatus) {
		KnowledgeStatus oldStatus = status;
		status = newStatus == null ? STATUS_EDEFAULT : newStatus;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__STATUS, oldStatus, status));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Provenance getProvenance() {
		return provenance;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetProvenance(Provenance newProvenance, NotificationChain msgs) {
		Provenance oldProvenance = provenance;
		provenance = newProvenance;
		if (eNotificationRequired()) {
			ENotificationImpl notification = new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE, oldProvenance, newProvenance);
			if (msgs == null) msgs = notification; else msgs.add(notification);
		}
		return msgs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setProvenance(Provenance newProvenance) {
		if (newProvenance != provenance) {
			NotificationChain msgs = null;
			if (provenance != null)
				msgs = ((InternalEObject)provenance).eInverseRemove(this, EOPPOSITE_FEATURE_BASE - AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE, null, msgs);
			if (newProvenance != null)
				msgs = ((InternalEObject)newProvenance).eInverseAdd(this, EOPPOSITE_FEATURE_BASE - AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE, null, msgs);
			msgs = basicSetProvenance(newProvenance, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE, newProvenance, newProvenance));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE:
				return basicSetProvenance(null, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__CONFIDENCE:
				return getConfidence();
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__SUPPORT:
				return getSupport();
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__STATUS:
				return getStatus();
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE:
				return getProvenance();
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
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__CONFIDENCE:
				setConfidence((Float)newValue);
				return;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__SUPPORT:
				setSupport((Float)newValue);
				return;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__STATUS:
				setStatus((KnowledgeStatus)newValue);
				return;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE:
				setProvenance((Provenance)newValue);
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
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__CONFIDENCE:
				setConfidence(CONFIDENCE_EDEFAULT);
				return;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__SUPPORT:
				setSupport(SUPPORT_EDEFAULT);
				return;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__STATUS:
				setStatus(STATUS_EDEFAULT);
				return;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE:
				setProvenance((Provenance)null);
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
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__CONFIDENCE:
				return CONFIDENCE_EDEFAULT == null ? confidence != null : !CONFIDENCE_EDEFAULT.equals(confidence);
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__SUPPORT:
				return SUPPORT_EDEFAULT == null ? support != null : !SUPPORT_EDEFAULT.equals(support);
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__STATUS:
				return status != STATUS_EDEFAULT;
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE__PROVENANCE:
				return provenance != null;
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
		result.append(" (confidence: ");
		result.append(confidence);
		result.append(", support: ");
		result.append(support);
		result.append(", status: ");
		result.append(status);
		result.append(')');
		return result.toString();
	}

} //AcquiredKnowledgeImpl
