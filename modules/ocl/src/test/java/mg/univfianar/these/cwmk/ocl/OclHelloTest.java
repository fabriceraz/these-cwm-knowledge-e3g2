package mg.univfianar.these.cwmk.ocl;

import mg.univfianar.these.cwmk.metamodel.CwmInventory;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.ocl.ParserException;
import org.eclipse.ocl.ecore.Constraint;
import org.eclipse.ocl.ecore.OCL;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 0 — brique OCL : Eclipse OCL (Ecore, standalone) analyse et évalue un
 * invariant sur un métamodèle dynamique et sur une métaclasse du CWM.
 */
@Tag("phase-0")
class OclHelloTest {

    @Test
    void confidenceInvariantShouldAcceptAndRejectDynamicInstances() throws ParserException {
        // Copie minimale de AcquiredKnowledge (code 4.3), en attendant le métamodèle de la phase 1.
        EcoreFactory f = EcoreFactory.eINSTANCE;
        EPackage pkg = f.createEPackage();
        pkg.setName("hello");
        pkg.setNsURI("urn:hello");
        pkg.setNsPrefix("hello");
        EClass acquired = f.createEClass();
        acquired.setName("AcquiredKnowledge");
        EAttribute confidence = f.createEAttribute();
        confidence.setName("confidence");
        confidence.setEType(EcorePackage.Literals.EDOUBLE);
        acquired.getEStructuralFeatures().add(confidence);
        pkg.getEClassifiers().add(acquired);

        OCL ocl = OCL.newInstance();
        OCL.Helper helper = ocl.createOCLHelper();
        helper.setContext(acquired);
        Constraint inv = helper.createInvariant("self.confidence >= 0.0 and self.confidence <= 1.0");

        EObject ok = EcoreUtil.create(acquired);
        ok.eSet(confidence, 0.8);
        EObject ko = EcoreUtil.create(acquired);
        ko.eSet(confidence, 1.5);

        assertTrue(ocl.check(ok, inv));
        assertFalse(ocl.check(ko, inv));
    }

    @Test
    void invariantOnCwmColumnShouldParseAndEvaluate() throws ParserException {
        EPackage cwm = new MetamodelLoader().loadCwm();
        CwmInventory inventory = new CwmInventory(cwm);
        EClass column = inventory.findClass("Relational::Column");
        EEnum nullable = (EEnum) inventory.findClassifierExactly("Relational::Enumerations::NullableType");

        OCL ocl = OCL.newInstance();
        OCL.Helper helper = ocl.createOCLHelper();
        helper.setContext(column);
        // Dernière clause du code 4.6, avec le nom qualifié réel de l'énumération (écart D-5).
        Constraint inv = helper.createInvariant("self.isNullable = Enumerations::NullableType::columnNoNulls");

        EObject notNull = EcoreUtil.create(column);
        notNull.eSet(column.getEStructuralFeature("isNullable"), nullable.getEEnumLiteral("columnNoNulls").getInstance());
        EObject nullableColumn = EcoreUtil.create(column);
        nullableColumn.eSet(column.getEStructuralFeature("isNullable"), nullable.getEEnumLiteral("columnNullable").getInstance());

        assertTrue(ocl.check(notNull, inv));
        assertFalse(ocl.check(nullableColumn, inv));
    }
}
