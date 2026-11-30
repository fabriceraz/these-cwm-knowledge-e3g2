/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL.impl;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;
import mg.univfianar.these.cwmk.knowledge.DL.DataPropertyAssertion;

import mg.univfianar.these.cwmk.knowledge.Ontology.DataTypeProperty;
import mg.univfianar.these.cwmk.knowledge.Ontology.Individual;
import mg.univfianar.these.cwmk.knowledge.Ontology.Literal;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Data Property Assertion</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl#getSubject <em>Subject</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl#getProperty <em>Property</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.DataPropertyAssertionImpl#getValue <em>Value</em>}</li>
 * </ul>
 *
 * @generated
 */
public class DataPropertyAssertionImpl extends ABoxAxiomImpl implements DataPropertyAssertion {
	/**
	 * The cached value of the '{@link #getSubject() <em>Subject</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSubject()
	 * @generated
	 * @ordered
	 */
	protected Individual subject;

	/**
	 * The cached value of the '{@link #getProperty() <em>Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getProperty()
	 * @generated
	 * @ordered
	 */
	protected DataTypeProperty property;

	/**
	 * The cached value of the '{@link #getValue() <em>Value</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getValue()
	 * @generated
	 * @ordered
	 */
	protected Literal value;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected DataPropertyAssertionImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return DLPackage.Literals.DATA_PROPERTY_ASSERTION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Individual getSubject() {
		if (subject != null && subject.eIsProxy()) {
			InternalEObject oldSubject = (InternalEObject)subject;
			subject = (Individual)eResolveProxy(oldSubject);
			if (subject != oldSubject) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, DLPackage.DATA_PROPERTY_ASSERTION__SUBJECT, oldSubject, subject));
			}
		}
		return subject;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public Individual basicGetSubject() {
		return subject;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSubject(Individual newSubject) {
		Individual oldSubject = subject;
		subject = newSubject;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.DATA_PROPERTY_ASSERTION__SUBJECT, oldSubject, subject));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public DataTypeProperty getProperty() {
		if (property != null && property.eIsProxy()) {
			InternalEObject oldProperty = (InternalEObject)property;
			property = (DataTypeProperty)eResolveProxy(oldProperty);
			if (property != oldProperty) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, DLPackage.DATA_PROPERTY_ASSERTION__PROPERTY, oldProperty, property));
			}
		}
		return property;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public DataTypeProperty basicGetProperty() {
		return property;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setProperty(DataTypeProperty newProperty) {
		DataTypeProperty oldProperty = property;
		property = newProperty;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.DATA_PROPERTY_ASSERTION__PROPERTY, oldProperty, property));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Literal getValue() {
		return value;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetValue(Literal newValue, NotificationChain msgs) {
		Literal oldValue = value;
		value = newValue;
		if (eNotificationRequired()) {
			ENotificationImpl notification = new ENotificationImpl(this, Notification.SET, DLPackage.DATA_PROPERTY_ASSERTION__VALUE, oldValue, newValue);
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
	public void setValue(Literal newValue) {
		if (newValue != value) {
			NotificationChain msgs = null;
			if (value != null)
				msgs = ((InternalEObject)value).eInverseRemove(this, EOPPOSITE_FEATURE_BASE - DLPackage.DATA_PROPERTY_ASSERTION__VALUE, null, msgs);
			if (newValue != null)
				msgs = ((InternalEObject)newValue).eInverseAdd(this, EOPPOSITE_FEATURE_BASE - DLPackage.DATA_PROPERTY_ASSERTION__VALUE, null, msgs);
			msgs = basicSetValue(newValue, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.DATA_PROPERTY_ASSERTION__VALUE, newValue, newValue));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case DLPackage.DATA_PROPERTY_ASSERTION__VALUE:
				return basicSetValue(null, msgs);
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
			case DLPackage.DATA_PROPERTY_ASSERTION__SUBJECT:
				if (resolve) return getSubject();
				return basicGetSubject();
			case DLPackage.DATA_PROPERTY_ASSERTION__PROPERTY:
				if (resolve) return getProperty();
				return basicGetProperty();
			case DLPackage.DATA_PROPERTY_ASSERTION__VALUE:
				return getValue();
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
			case DLPackage.DATA_PROPERTY_ASSERTION__SUBJECT:
				setSubject((Individual)newValue);
				return;
			case DLPackage.DATA_PROPERTY_ASSERTION__PROPERTY:
				setProperty((DataTypeProperty)newValue);
				return;
			case DLPackage.DATA_PROPERTY_ASSERTION__VALUE:
				setValue((Literal)newValue);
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
			case DLPackage.DATA_PROPERTY_ASSERTION__SUBJECT:
				setSubject((Individual)null);
				return;
			case DLPackage.DATA_PROPERTY_ASSERTION__PROPERTY:
				setProperty((DataTypeProperty)null);
				return;
			case DLPackage.DATA_PROPERTY_ASSERTION__VALUE:
				setValue((Literal)null);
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
			case DLPackage.DATA_PROPERTY_ASSERTION__SUBJECT:
				return subject != null;
			case DLPackage.DATA_PROPERTY_ASSERTION__PROPERTY:
				return property != null;
			case DLPackage.DATA_PROPERTY_ASSERTION__VALUE:
				return value != null;
		}
		return super.eIsSet(featureID);
	}

} //DataPropertyAssertionImpl
