package fr.openglobexml.service.importing;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.AdditionalDataPoint;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.model.Upe;
import fr.openglobexml.model.UtprAttributionLine;
import fr.openglobexml.service.export.GlobeXmlExportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Executable checks for XML import.
 */
public class GlobeXmlImportServiceTest {

    public static void main(String[] args) {
        assertApplicationServiceImportsValidExport();
        assertRoundTripKeepsSupportedModel();
        assertTinAttributes();
        assertRepeatedSections();
        assertBooleanVariants();
        assertNamespaceVariants();
        assertInvalidXmlRejected();
    }

    private static void assertApplicationServiceImportsValidExport() {
        GlobeReturn draft = minimalDraft();
        String xml = new GlobeXmlExportService().exportToXml(draft);

        GlobeXmlImportResult result = new GlobeXmlImportApplicationService().importXml(xml);

        assertTrue(result.isImported(), "Valid exported XML should be imported");
        assertEquals(draft.getMessageSpec().getMessageRefId(),
                result.getDraft().getMessageSpec().getMessageRefId(),
                "MessageRefId should survive application import");
        assertEquals(draft.getFilingInfo().getFilingEntity().getTin(),
                result.getDraft().getFilingInfo().getFilingEntity().getTin(),
                "Filing TIN should survive application import");
    }

    private static void assertRoundTripKeepsSupportedModel() {
        GlobeReturn draft = richDraft();
        String xml = new GlobeXmlExportService().exportToXml(draft);

        GlobeReturn imported = new GlobeXmlImportService().importFromXml(xml);

        assertEquals("1.0", imported.getVersion(), "Version should be imported");
        assertEquals("FR2024FR123456789D20260101000000",
                imported.getMessageSpec().getMessageRefId(),
                "MessageSpec should be imported");
        assertEquals("Open GloBeXML Group", imported.getFilingInfo().getMneGroupName(),
                "FilingInfo should be imported");
        assertEquals("FR2024123456789FILING",
                imported.getFilingInfo().getDocSpec().getDocRefId(),
                "Filing DocSpec should be imported");
        assertEquals(1, imported.getGeneralSection().getUltimateParentEntities().size(),
                "GeneralSection UPE list should be imported");
        assertEquals("FR2024123456789GENERAL",
                imported.getGeneralSection().getDocSpec().getDocRefId(),
                "GeneralSection DocSpec should be imported");
        assertEquals(2, imported.getSummaries().size(), "Summary list order/count should be imported");
        assertEquals("DE", imported.getSummaries().get(1).getJurisdictionCode(),
                "Second Summary should be preserved");
        assertEquals(2, imported.getJurisdictionSections().size(),
                "JurisdictionSection list order/count should be imported");
        assertEquals("IT", imported.getJurisdictionSections().get(1).getJurisdictionCode(),
                "Second JurisdictionSection should be preserved");
        assertEquals(2, imported.getUtprAttributions().size(),
                "UTPRAttribution list order/count should be imported");
        assertEquals("ES", imported.getUtprAttributions().get(1).getAttributionLines().get(0).getJurisdictionCode(),
                "Second UTPRAttribution line should be preserved");
    }

    private static void assertTinAttributes() {
        String xml = """
                <globe:GLOBE_OECD xmlns:globe="urn:oecd:ties:globe:v2">
                  <globe:GLOBEBody>
                    <globe:FilingInfo>
                      <globe:FilingCE>
                        <globe:TIN issuedBy="FR" unknown="1" TypeOfTIN="GIR3004">NOTIN</globe:TIN>
                      </globe:FilingCE>
                    </globe:FilingInfo>
                  </globe:GLOBEBody>
                </globe:GLOBE_OECD>
                """;

        Tin tin = new GlobeXmlImportService().importFromXml(xml)
                .getFilingInfo()
                .getFilingEntity()
                .getTinDetail();

        assertEquals("NOTIN", tin.getValue(), "TIN value should be imported");
        assertEquals("FR", tin.getIssuedBy(), "TIN issuedBy should be imported");
        assertTrue(Boolean.TRUE.equals(tin.getUnknown()), "TIN unknown=1 should be true");
        assertEquals("GIR3004", tin.getTypeOfTin(), "TIN TypeOfTIN should be imported");
    }

    private static void assertRepeatedSections() {
        GlobeReturn imported = new GlobeXmlImportService().importFromXml(new GlobeXmlExportService().exportToXml(richDraft()));

        assertEquals(2, imported.getSummaries().size(), "Several Summary blocks should be imported");
        assertEquals(2, imported.getJurisdictionSections().size(),
                "Several JurisdictionSection blocks should be imported");
        assertEquals(2, imported.getUtprAttributions().size(),
                "Several UTPRAttribution blocks should be imported");
    }

    private static void assertBooleanVariants() {
        String xml = """
                <GLOBE_OECD xmlns="urn:oecd:ties:globe:v2">
                  <GLOBEBody>
                    <GeneralSection>
                      <CorporateStructure>
                        <UnreportChangeCorpStr>1</UnreportChangeCorpStr>
                        <ExcludedEntity>
                          <Name>Excluded</Name>
                          <Type>GIR1001</Type>
                          <Change>0</Change>
                        </ExcludedEntity>
                      </CorporateStructure>
                    </GeneralSection>
                    <Summary>
                      <SBIE>
                        <NotApplicable>true</NotApplicable>
                        <NoTut>false</NoTut>
                      </SBIE>
                      <AdditionalDataPoint><Boolean>1</Boolean></AdditionalDataPoint>
                    </Summary>
                  </GLOBEBody>
                </GLOBE_OECD>
                """;

        GlobeReturn imported = new GlobeXmlImportService().importFromXml(xml);

        assertTrue(Boolean.TRUE.equals(
                imported.getGeneralSection().getUnreportedChangesInCorporateStructure()),
                "Boolean 1 should import as true");
        assertTrue(Boolean.FALSE.equals(
                imported.getGeneralSection().getExcludedEntities().get(0).getChangedSincePreviousYear()),
                "Boolean 0 should import as false");
        assertTrue(Boolean.TRUE.equals(imported.getSummaries().get(0).getSbieNotApplicable()),
                "Boolean true should import as true");
        assertTrue(Boolean.FALSE.equals(imported.getSummaries().get(0).getSbieNoTopUpTax()),
                "Boolean false should import as false");
        assertTrue(Boolean.TRUE.equals(
                imported.getSummaries().get(0).getAdditionalDataPoints().get(0).getBooleanValue()),
                "AdditionalDataPoint Boolean 1 should import as true");
    }

    private static void assertNamespaceVariants() {
        String prefixedXml = """
                <globe:GLOBE_OECD xmlns:globe="urn:oecd:ties:globe:v2"
                        xmlns:stf="urn:oecd:ties:globestf:v5">
                  <globe:MessageSpec>
                    <globe:MessageRefId>PREFIXED</globe:MessageRefId>
                  </globe:MessageSpec>
                  <globe:GLOBEBody>
                    <globe:FilingInfo>
                      <globe:DocSpec>
                        <stf:DocTypeIndic>OECD1</stf:DocTypeIndic>
                        <stf:DocRefId>PREFIXED-DOC</stf:DocRefId>
                      </globe:DocSpec>
                    </globe:FilingInfo>
                  </globe:GLOBEBody>
                </globe:GLOBE_OECD>
                """;
        String defaultNamespaceXml = """
                <GLOBE_OECD xmlns="urn:oecd:ties:globe:v2" xmlns:stf="urn:oecd:ties:globestf:v5">
                  <MessageSpec><MessageRefId>DEFAULT</MessageRefId></MessageSpec>
                  <GLOBEBody>
                    <FilingInfo>
                      <DocSpec><stf:DocTypeIndic>OECD1</stf:DocTypeIndic><stf:DocRefId>DEFAULT-DOC</stf:DocRefId></DocSpec>
                    </FilingInfo>
                  </GLOBEBody>
                </GLOBE_OECD>
                """;

        GlobeXmlImportService importService = new GlobeXmlImportService();

        assertEquals("PREFIXED", importService.importFromXml(prefixedXml).getMessageSpec().getMessageRefId(),
                "Prefixed GLOBE namespace should be imported");
        assertEquals("DEFAULT-DOC",
                importService.importFromXml(defaultNamespaceXml).getFilingInfo().getDocSpec().getDocRefId(),
                "Default GLOBE namespace should be imported");
    }

    private static void assertInvalidXmlRejected() {
        assertThrows(() -> new GlobeXmlImportService().importFromXml(""),
                "Empty direct import should be rejected");
        assertThrows(() -> new GlobeXmlImportService().importFromXml("<GLOBE_OECD>"),
                "Malformed direct import should be rejected");

        GlobeXmlImportResult emptyResult = new GlobeXmlImportApplicationService().importXml("");
        assertTrue(!emptyResult.isImported(), "Empty application import should be refused");
        assertTrue(emptyResult.getDraft() == null, "Refused import should not expose a replacement draft");

        GlobeXmlImportResult invalidXsdResult =
                new GlobeXmlImportApplicationService().importXml("<GLOBE_OECD xmlns=\"urn:oecd:ties:globe:v2\"/>");
        assertTrue(!invalidXsdResult.isImported(), "Invalid XSD import should be refused");
        assertTrue(invalidXsdResult.getXsdValidationResult().hasErrors(),
                "Invalid XSD import should carry validation errors");
    }

    private static GlobeReturn richDraft() {
        GlobeReturn draft = minimalDraft();
        draft.setVersion("1.0");

        GeneralSection generalSection = new GeneralSection();
        generalSection.setDocSpec(docSpec("FR2024123456789GENERAL"));
        generalSection.setRecipientJurisdictionCodes(List.of("FR"));
        generalSection.setUltimateParentEntities(List.of(upe("Open GloBeXML UPE", "123456789")));
        generalSection.setUnreportedChangesInCorporateStructure(Boolean.FALSE);
        AdditionalDataPoint generalPoint = new AdditionalDataPoint();
        generalPoint.setText("General note");
        generalSection.setAdditionalDataPoints(List.of(generalPoint));
        draft.setGeneralSection(generalSection);

        draft.setSummaries(List.of(summary("FR2024123456789SUM001", "FR"),
                summary("FR2024123456789SUM002", "DE")));
        draft.setJurisdictionSections(List.of(jurisdictionSection("FR2024123456789JUR001", "FR"),
                jurisdictionSection("FR2024123456789JUR002", "IT")));
        draft.setUtprAttributions(List.of(utprAttribution("FR2024123456789UTPR001", "FR"),
                utprAttribution("FR2024123456789UTPR002", "ES")));
        return draft;
    }

    private static GlobeReturn minimalDraft() {
        GlobeReturn draft = new GlobeReturn();

        MessageSpec messageSpec = new MessageSpec();
        messageSpec.setSendingEntityIn("123456789");
        messageSpec.setTransmittingCountry("FR");
        messageSpec.setReceivingCountry("FR");
        messageSpec.setMessageType("GIR");
        messageSpec.setWarning("Generated by Open GloBeXML test");
        messageSpec.setContact("contact@example.test");
        messageSpec.setMessageRefId("FR2024FR123456789D20260101000000");
        messageSpec.setMessageTypeIndic("GIR101");
        messageSpec.setReportingPeriod(LocalDate.of(2024, 12, 31));
        messageSpec.setTimestamp(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
        draft.setMessageSpec(messageSpec);

        FilingEntity filingEntity = new FilingEntity();
        filingEntity.setName("Open GloBeXML SAS");
        Tin tin = new Tin("123456789");
        tin.setIssuedBy("FR");
        tin.setTypeOfTin("GIR3001");
        filingEntity.setTinDetail(tin);
        filingEntity.setResidenceCountryCode("FR");
        filingEntity.setRole("GIR401");

        AccountingInfo accountingInfo = new AccountingInfo();
        accountingInfo.setConsolidatedFinancialStatementType("GIR501");
        accountingInfo.setFinancialAccountingStandard("IFRS");
        accountingInfo.setCurrencyCode("EUR");

        ReportingPeriod period = new ReportingPeriod();
        period.setStartDate(LocalDate.of(2024, 1, 1));
        period.setEndDate(LocalDate.of(2024, 12, 31));

        FilingInfo filingInfo = new FilingInfo();
        filingInfo.setFilingEntity(filingEntity);
        filingInfo.setAccountingInfo(accountingInfo);
        filingInfo.setPeriod(period);
        filingInfo.setMneGroupName("Open GloBeXML Group");
        filingInfo.setDocSpec(docSpec("FR2024123456789FILING"));
        draft.setFilingInfo(filingInfo);
        return draft;
    }

    private static Upe upe(String name, String tinValue) {
        Upe upe = new Upe();
        upe.setExcludedEntity(Boolean.FALSE);
        EntityIdentification identification = new EntityIdentification();
        identification.setName(name);
        identification.setResidenceCountryCodes(List.of("FR"));
        Tin tin = new Tin(tinValue);
        tin.setIssuedBy("FR");
        tin.setTypeOfTin("GIR3001");
        identification.setTins(List.of(tin));
        identification.setRules(List.of("GIR205"));
        identification.setGlobeStatuses(List.of("GIR301"));
        upe.setIdentification(identification);
        return upe;
    }

    private static Summary summary(String docRefId, String jurisdictionCode) {
        Summary summary = new Summary();
        summary.setDocSpec(docSpec(docRefId));
        summary.setRecipientJurisdictionCodes(List.of("FR"));
        summary.setJurisdictionCode(jurisdictionCode);
        return summary;
    }

    private static JurisdictionSection jurisdictionSection(String docRefId, String jurisdictionCode) {
        JurisdictionSection section = new JurisdictionSection();
        section.setDocSpec(docSpec(docRefId));
        section.setRecipientJurisdictionCodes(List.of("FR"));
        section.setJurisdictionCode(jurisdictionCode);
        section.setLocalCurrencyCode("EUR");
        section.setGlobeTax(new GlobeTax());
        return section;
    }

    private static UTPRAttribution utprAttribution(String docRefId, String jurisdictionCode) {
        UTPRAttribution attribution = new UTPRAttribution();
        attribution.setDocSpec(docSpec(docRefId));
        attribution.setRecipientJurisdictionCodes(List.of("FR"));

        UtprAttributionLine line = new UtprAttributionLine();
        line.setJurisdictionCode(jurisdictionCode);
        line.setUtprTopUpTaxCarryForward(BigDecimal.ZERO);
        line.setEmployees(BigDecimal.TEN);
        line.setTangibleAssetValue(BigDecimal.valueOf(1000));
        line.setUtprPercentage(BigDecimal.valueOf(0.125));
        line.setAllocatedTopUpTaxAmount(BigDecimal.valueOf(10));
        line.setAdditionalCashTaxExpense(BigDecimal.ONE);
        line.setUtprTopUpTaxCarriedForward(BigDecimal.ZERO);
        attribution.setAttributionLines(List.of(line));
        return attribution;
    }

    private static DocSpec docSpec(String docRefId) {
        DocSpec docSpec = new DocSpec();
        docSpec.setDocTypeIndic("OECD1");
        docSpec.setDocRefId(docRefId);
        return docSpec;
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

    private static void assertThrows(Runnable runnable, String message) {
        try {
            runnable.run();
        } catch (RuntimeException expected) {
            return;
        }
        throw new AssertionError(message);
    }
}
