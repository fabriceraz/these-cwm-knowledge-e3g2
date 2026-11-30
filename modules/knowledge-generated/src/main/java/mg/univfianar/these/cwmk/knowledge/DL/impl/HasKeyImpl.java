/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL.impl;

import java.util.Collection;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;
import mg.univfianar.these.cwmk.knowledge.DL.HasKey;

import mg.univfianar.these.cwmk.knowledge.Ontology.Property;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectResolvingEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Has Key</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.HasKeyImpl#getKeyClass <em>Key Class</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.HasKeyImpl#getProperties <em>Properties</em>}</li>
 * </ul>
 *
 * @generated
 */
public class HasKeyImpl extends TBoxAxiomImpl implements HasKey {
	/**
	 * The cached value of the '{@link #getKeyClass() <em>Key Class</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKeyClass()
	 * @generated
	 * @ordered
	 */
	protected mg.univfianar.these.cwmk.knowledge.Ontology.Class keyClass;

	/**
	 * The cached value of the '{@link #getProperties() <em>Properties</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getProperties()
	 * @generated
	 * @ordered
	 */
	protected EList<Property> properties;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected HasKeyImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return DLPackage.Literals.HAS_KEY;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public mg.univfianar.these.cwmk.knowledge.Ontology.Class getKeyClass() {
		if (keyClass != null && keyClass.eIsProxy()) {
			InternalEObject oldKeyClass = (InternalEObject)keyClass;
			keyClass = (mg.univfianar.these.cwmk.knowledge.Ontology.Class)eResolveProxy(oldKeyClass);
			if (keyClass != oldKeyClass) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, DLPackage.HAS_KEY__KEY_CLASS, oldKeyClass, keyClass));
			}
		}
		return keyClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public mg.univfianar.these.cwmk.knowledge.Ontology.Class basicGetKeyClass() {
		return keyClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setKeyClass(mg.univfianar.these.cwmk.knowledge.Ontology.Class newKeyClass) {
		mg.univfianar.these.cwmk.knowledge.Ontology.Class oldKeyClass = keyClass;
		keyClass = newKeyClass;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.HAS_KEY__KEY_CLASS, oldKeyClass, keyClass));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Property> getProperties() {
		if (properties == null) {
			properties = new EObjectResolvingEList<Property>(Property.class, this, DLPackage.HAS_KEY__PROPERTIES);
		}
		return properties;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case DLPackage.HAS_KEY__KEY_CLASS:
				if (resolve) return getKeyClass();
				return basicGetKeyClass();
			case DLPackage.HAS_KEY__PROPERTIES:
				return getProperties();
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
			case DLPackage.HAS_KEY__KEY_CLASS:
				setKeyClass((mg.univfianar.these.cwmk.knowledge.Ontology.Class)newValue);
				return;
			case DLPackage.HAS_KEY__PROPERTIES:
				getProperties().clear();
				getProperties().addAll((Collection<? extends Property>)newValue);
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
			case DLPackage.HAS_KEY__KEY_CLASS:
				setKeyClass((mg.univfianar.these.cwmk.knowledge.Ontology.Class)null);
				return;
			case DLPackage.HAS_KEY__PROPERTIES:
				getProperties().clear();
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
			case DLPackage.HAS_KEY__KEY_CLASS:
				return keyClass != null;
			case DLPackage.HAS_KEY__PROPERTIES:
				return properties != null && !properties.isEmpty();
		}
		return super.eIsSet(featureID);
	}

} //HasKeyImpl
