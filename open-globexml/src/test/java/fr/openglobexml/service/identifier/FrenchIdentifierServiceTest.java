package fr.openglobexml.service.identifier;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.Tin;
import fr.openglobexml.service.docspec.DocSpecDefaultsService;
import fr.openglobexml.service.export.GlobeXmlExportService;
import fr.openglobexml.service.message.MessageSpecDefaultsService;

import java.time.LocalDate;

/**
 * Simple executable checks for French identifier normalization and defaults.
 */
public class FrenchIdentifierServiceTest {

    public static void main(String[] args) {
        assertNormalization();
        assertTinDefaults();
        assertReferenceSuggestions();
        assertNoSirenXmlElement();
    }

    private static void assertNormalization() {
        FrenchIdentifierService service = new FrenchIdentifierService();
        assertEquals("123456789", service.normalizeSirenOrIdsp("123 456 789"));
        assertEquals("123456789", service.normalizeSirenOrIdsp("123-456\u00A0789"));
        assertEquals("IDSPAB12", service.normalizeSirenOrIdsp("idsp-ab 12"));
        assertTrue(service.looksLikeSiren("123 456 789"));
        assertTrue(service.looksLikeIdsp("idsp-ab 12"));
        assertTrue(service.looksLikeFrenchIdentifier("123-456-789"));
    }

    private static void assertTinDefaults() {
        FrenchIdentifierService service = new FrenchIdentifierService();
        Tin tin = new Tin("123 456 789");

        service.applyFrenchTinDefaults(tin);

        assertEquals("123456789", tin.getValue());
        assertEquals("FR", tin.getIssuedBy());
        assertEquals("GIR3001", tin.getTypeOfTin());
        assertEquals(Boolean.FALSE, tin.getUnknown());
    }

    private static void assertReferenceSuggestions() {
        MessageSpec messageSpec = new MessageSpec();
        messageSpec.setReportingPeriod(LocalDate.of(2024, 12, 31));
        FilingInfo filingInfo = filingInfo("123 456 789");

        String messageRefId = new MessageSpecDefaultsService()
                .buildSuggestedFrenchMessageRefId(messageSpec, filingInfo);
        String docRefId = new DocSpecDefaultsService()
                .buildSuggestedDocRefId(messageSpec, filingInfo, DocSpecDefaultsService.FILING_INFO);

        assertStartsWith("FR2024FR123456789D", messageRefId);
        assertStartsWith("FR2024123456789FIL", docRefId);
        if (docRefId.startsWith("FR2024FR123456789")) {
            throw new AssertionError("DocRefId must not duplicate the FR country code before the declarant id");
        }
        assertEquals(null, new MessageSpecDefaultsService()
                .buildSuggestedFrenchMessageRefId(messageSpec, new FilingInfo()));
        assertEquals(null, new DocSpecDefaultsService()
                .buildSuggestedDocRefId(messageSpec, new FilingInfo(), DocSpecDefaultsService.FILING_INFO));

        String longMessageRefId = new MessageSpecDefaultsService()
                .buildSuggestedFrenchMessageRefId(messageSpec, filingInfo("IDSP" + "A".repeat(220)));
        assertTrue(longMessageRefId.length() <= 170);
        assertStartsWith("FR2024FRIDSP", longMessageRefId);
    }

    private static void assertNoSirenXmlElement() {
        GlobeReturn draft = new GlobeReturn();

        MessageSpec messageSpec = new MessageSpec();
        messageSpec.setTransmittingCountry("FR");
        messageSpec.setReceivingCountry("FR");
        messageSpec.setMessageType("GIR");
        messageSpec.setMessageRefId("FR2024FR123456789D20260101000000");
        messageSpec.setMessageTypeIndic("GIR101");
        messageSpec.setReportingPeriod(LocalDate.of(2024, 12, 31));
        draft.setMessageSpec(messageSpec);

        FilingInfo filingInfo = filingInfo("123 456 789");
        new FrenchIdentifierService().applyFrenchTinDefaults(filingInfo.getFilingEntity().getTinDetail());
        AccountingInfo accountingInfo = new AccountingInfo();
        accountingInfo.setConsolidatedFinancialStatementType("GIR501");
        accountingInfo.setFinancialAccountingStandard("IFRS");
        accountingInfo.setCurrencyCode("EUR");
        filingInfo.setAccountingInfo(accountingInfo);
        ReportingPeriod period = new ReportingPeriod();
        period.setStartDate(LocalDate.of(2024, 1, 1));
        period.setEndDate(LocalDate.of(2024, 12, 31));
        filingInfo.setPeriod(period);
        DocSpec docSpec = new DocSpec();
        docSpec.setDocTypeIndic("OECD1");
        docSpec.setDocRefId("FR2024123456789FIL20260101000000");
        filingInfo.setDocSpec(docSpec);
        draft.setFilingInfo(filingInfo);

        String xml = new GlobeXmlExportService().exportToXml(draft);
        assertContains(xml, "<TIN ");
        assertContains(xml, "issuedBy=\"FR\"");
        assertContains(xml, "TypeOfTIN=\"GIR3001\"");
        assertContains(xml, ">123456789</TIN>");
        assertNotContains(xml, "<SIREN>");
    }

    private static FilingInfo filingInfo(String declarantIdentifier) {
        FilingEntity filingEntity = new FilingEntity();
        filingEntity.setName("Open GloBeXML SAS");
        filingEntity.setTin(declarantIdentifier);
        filingEntity.setResidenceCountryCode("FR");
        filingEntity.setRole("GIR401");

        FilingInfo filingInfo = new FilingInfo();
        filingInfo.setFilingEntity(filingEntity);
        filingInfo.setMneGroupName("Open GloBeXML Group");
        return filingInfo;
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void assertTrue(boolean value) {
        if (!value) {
            throw new AssertionError("Expected condition to be true");
        }
    }

    private static void assertStartsWith(String expectedPrefix, String value) {
        if (value == null || !value.startsWith(expectedPrefix)) {
            throw new AssertionError("Expected " + value + " to start with " + expectedPrefix);
        }
    }

    private static void assertContains(String value, String expectedText) {
        if (value == null || !value.contains(expectedText)) {
            throw new AssertionError("Expected text to contain " + expectedText);
        }
    }

    private static void assertNotContains(String value, String unexpectedText) {
        if (value != null && value.contains(unexpectedText)) {
            throw new AssertionError("Expected text not to contain " + unexpectedText);
        }
    }
}
