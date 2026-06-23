package fr.openglobexml.service.form;

import fr.openglobexml.model.EtrComputation;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.JurisdictionSection;

import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Executable checks for form binding rules.
 */
public class FormBindingServiceTest {

    public static void main(String[] args) {
        assertJurisdictionFacadeParametersAreIgnored();
    }

    private static void assertJurisdictionFacadeParametersAreIgnored() {
        Map<String, String[]> parameters = new LinkedHashMap<>();
        put(parameters, "jurisdictionSections[0].recipientJurisdictionCodes", "FR");
        put(parameters, "jurisdictionSections[0].jurisdictionCode", "FR");
        put(parameters, "jurisdictionSections[0].localCurrencyCode", "EUR");

        put(parameters, "jurisdictionSections[0].safeHarbourAndExclusion.selectedSafeHarbour", "GIR1201");
        put(parameters, "jurisdictionSections[0].safeHarbourAndExclusion.deMinimisElection", "true");
        put(parameters, "jurisdictionSections[0].safeHarbourAndExclusion.transitionalCbcrSafeHarbour", "true");
        put(parameters, "jurisdictionSections[0].etrComputation.financialAccountingNetIncomeOrLoss", "999");
        put(parameters, "jurisdictionSections[0].etrComputation.globeIncomeOrLoss", "888");
        put(parameters, "jurisdictionSections[0].etrComputation.adjustedCoveredTaxes", "777");
        put(parameters, "jurisdictionSections[0].etrComputation.effectiveTaxRate", "12.5");
        put(parameters, "jurisdictionSections[0].etrComputation.substanceBasedIncomeExclusion", "666");
        put(parameters, "jurisdictionSections[0].etrComputation.additionalTopUpTax", "555");
        put(parameters, "jurisdictionSections[0].topUpTaxComputation.qdmttTopUpTax", "444");
        put(parameters, "jurisdictionSections[0].topUpTaxComputation.globeTopUpTax", "333");
        put(parameters, "jurisdictionSections[0].topUpTaxComputation.domesticTopUpTax", "222");
        put(parameters, "jurisdictionSections[0].topUpTaxComputation.allocatedTopUpTax", "111");
        put(parameters, "jurisdictionSections[0].topUpTaxComputation.residualTopUpTax", "100");

        put(parameters,
                "jurisdictionSections[0].globeTax.etrs[0].etrStatus.etrComputation.financialAccountingNetIncomeOrLoss",
                "100");
        put(parameters,
                "jurisdictionSections[0].globeTax.etrs[0].etrStatus.etrComputation.globeIncomeOrLoss",
                "80");
        put(parameters,
                "jurisdictionSections[0].globeTax.etrs[0].etrStatus.etrComputation.effectiveTaxRate",
                "15");

        GlobeReturn draft = new GlobeReturn();
        new FormBindingService().bindJurisdictionSections(request(parameters), draft);

        JurisdictionSection section = draft.getJurisdictionSections().get(0);
        assertTrue(section.getSafeHarbourAndExclusion() == null,
                "Facade safe harbour parameters should not bind to JurisdictionSection");
        assertTrue(section.getEtrComputation() == null,
                "Facade ETR parameters should not bind to JurisdictionSection");
        assertTrue(section.getTopUpTaxComputation() == null,
                "Facade top-up tax parameters should not bind to JurisdictionSection");

        EtrComputation canonicalComputation =
                section.getGlobeTax().getEtrs().get(0).getEtrStatus().getEtrComputation();
        assertEquals(BigDecimal.valueOf(100), canonicalComputation.getFinancialAccountingNetIncomeOrLoss(),
                "Canonical ETR FANIL should still bind");
        assertEquals(BigDecimal.valueOf(80), canonicalComputation.getGlobeIncomeOrLoss(),
                "Canonical ETR NetGloBEIncome should still bind");
        assertEquals(new BigDecimal("0.15"), canonicalComputation.getEffectiveTaxRate(),
                "Canonical ETR rate should still bind as a unit percentage");
    }

    private static HttpServletRequest request(Map<String, String[]> parameters) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                FormBindingServiceTest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> {
                    String methodName = method.getName();
                    if ("getParameterMap".equals(methodName)) {
                        return parameters;
                    }
                    if ("getParameter".equals(methodName)) {
                        String[] values = parameters.get((String) args[0]);
                        return values != null && values.length > 0 ? values[0] : null;
                    }
                    if ("getParameterValues".equals(methodName)) {
                        return parameters.get((String) args[0]);
                    }
                    if (method.getReturnType() == boolean.class) {
                        return false;
                    }
                    if (method.getReturnType() == int.class) {
                        return 0;
                    }
                    if (method.getReturnType() == long.class) {
                        return 0L;
                    }
                    return null;
                });
    }

    private static void put(Map<String, String[]> parameters, String name, String value) {
        parameters.put(name, new String[] {value});
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " - expected " + expected + " but found " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
