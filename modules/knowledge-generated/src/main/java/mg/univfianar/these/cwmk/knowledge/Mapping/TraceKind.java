/**
 * Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.
 */
package mg.univfianar.these.cwmk.knowledge.Mapping;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.eclipse.emf.common.util.Enumerator;

/**
 * <!-- begin-user-doc -->
 * A representation of the literals of the enumeration '<em><b>Trace Kind</b></em>',
 * and utility methods for working with them.
 * <!-- end-user-doc -->
 * @see mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage#getTraceKind()
 * @model
 * @generated
 */
public enum TraceKind implements Enumerator {
	/**
	 * The '<em><b>K2md</b></em>' literal object.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #K2MD_VALUE
	 * @generated
	 * @ordered
	 */
	K2MD(0, "k2md", "k2md"),

	/**
	 * The '<em><b>Md2k</b></em>' literal object.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #MD2K_VALUE
	 * @generated
	 * @ordered
	 */
	MD2K(1, "md2k", "md2k"),

	/**
	 * The '<em><b>Create Correspondence</b></em>' literal object.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #CREATE_CORRESPONDENCE_VALUE
	 * @generated
	 * @ordered
	 */
	CREATE_CORRESPONDENCE(2, "createCorrespondence", "createCorrespondence"),

	/**
	 * The '<em><b>Delete Correspondence</b></em>' literal object.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #DELETE_CORRESPONDENCE_VALUE
	 * @generated
	 * @ordered
	 */
	DELETE_CORRESPONDENCE(3, "deleteCorrespondence", "deleteCorrespondence"),

	/**
	 * The '<em><b>Revision</b></em>' literal object.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #REVISION_VALUE
	 * @generated
	 * @ordered
	 */
	REVISION(4, "revision", "revision");

	/**
	 * The '<em><b>K2md</b></em>' literal value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #K2MD
	 * @model name="k2md"
	 * @generated
	 * @ordered
	 */
	public static final int K2MD_VALUE = 0;

	/**
	 * The '<em><b>Md2k</b></em>' literal value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #MD2K
	 * @model name="md2k"
	 * @generated
	 * @ordered
	 */
	public static final int MD2K_VALUE = 1;

	/**
	 * The '<em><b>Create Correspondence</b></em>' literal value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #CREATE_CORRESPONDENCE
	 * @model name="createCorrespondence"
	 * @generated
	 * @ordered
	 */
	public static final int CREATE_CORRESPONDENCE_VALUE = 2;

	/**
	 * The '<em><b>Delete Correspondence</b></em>' literal value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #DELETE_CORRESPONDENCE
	 * @model name="deleteCorrespondence"
	 * @generated
	 * @ordered
	 */
	public static final int DELETE_CORRESPONDENCE_VALUE = 3;

	/**
	 * The '<em><b>Revision</b></em>' literal value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #REVISION
	 * @model name="revision"
	 * @generated
	 * @ordered
	 */
	public static final int REVISION_VALUE = 4;

	/**
	 * An array of all the '<em><b>Trace Kind</b></em>' enumerators.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private static final TraceKind[] VALUES_ARRAY =
		new TraceKind[] {
			K2MD,
			MD2K,
			CREATE_CORRESPONDENCE,
			DELETE_CORRESPONDENCE,
			REVISION,
		};

	/**
	 * A public read-only list of all the '<em><b>Trace Kind</b></em>' enumerators.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public static final List<TraceKind> VALUES = Collections.unmodifiableList(Arrays.asList(VALUES_ARRAY));

	/**
	 * Returns the '<em><b>Trace Kind</b></em>' literal with the specified literal value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param literal the literal.
	 * @return the matching enumerator or <code>null</code>.
	 * @generated
	 */
	public static TraceKind get(String literal) {
		for (int i = 0; i < VALUES_ARRAY.length; ++i) {
			TraceKind result = VALUES_ARRAY[i];
			if (result.toString().equals(literal)) {
				return result;
			}
		}
		return null;
	}

	/**
	 * Returns the '<em><b>Trace Kind</b></em>' literal with the specified name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param name the name.
	 * @return the matching enumerator or <code>null</code>.
	 * @generated
	 */
	public static TraceKind getByName(String name) {
		for (int i = 0; i < VALUES_ARRAY.length; ++i) {
			TraceKind result = VALUES_ARRAY[i];
			if (result.getName().equals(name)) {
				return result;
			}
		}
		return null;
	}

	/**
	 * Returns the '<em><b>Trace Kind</b></em>' literal with the specified integer value.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the integer value.
	 * @return the matching enumerator or <code>null</code>.
	 * @generated
	 */
	public static TraceKind get(int value) {
		switch (value) {
			case K2MD_VALUE: return K2MD;
			case MD2K_VALUE: return MD2K;
			case CREATE_CORRESPONDENCE_VALUE: return CREATE_CORRESPONDENCE;
			case DELETE_CORRESPONDENCE_VALUE: return DELETE_CORRESPONDENCE;
			case REVISION_VALUE: return REVISION;
		}
		return null;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private final int value;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private final String name;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private final String literal;

	/**
	 * Only this class can construct instances.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private TraceKind(int value, String name, String literal) {
		this.value = value;
		this.name = name;
		this.literal = literal;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public int getValue() {
	  return value;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getName() {
	  return name;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getLiteral() {
	  return literal;
	}

	/**
	 * Returns the literal value of the enumerator, which is its string representation.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		return literal;
	}
	
} //TraceKind
