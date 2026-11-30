/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.impl;

import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;
import mg.univfianar.these.cwmk.knowledge.Ontology.SomeValuesFrom;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Some Values From</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.SomeValuesFromImpl#getSomeValuesFrom <em>Some Values From</em>}</li>
 * </ul>
 *
 * @generated
 */
public class SomeValuesFromImpl extends RestrictionImpl implements SomeValuesFrom {
	/**
	 * The cached value of the '{@link #getSomeValuesFrom() <em>Some Values From</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSomeValuesFrom()
	 * @generated
	 * @ordered
	 */
	protected OntologyElement someValuesFrom;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected SomeValuesFromImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return OntologyPackage.Literals.SOME_VALUES_FROM;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public OntologyElement getSomeValuesFrom() {
		if (someValuesFrom != null && someValuesFrom.eIsProxy()) {
			InternalEObject oldSomeValuesFrom = (InternalEObject)someValuesFrom;
			someValuesFrom = (OntologyElement)eResolveProxy(oldSomeValuesFrom);
			if (someValuesFrom != oldSomeValuesFrom) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, OntologyPackage.SOME_VALUES_FROM__SOME_VALUES_FROM, oldSomeValuesFrom, someValuesFrom));
			}
		}
		return someValuesFrom;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public OntologyElement basicGetSomeValuesFrom() {
		return someValuesFrom;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSomeValuesFrom(OntologyElement newSomeValuesFrom) {
		OntologyElement oldSomeValuesFrom = someValuesFrom;
		someValuesFrom = newSomeValuesFrom;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.SOME_VALUES_FROM__SOME_VALUES_FROM, oldSomeValuesFrom, someValuesFrom));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case OntologyPackage.SOME_VALUES_FROM__SOME_VALUES_FROM:
				if (resolve) return getSomeValuesFrom();
				return basicGetSomeValuesFrom();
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
			case OntologyPackage.SOME_VALUES_FROM__SOME_VALUES_FROM:
				setSomeValuesFrom((OntologyElement)newValue);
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
			case OntologyPackage.SOME_VALUES_FROM__SOME_VALUES_FROM:
				setSomeValuesFrom((OntologyElement)null);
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
			case OntologyPackage.SOME_VALUES_FROM__SOME_VALUES_FROM:
				return someValuesFrom != null;
		}
		return super.eIsSet(featureID);
	}

} //SomeValuesFromImpl
