/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.impl;

import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.*;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;

import org.eclipse.emf.ecore.impl.EFactoryImpl;

import org.eclipse.emf.ecore.plugin.EcorePlugin;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model <b>Factory</b>.
 * <!-- end-user-doc -->
 * @generated
 */
public class AcquiredExplicitFactoryImpl extends EFactoryImpl implements AcquiredExplicitFactory {
	/**
	 * Creates the default factory implementation.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public static AcquiredExplicitFactory init() {
		try {
			AcquiredExplicitFactory theAcquiredExplicitFactory = (AcquiredExplicitFactory)EPackage.Registry.INSTANCE.getEFactory(AcquiredExplicitPackage.eNS_URI);
			if (theAcquiredExplicitFactory != null) {
				return theAcquiredExplicitFactory;
			}
		}
		catch (Exception exception) {
			EcorePlugin.INSTANCE.log(exception);
		}
		return new AcquiredExplicitFactoryImpl();
	}

	/**
	 * Creates an instance of the factory.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public AcquiredExplicitFactoryImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EObject create(EClass eClass) {
		switch (eClass.getClassifierID()) {
			case AcquiredExplicitPackage.EXPLICIT_KNOWLEDGE: return createExplicitKnowledge();
			case AcquiredExplicitPackage.ACQUIRED_KNOWLEDGE: return createAcquiredKnowledge();
			case AcquiredExplicitPackage.PROVENANCE: return createProvenance();
			default:
				throw new IllegalArgumentException("The class '" + eClass.getName() + "' is not a valid classifier");
		}
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object createFromString(EDataType eDataType, String initialValue) {
		switch (eDataType.getClassifierID()) {
			case AcquiredExplicitPackage.KNOWLEDGE_KIND:
				return createKnowledgeKindFromString(eDataType, initialValue);
			case AcquiredExplicitPackage.KNOWLEDGE_STATUS:
				return createKnowledgeStatusFromString(eDataType, initialValue);
			default:
				throw new IllegalArgumentException("The datatype '" + eDataType.getName() + "' is not a valid classifier");
		}
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String convertToString(EDataType eDataType, Object instanceValue) {
		switch (eDataType.getClassifierID()) {
			case AcquiredExplicitPackage.KNOWLEDGE_KIND:
				return convertKnowledgeKindToString(eDataType, instanceValue);
			case AcquiredExplicitPackage.KNOWLEDGE_STATUS:
				return convertKnowledgeStatusToString(eDataType, instanceValue);
			default:
				throw new IllegalArgumentException("The datatype '" + eDataType.getName() + "' is not a valid classifier");
		}
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ExplicitKnowledge createExplicitKnowledge() {
		ExplicitKnowledgeImpl explicitKnowledge = new ExplicitKnowledgeImpl();
		return explicitKnowledge;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public AcquiredKnowledge createAcquiredKnowledge() {
		AcquiredKnowledgeImpl acquiredKnowledge = new AcquiredKnowledgeImpl();
		return acquiredKnowledge;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Provenance createProvenance() {
		ProvenanceImpl provenance = new ProvenanceImpl();
		return provenance;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public KnowledgeKind createKnowledgeKindFromString(EDataType eDataType, String initialValue) {
		KnowledgeKind result = KnowledgeKind.get(initialValue);
		if (result == null) throw new IllegalArgumentException("The value '" + initialValue + "' is not a valid enumerator of '" + eDataType.getName() + "'");
		return result;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public String convertKnowledgeKindToString(EDataType eDataType, Object instanceValue) {
		return instanceValue == null ? null : instanceValue.toString();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public KnowledgeStatus createKnowledgeStatusFromString(EDataType eDataType, String initialValue) {
		KnowledgeStatus result = KnowledgeStatus.get(initialValue);
		if (result == null) throw new IllegalArgumentException("The value '" + initialValue + "' is not a valid enumerator of '" + eDataType.getName() + "'");
		return result;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public String convertKnowledgeStatusToString(EDataType eDataType, Object instanceValue) {
		return instanceValue == null ? null : instanceValue.toString();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public AcquiredExplicitPackage getAcquiredExplicitPackage() {
		return (AcquiredExplicitPackage)getEPackage();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @deprecated
	 * @generated
	 */
	@Deprecated
	public static AcquiredExplicitPackage getPackage() {
		return AcquiredExplicitPackage.eINSTANCE;
	}

} //AcquiredExplicitFactoryImpl
