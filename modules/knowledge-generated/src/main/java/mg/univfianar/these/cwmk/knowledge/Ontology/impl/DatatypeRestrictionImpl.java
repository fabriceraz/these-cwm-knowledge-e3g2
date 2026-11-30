/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Ontology.impl;

import java.util.Collection;

import mg.univfianar.these.cwmk.knowledge.Ontology.Datatype;
import mg.univfianar.these.cwmk.knowledge.Ontology.DatatypeRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.FacetRestriction;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Datatype Restriction</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeRestrictionImpl#getOnDatatype <em>On Datatype</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Ontology.impl.DatatypeRestrictionImpl#getFacet <em>Facet</em>}</li>
 * </ul>
 *
 * @generated
 */
public class DatatypeRestrictionImpl extends DataRangeImpl implements DatatypeRestriction {
	/**
	 * The cached value of the '{@link #getOnDatatype() <em>On Datatype</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOnDatatype()
	 * @generated
	 * @ordered
	 */
	protected Datatype onDatatype;

	/**
	 * The cached value of the '{@link #getFacet() <em>Facet</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFacet()
	 * @generated
	 * @ordered
	 */
	protected EList<FacetRestriction> facet;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected DatatypeRestrictionImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return OntologyPackage.Literals.DATATYPE_RESTRICTION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Datatype getOnDatatype() {
		if (onDatatype != null && onDatatype.eIsProxy()) {
			InternalEObject oldOnDatatype = (InternalEObject)onDatatype;
			onDatatype = (Datatype)eResolveProxy(oldOnDatatype);
			if (onDatatype != oldOnDatatype) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, OntologyPackage.DATATYPE_RESTRICTION__ON_DATATYPE, oldOnDatatype, onDatatype));
			}
		}
		return onDatatype;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public Datatype basicGetOnDatatype() {
		return onDatatype;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setOnDatatype(Datatype newOnDatatype) {
		Datatype oldOnDatatype = onDatatype;
		onDatatype = newOnDatatype;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, OntologyPackage.DATATYPE_RESTRICTION__ON_DATATYPE, oldOnDatatype, onDatatype));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<FacetRestriction> getFacet() {
		if (facet == null) {
			facet = new EObjectContainmentEList<FacetRestriction>(FacetRestriction.class, this, OntologyPackage.DATATYPE_RESTRICTION__FACET);
		}
		return facet;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case OntologyPackage.DATATYPE_RESTRICTION__FACET:
				return ((InternalEList<?>)getFacet()).basicRemove(otherEnd, msgs);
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
			case OntologyPackage.DATATYPE_RESTRICTION__ON_DATATYPE:
				if (resolve) return getOnDatatype();
				return basicGetOnDatatype();
			case OntologyPackage.DATATYPE_RESTRICTION__FACET:
				return getFacet();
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
			case OntologyPackage.DATATYPE_RESTRICTION__ON_DATATYPE:
				setOnDatatype((Datatype)newValue);
				return;
			case OntologyPackage.DATATYPE_RESTRICTION__FACET:
				getFacet().clear();
				getFacet().addAll((Collection<? extends FacetRestriction>)newValue);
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
			case OntologyPackage.DATATYPE_RESTRICTION__ON_DATATYPE:
				setOnDatatype((Datatype)null);
				return;
			case OntologyPackage.DATATYPE_RESTRICTION__FACET:
				getFacet().clear();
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
			case OntologyPackage.DATATYPE_RESTRICTION__ON_DATATYPE:
				return onDatatype != null;
			case OntologyPackage.DATATYPE_RESTRICTION__FACET:
				return facet != null && !facet.isEmpty();
		}
		return super.eIsSet(featureID);
	}

} //DatatypeRestrictionImpl
