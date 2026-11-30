/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.impl;

import mg.univfianar.these.cwmk.knowledge.Ontology.AllValuesFrom;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>All Values From</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.AllValuesFromImpl#getAllValuesFrom <em>All Values From</em>}</li>
 * </ul>
 *
 * @generated
 */
public class AllValuesFromImpl extends RestrictionImpl implements AllValuesFrom {
	/**
	 * The cached value of the '{@link #getAllValuesFrom() <em>All Values From</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getAllValuesFrom()
	 * @generated
	 * @ordered
	 */
	protected OntologyElement allValuesFrom;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected AllValuesFromImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return OntologyPackage.Literals.ALL_VALUES_FROM;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public OntologyElement getAllValuesFrom() {
		if (allValuesFrom != null && allValuesFrom.eIsProxy()) {
			InternalEObject oldAllValuesFrom = (InternalEObject)allValuesFrom;
			allValuesFrom = (OntologyElement)eResolveProxy(oldAllValuesFrom);
			if (allValuesFrom != oldAllValuesFrom) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, OntologyPackage.ALL_VALUES_FROM__ALL_VALUES_FROM, oldAllValuesFrom, allValuesFrom));
			}
		}
		return allValuesFrom;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public OntologyElement basicGetAllValuesFrom() {
		return allValuesFrom;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setAllValuesFrom(OntologyElement newAllValuesFrom) {
		OntologyElement oldAllValuesFrom = allValuesFrom;
		allValuesFrom = newAllValuesFrom;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.ALL_VALUES_FROM__ALL_VALUES_FROM, oldAllValuesFrom, allValuesFrom));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case OntologyPackage.ALL_VALUES_FROM__ALL_VALUES_FROM:
				if (resolve) return getAllValuesFrom();
				return basicGetAllValuesFrom();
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
			case OntologyPackage.ALL_VALUES_FROM__ALL_VALUES_FROM:
				setAllValuesFrom((OntologyElement)newValue);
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
			case OntologyPackage.ALL_VALUES_FROM__ALL_VALUES_FROM:
				setAllValuesFrom((OntologyElement)null);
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
			case OntologyPackage.ALL_VALUES_FROM__ALL_VALUES_FROM:
				return allValuesFrom != null;
		}
		return super.eIsSet(featureID);
	}

} //AllValuesFromImpl
