/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl;

import java.util.Collection;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeKind;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.KnowledgeUnit;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.AnnotatedElementImpl;

import mg.univfianar.these.cwmk.knowledge.DL.Axiom;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectResolvingEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Knowledge Unit</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.KnowledgeUnitImpl#getKind <em>Kind</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl.KnowledgeUnitImpl#getContent <em>Content</em>}</li>
 * </ul>
 *
 * @generated
 */
public abstract class KnowledgeUnitImpl extends AnnotatedElementImpl implements KnowledgeUnit {
	/**
	 * The default value of the '{@link #getKind() <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKind()
	 * @generated
	 * @ordered
	 */
	protected static final KnowledgeKind KIND_EDEFAULT = KnowledgeKind.DOMAIN;

	/**
	 * The cached value of the '{@link #getKind() <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKind()
	 * @generated
	 * @ordered
	 */
	protected KnowledgeKind kind = KIND_EDEFAULT;

	/**
	 * The cached value of the '{@link #getContent() <em>Content</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getContent()
	 * @generated
	 * @ordered
	 */
	protected EList<Axiom> content;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected KnowledgeUnitImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return AcquiredExplicitPackage.Literals.KNOWLEDGE_UNIT;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public KnowledgeKind getKind() {
		return kind;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setKind(KnowledgeKind newKind) {
		KnowledgeKind oldKind = kind;
		kind = newKind == null ? KIND_EDEFAULT : newKind;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, AcquiredExplicitPackage.KNOWLEDGE_UNIT__KIND, oldKind, kind));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Axiom> getContent() {
		if (content == null) {
			content = new EObjectResolvingEList<Axiom>(Axiom.class, this, AcquiredExplicitPackage.KNOWLEDGE_UNIT__CONTENT);
		}
		return content;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__KIND:
				return getKind();
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__CONTENT:
				return getContent();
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
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__KIND:
				setKind((KnowledgeKind)newValue);
				return;
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__CONTENT:
				getContent().clear();
				getContent().addAll((Collection<? extends Axiom>)newValue);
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
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__KIND:
				setKind(KIND_EDEFAULT);
				return;
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__CONTENT:
				getContent().clear();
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
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__KIND:
				return kind != KIND_EDEFAULT;
			case AcquiredExplicitPackage.KNOWLEDGE_UNIT__CONTENT:
				return content != null && !content.isEmpty();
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
		result.append(')');
		return result.toString();
	}

} //KnowledgeUnitImpl
