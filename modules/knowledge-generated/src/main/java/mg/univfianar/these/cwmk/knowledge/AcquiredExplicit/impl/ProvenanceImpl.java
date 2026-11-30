/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl;

import CWM.Core.ModelElement;

import java.util.Collection;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.Provenance;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.AnnotatedElementImpl;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectResolvingEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Provenance</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl#getCycle <em>Cycle</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl#getTimestamp <em>Timestamp</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl#getStrategy <em>Strategy</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.ProvenanceImpl#getData <em>Data</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ProvenanceImpl extends AnnotatedElementImpl implements Provenance {
	/**
	 * The default value of the '{@link #getCycle() <em>Cycle</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCycle()
	 * @generated
	 * @ordered
	 */
	protected static final Integer CYCLE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getCycle() <em>Cycle</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCycle()
	 * @generated
	 * @ordered
	 */
	protected Integer cycle = CYCLE_EDEFAULT;

	/**
	 * The default value of the '{@link #getTimestamp() <em>Timestamp</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTimestamp()
	 * @generated
	 * @ordered
	 */
	protected static final String TIMESTAMP_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getTimestamp() <em>Timestamp</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTimestamp()
	 * @generated
	 * @ordered
	 */
	protected String timestamp = TIMESTAMP_EDEFAULT;

	/**
	 * The cached value of the '{@link #getStrategy() <em>Strategy</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getStrategy()
	 * @generated
	 * @ordered
	 */
	protected ModelElement strategy;

	/**
	 * The cached value of the '{@link #getData() <em>Data</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getData()
	 * @generated
	 * @ordered
	 */
	protected EList<ModelElement> data;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ProvenanceImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return AcquiredExplicitPackage.Literals.PROVENANCE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Integer getCycle() {
		return cycle;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setCycle(Integer newCycle) {
		Integer oldCycle = cycle;
		cycle = newCycle;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.PROVENANCE__CYCLE, oldCycle, cycle));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getTimestamp() {
		return timestamp;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setTimestamp(String newTimestamp) {
		String oldTimestamp = timestamp;
		timestamp = newTimestamp;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.PROVENANCE__TIMESTAMP, oldTimestamp, timestamp));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ModelElement getStrategy() {
		if (strategy != null && strategy.eIsProxy()) {
			InternalEObject oldStrategy = (InternalEObject)strategy;
			strategy = (ModelElement)eResolveProxy(oldStrategy);
			if (strategy != oldStrategy) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, AcquiredExplicitPackage.PROVENANCE__STRATEGY, oldStrategy, strategy));
			}
		}
		return strategy;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public ModelElement basicGetStrategy() {
		return strategy;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setStrategy(ModelElement newStrategy) {
		ModelElement oldStrategy = strategy;
		strategy = newStrategy;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.PROVENANCE__STRATEGY, oldStrategy, strategy));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ModelElement> getData() {
		if (data == null) {
			data = new EObjectResolvingEList<ModelElement>(ModelElement.class, this, AcquiredExplicitPackage.PROVENANCE__DATA);
		}
		return data;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case AcquiredExplicitPackage.PROVENANCE__CYCLE:
				return getCycle();
			case AcquiredExplicitPackage.PROVENANCE__TIMESTAMP:
				return getTimestamp();
			case AcquiredExplicitPackage.PROVENANCE__STRATEGY:
				if (resolve) return getStrategy();
				return basicGetStrategy();
			case AcquiredExplicitPackage.PROVENANCE__DATA:
				return getData();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case AcquiredExplicitPackage.PROVENANCE__CYCLE:
				setCycle((Integer)newValue);
				return;
			case AcquiredExplicitPackage.PROVENANCE__TIMESTAMP:
				setTimestamp((String)newValue);
				return;
			case AcquiredExplicitPackage.PROVENANCE__STRATEGY:
				setStrategy((ModelElement)newValue);
				return;
			case AcquiredExplicitPackage.PROVENANCE__DATA:
				getData().clear();
				getData().addAll((Collection<? extends ModelElement>)newValue);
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
			case AcquiredExplicitPackage.PROVENANCE__CYCLE:
				setCycle(CYCLE_EDEFAULT);
				return;
			case AcquiredExplicitPackage.PROVENANCE__TIMESTAMP:
				setTimestamp(TIMESTAMP_EDEFAULT);
				return;
			case AcquiredExplicitPackage.PROVENANCE__STRATEGY:
				setStrategy((ModelElement)null);
				return;
			case AcquiredExplicitPackage.PROVENANCE__DATA:
				getData().clear();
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
			case AcquiredExplicitPackage.PROVENANCE__CYCLE:
				return CYCLE_EDEFAULT == null ? cycle != null : !CYCLE_EDEFAULT.equals(cycle);
			case AcquiredExplicitPackage.PROVENANCE__TIMESTAMP:
				return TIMESTAMP_EDEFAULT == null ? timestamp != null : !TIMESTAMP_EDEFAULT.equals(timestamp);
			case AcquiredExplicitPackage.PROVENANCE__STRATEGY:
				return strategy != null;
			case AcquiredExplicitPackage.PROVENANCE__DATA:
				return data != null && !data.isEmpty();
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
		result.append(" (cycle: ");
		result.append(cycle);
		result.append(", timestamp: ");
		result.append(timestamp);
		result.append(')');
		return result.toString();
	}

} //ProvenanceImpl
