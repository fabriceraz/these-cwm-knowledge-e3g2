/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping.impl;

import CWM.Core.ModelElement;

import java.util.Collection;

import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.AnnotatedElementImpl;

import mg.univfianar.these.cwmk.knowledge.Mapping.Correspondence;
import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;
import mg.univfianar.these.cwmk.knowledge.Mapping.TraceKind;
import mg.univfianar.these.cwmk.knowledge.Mapping.TransformationTrace;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectResolvingEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Transformation Trace</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl#getTimestamp <em>Timestamp</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl#getOperation <em>Operation</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl#getInputs <em>Inputs</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl#getOutputs <em>Outputs</em>}</li>
 *   <li>{@link mg.univfianar.these.cwmk.knowledge.Mapping.impl.TransformationTraceImpl#getProduced <em>Produced</em>}</li>
 * </ul>
 *
 * @generated
 */
public class TransformationTraceImpl extends AnnotatedElementImpl implements TransformationTrace {
	/**
	 * The default value of the '{@link #getTimestamp() <em>Timestamp</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTimestamp()
	 * @generated
	 * @ordered
	 */
	protected static final String TIMESTAMP_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getTimestamp() <em>Timestamp</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTimestamp()
	 * @generated
	 * @ordered
	 */
	protected String timestamp = TIMESTAMP_EDEFAULT;

	/**
	 * The default value of the '{@link #getOperation() <em>Operation</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOperation()
	 * @generated
	 * @ordered
	 */
	protected static final TraceKind OPERATION_EDEFAULT = TraceKind.K2MD;

	/**
	 * The cached value of the '{@link #getOperation() <em>Operation</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOperation()
	 * @generated
	 * @ordered
	 */
	protected TraceKind operation = OPERATION_EDEFAULT;

	/**
	 * The cached value of the '{@link #getInputs() <em>Inputs</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getInputs()
	 * @generated
	 * @ordered
	 */
	protected EList<ModelElement> inputs;

	/**
	 * The cached value of the '{@link #getOutputs() <em>Outputs</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOutputs()
	 * @generated
	 * @ordered
	 */
	protected EList<ModelElement> outputs;

	/**
	 * The cached value of the '{@link #getProduced() <em>Produced</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getProduced()
	 * @generated
	 * @ordered
	 */
	protected EList<Correspondence> produced;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected TransformationTraceImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return MappingPackage.Literals.TRANSFORMATION_TRACE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getTimestamp() {
		return timestamp;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setTimestamp(String newTimestamp) {
		String oldTimestamp = timestamp;
		timestamp = newTimestamp;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, MappingPackage.TRANSFORMATION_TRACE__TIMESTAMP, oldTimestamp, timestamp));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public TraceKind getOperation() {
		return operation;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setOperation(TraceKind newOperation) {
		TraceKind oldOperation = operation;
		operation = newOperation == null ? OPERATION_EDEFAULT : newOperation;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, MappingPackage.TRANSFORMATION_TRACE__OPERATION, oldOperation, operation));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ModelElement> getInputs() {
		if (inputs == null) {
			inputs = new EObjectResolvingEList<ModelElement>(ModelElement.class, this, MappingPackage.TRANSFORMATION_TRACE__INPUTS);
		}
		return inputs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ModelElement> getOutputs() {
		if (outputs == null) {
			outputs = new EObjectResolvingEList<ModelElement>(ModelElement.class, this, MappingPackage.TRANSFORMATION_TRACE__OUTPUTS);
		}
		return outputs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Correspondence> getProduced() {
		if (produced == null) {
			produced = new EObjectResolvingEList<Correspondence>(Correspondence.class, this, MappingPackage.TRANSFORMATION_TRACE__PRODUCED);
		}
		return produced;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case MappingPackage.TRANSFORMATION_TRACE__TIMESTAMP:
				return getTimestamp();
			case MappingPackage.TRANSFORMATION_TRACE__OPERATION:
				return getOperation();
			case MappingPackage.TRANSFORMATION_TRACE__INPUTS:
				return getInputs();
			case MappingPackage.TRANSFORMATION_TRACE__OUTPUTS:
				return getOutputs();
			case MappingPackage.TRANSFORMATION_TRACE__PRODUCED:
				return getProduced();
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
			case MappingPackage.TRANSFORMATION_TRACE__TIMESTAMP:
				setTimestamp((String)newValue);
				return;
			case MappingPackage.TRANSFORMATION_TRACE__OPERATION:
				setOperation((TraceKind)newValue);
				return;
			case MappingPackage.TRANSFORMATION_TRACE__INPUTS:
				getInputs().clear();
				getInputs().addAll((Collection<? extends ModelElement>)newValue);
				return;
			case MappingPackage.TRANSFORMATION_TRACE__OUTPUTS:
				getOutputs().clear();
				getOutputs().addAll((Collection<? extends ModelElement>)newValue);
				return;
			case MappingPackage.TRANSFORMATION_TRACE__PRODUCED:
				getProduced().clear();
				getProduced().addAll((Collection<? extends Correspondence>)newValue);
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
			case MappingPackage.TRANSFORMATION_TRACE__TIMESTAMP:
				setTimestamp(TIMESTAMP_EDEFAULT);
				return;
			case MappingPackage.TRANSFORMATION_TRACE__OPERATION:
				setOperation(OPERATION_EDEFAULT);
				return;
			case MappingPackage.TRANSFORMATION_TRACE__INPUTS:
				getInputs().clear();
				return;
			case MappingPackage.TRANSFORMATION_TRACE__OUTPUTS:
				getOutputs().clear();
				return;
			case MappingPackage.TRANSFORMATION_TRACE__PRODUCED:
				getProduced().clear();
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
			case MappingPackage.TRANSFORMATION_TRACE__TIMESTAMP:
				return TIMESTAMP_EDEFAULT == null ? timestamp != null : !TIMESTAMP_EDEFAULT.equals(timestamp);
			case MappingPackage.TRANSFORMATION_TRACE__OPERATION:
				return operation != OPERATION_EDEFAULT;
			case MappingPackage.TRANSFORMATION_TRACE__INPUTS:
				return inputs != null && !inputs.isEmpty();
			case MappingPackage.TRANSFORMATION_TRACE__OUTPUTS:
				return outputs != null && !outputs.isEmpty();
			case MappingPackage.TRANSFORMATION_TRACE__PRODUCED:
				return produced != null && !produced.isEmpty();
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
		result.append(" (timestamp: ");
		result.append(timestamp);
		result.append(", operation: ");
		result.append(operation);
		result.append(')');
		return result.toString();
	}

} //TransformationTraceImpl
