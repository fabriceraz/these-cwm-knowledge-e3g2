/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.DL.impl;

import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;
import mg.univfianar.these.cwmk.knowledge.DL.SubPropertyOf;

import mg.univfianar.these.cwmk.knowledge.Ontology.Property;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Sub Property Of</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SubPropertyOfImpl#getSubProperty <em>Sub Property</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.DL.impl.SubPropertyOfImpl#getSuperProperty <em>Super Property</em>}</li>
 * </ul>
 *
 * @generated
 */
public class SubPropertyOfImpl extends TBoxAxiomImpl implements SubPropertyOf {
	/**
	 * The cached value of the '{@link #getSubProperty() <em>Sub Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSubProperty()
	 * @generated
	 * @ordered
	 */
	protected Property subProperty;

	/**
	 * The cached value of the '{@link #getSuperProperty() <em>Super Property</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSuperProperty()
	 * @generated
	 * @ordered
	 */
	protected Property superProperty;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected SubPropertyOfImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return DLPackage.Literals.SUB_PROPERTY_OF;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Property getSubProperty() {
		if (subProperty != null && subProperty.eIsProxy()) {
			InternalEObject oldSubProperty = (InternalEObject)subProperty;
			subProperty = (Property)eResolveProxy(oldSubProperty);
			if (subProperty != oldSubProperty) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, DLPackage.SUB_PROPERTY_OF__SUB_PROPERTY, oldSubProperty, subProperty));
			}
		}
		return subProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public Property basicGetSubProperty() {
		return subProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSubProperty(Property newSubProperty) {
		Property oldSubProperty = subProperty;
		subProperty = newSubProperty;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.SUB_PROPERTY_OF__SUB_PROPERTY, oldSubProperty, subProperty));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Property getSuperProperty() {
		if (superProperty != null && superProperty.eIsProxy()) {
			InternalEObject oldSuperProperty = (InternalEObject)superProperty;
			superProperty = (Property)eResolveProxy(oldSuperProperty);
			if (superProperty != oldSuperProperty) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, DLPackage.SUB_PROPERTY_OF__SUPER_PROPERTY, oldSuperProperty, superProperty));
			}
		}
		return superProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public Property basicGetSuperProperty() {
		return superProperty;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSuperProperty(Property newSuperProperty) {
		Property oldSuperProperty = superProperty;
		superProperty = newSuperProperty;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, DLPackage.SUB_PROPERTY_OF__SUPER_PROPERTY, oldSuperProperty, superProperty));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case DLPackage.SUB_PROPERTY_OF__SUB_PROPERTY:
				if (resolve) return getSubProperty();
				return basicGetSubProperty();
			case DLPackage.SUB_PROPERTY_OF__SUPER_PROPERTY:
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
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case DLPackage.SUB_PROPERTY_OF__SUB_PROPERTY:
				setSubProperty((Property)newValue);
				return;
			case DLPackage.SUB_PROPERTY_OF__SUPER_PROPERTY:
				setSuperProperty((Property)newValue);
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
			case DLPackage.SUB_PROPERTY_OF__SUB_PROPERTY:
				setSubProperty((Property)null);
				return;
			case DLPackage.SUB_PROPERTY_OF__SUPER_PROPERTY:
				setSuperProperty((Property)null);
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
			case DLPackage.SUB_PROPERTY_OF__SUB_PROPERTY:
				return subProperty != null;
			case DLPackage.SUB_PROPERTY_OF__SUPER_PROPERTY:
				return superProperty != null;
		}
		return super.eIsSet(featureID);
	}

} //SubPropertyOfImpl
