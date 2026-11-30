/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.impl;

import mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityKind;
import mg.univfianar.these.cwmk.knowledge.Ontology.CardinalityRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyElement;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Cardinality Restriction</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl#getKind <em>Kind</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl#getCardinality <em>Cardinality</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.CardinalityRestrictionImpl#getOnClass <em>On Class</em>}</li>
 * </ul>
 *
 * @generated
 */
public class CardinalityRestrictionImpl extends RestrictionImpl implements CardinalityRestriction {
	/**
	 * The default value of the '{@link #getKind() <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKind()
	 * @generated
	 * @ordered
	 */
	protected static final CardinalityKind KIND_EDEFAULT = CardinalityKind.MIN;

	/**
	 * The cached value of the '{@link #getKind() <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKind()
	 * @generated
	 * @ordered
	 */
	protected CardinalityKind kind = KIND_EDEFAULT;

	/**
	 * The default value of the '{@link #getCardinality() <em>Cardinality</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCardinality()
	 * @generated
	 * @ordered
	 */
	protected static final Integer CARDINALITY_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getCardinality() <em>Cardinality</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCardinality()
	 * @generated
	 * @ordered
	 */
	protected Integer cardinality = CARDINALITY_EDEFAULT;

	/**
	 * The cached value of the '{@link #getOnClass() <em>On Class</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOnClass()
	 * @generated
	 * @ordered
	 */
	protected OntologyElement onClass;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected CardinalityRestrictionImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return OntologyPackage.Literals.CARDINALITY_RESTRICTION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public CardinalityKind getKind() {
		return kind;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setKind(CardinalityKind newKind) {
		CardinalityKind oldKind = kind;
		kind = newKind == null ? KIND_EDEFAULT : newKind;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.CARDINALITY_RESTRICTION__KIND, oldKind, kind));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Integer getCardinality() {
		return cardinality;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setCardinality(Integer newCardinality) {
		Integer oldCardinality = cardinality;
		cardinality = newCardinality;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.CARDINALITY_RESTRICTION__CARDINALITY, oldCardinality, cardinality));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public OntologyElement getOnClass() {
		if (onClass != null && onClass.eIsProxy()) {
			InternalEObject oldOnClass = (InternalEObject)onClass;
			onClass = (OntologyElement)eResolveProxy(oldOnClass);
			if (onClass != oldOnClass) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, OntologyPackage.CARDINALITY_RESTRICTION__ON_CLASS, oldOnClass, onClass));
			}
		}
		return onClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public OntologyElement basicGetOnClass() {
		return onClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setOnClass(OntologyElement newOnClass) {
		OntologyElement oldOnClass = onClass;
		onClass = newOnClass;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.CARDINALITY_RESTRICTION__ON_CLASS, oldOnClass, onClass));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case OntologyPackage.CARDINALITY_RESTRICTION__KIND:
				return getKind();
			case OntologyPackage.CARDINALITY_RESTRICTION__CARDINALITY:
				return getCardinality();
			case OntologyPackage.CARDINALITY_RESTRICTION__ON_CLASS:
				if (resolve) return getOnClass();
				return basicGetOnClass();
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
			case OntologyPackage.CARDINALITY_RESTRICTION__KIND:
				setKind((CardinalityKind)newValue);
				return;
			case OntologyPackage.CARDINALITY_RESTRICTION__CARDINALITY:
				setCardinality((Integer)newValue);
				return;
			case OntologyPackage.CARDINALITY_RESTRICTION__ON_CLASS:
				setOnClass((OntologyElement)newValue);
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
			case OntologyPackage.CARDINALITY_RESTRICTION__KIND:
				setKind(KIND_EDEFAULT);
				return;
			case OntologyPackage.CARDINALITY_RESTRICTION__CARDINALITY:
				setCardinality(CARDINALITY_EDEFAULT);
				return;
			case OntologyPackage.CARDINALITY_RESTRICTION__ON_CLASS:
				setOnClass((OntologyElement)null);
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
			case OntologyPackage.CARDINALITY_RESTRICTION__KIND:
				return kind != KIND_EDEFAULT;
			case OntologyPackage.CARDINALITY_RESTRICTION__CARDINALITY:
				return CARDINALITY_EDEFAULT == null ? cardinality != null : !CARDINALITY_EDEFAULT.equals(cardinality);
			case OntologyPackage.CARDINALITY_RESTRICTION__ON_CLASS:
				return onClass != null;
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
		result.append(" (kind: ");
		result.append(kind);
		result.append(", cardinality: ");
		result.append(cardinality);
		result.append(')');
		return result.toString();
	}

} //CardinalityRestrictionImpl
