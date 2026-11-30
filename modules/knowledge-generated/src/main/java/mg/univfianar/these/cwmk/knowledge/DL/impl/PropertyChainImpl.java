/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL.impl;

import java.util.Collection;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;
import mg.univfianar.these.cwmk.knowledge.DL.PropertyChain;

import mg.univfianar.these.cwmk.knowledge.Ontology.ObjectProperty;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectResolvingEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Property Chain</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.PropertyChainImpl#getProperties <em>Properties</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.PropertyChainImpl#getSuperProperty <em>Super Property</em>}</li>
 * </ul>
 *
 * @generated
 */
public class PropertyChainImpl extends TBoxAxiomImpl implements PropertyChain {
	/**
	 * The cached value of the '{@link #getProperties() <em>Properties</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getProperties()
	 * @generated
	 * @ordered
	 */
	protected EList<ObjectProperty> properties;

	/**
	 * The cached value of the '{@link #getSuperProperty() <em>Super Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSuperProperty()
	 * @generated
	 * @ordered
	 */
	protected ObjectProperty superProperty;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected PropertyChainImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return DLPackage.Literals.PROPERTY_CHAIN;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ObjectProperty> getProperties() {
		if (properties == null) {
			properties = new EObjectResolvingEList<ObjectProperty>(ObjectProperty.class, this, DLPackage.PROPERTY_CHAIN__PROPERTIES);
		}
		return properties;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ObjectProperty getSuperProperty() {
		if (superProperty != null && superProperty.eIsProxy()) {
			InternalEObject oldSuperProperty = (InternalEObject)superProperty;
			superProperty = (ObjectProperty)eResolveProxy(oldSuperProperty);
			if (superProperty != oldSuperProperty) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, DLPackage.PROPERTY_CHAIN__SUPER_PROPERTY, oldSuperProperty, superProperty));
			}
		}
		return superProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public ObjectProperty basicGetSuperProperty() {
		return superProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSuperProperty(ObjectProperty newSuperProperty) {
		ObjectProperty oldSuperProperty = superProperty;
		superProperty = newSuperProperty;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.PROPERTY_CHAIN__SUPER_PROPERTY, oldSuperProperty, superProperty));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case DLPackage.PROPERTY_CHAIN__PROPERTIES:
				return getProperties();
			case DLPackage.PROPERTY_CHAIN__SUPER_PROPERTY:
				if (resolve) return getSuperProperty();
				return basicGetSuperProperty();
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
			case DLPackage.PROPERTY_CHAIN__PROPERTIES:
				getProperties().clear();
				getProperties().addAll((Collection<? extends ObjectProperty>)newValue);
				return;
			case DLPackage.PROPERTY_CHAIN__SUPER_PROPERTY:
				setSuperProperty((ObjectProperty)newValue);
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
			case DLPackage.PROPERTY_CHAIN__PROPERTIES:
				getProperties().clear();
				return;
			case DLPackage.PROPERTY_CHAIN__SUPER_PROPERTY:
				setSuperProperty((ObjectProperty)null);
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
			case DLPackage.PROPERTY_CHAIN__PROPERTIES:
				return properties != null && !properties.isEmpty();
			case DLPackage.PROPERTY_CHAIN__SUPER_PROPERTY:
				return superProperty != null;
		}
		return super.eIsSet(featureID);
	}

} //PropertyChainImpl
