package fr.openglobexml.service.crm;

import fr.openglobexml.model.crm.CrmAnomaly;
import fr.openglobexml.model.crm.CrmControlResult;
import fr.openglobexml.model.crm.CrmGir;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Executable checks for CRM XML import.
 */
public class CrmImportServiceTest {

    public static void main(String[] args) {
        CrmImportServiceTest test = new CrmImportServiceTest();
        test.testAcceptedWithoutAnomaly();
        test.testAcceptedWithAnomalies();
        test.testRejectedWithBlockingAnomaly();
        test.testInvalidRootRejected();
        test.testEmptyXmlRejected();
        test.testXxeProtection();
    }

    public void testAcceptedWithoutAnomaly() {
        CrmImportResult result = importCrm("""
                <crmGir>
                  <InformationsCRM>
                    <CRMdate>2026-06-12T21:32:18</CRMdate>
                    <CRMnom>CRM_FICTIF_123456789.xml</CRMnom>
                  </InformationsCRM>
                  <IdentificationDepot>
                    <SIRENdeclarant>123456789</SIRENdeclarant>
                    <FichierDeposeNomInitial>FICTIF_2024_123456789.xml.gz</FichierDeposeNomInitial>
                    <ExerciceDeclareDateOuverture>2024-01-01</ExerciceDeclareDateOuverture>
                    <ExerciceDeclareDateCloture>2024-12-31</ExerciceDeclareDateCloture>
                    <MessageRefID>FR2024FR123456789D20260602094200</MessageRefID>
                  </IdentificationDepot>
                  <QualiteDepot>
                    <ResultatControles>Accept\u00E9</ResultatControles>
                    <DetailsAnomalies>
                      <NombreAnomalies>0</NombreAnomalies>
                    </DetailsAnomalies>
                  </QualiteDepot>
                </crmGir>
                """);

        assertTrue(result.isSuccess(), "Accepted CRM should import");
        CrmGir crm = result.getCrm();
        assertEquals(CrmControlResult.ACCEPTED, crm.getDepositQuality().getResult(),
                "ResultatControles should be mapped");
        assertTrue(crm.isAccepted(), "CRM should be accepted");
        assertTrue(!crm.hasAnomalies(), "CRM should have no anomalies");
        assertEquals(0, crm.getEffectiveAnomalyCount(), "Effective anomaly count should be 0");
        assertEquals(LocalDateTime.of(2026, 6, 12, 21, 32, 18),
                crm.getInformation().getCrmDate(), "CRM date should be parsed");
        assertEquals(LocalDate.of(2024, 1, 1),
                crm.getDepositIdentification().getFiscalYearStartDate(), "Fiscal start date should be parsed");
    }

    public void testAcceptedWithAnomalies() {
        CrmImportResult result = importCrm("""
                <crmGir>
                  <InformationsCRM>
                    <CRMdate>2026-06-12T21:32:18</CRMdate>
                    <CRMnom>CRM_FICTIF_RESERVES_123456789.xml</CRMnom>
                  </InformationsCRM>
                  <IdentificationDepot>
                    <SIRENdeclarant>123456789</SIRENdeclarant>
                    <FichierDeposeNomInitial>FICTIF_2024_123456789.xml.gz</FichierDeposeNomInitial>
                    <ExerciceDeclareDateOuverture>2024-01-01</ExerciceDeclareDateOuverture>
                    <ExerciceDeclareDateCloture>2024-12-31</ExerciceDeclareDateCloture>
                    <MessageRefID>FR2024FR123456789D20260602094200</MessageRefID>
                  </IdentificationDepot>
                  <QualiteDepot>
                    <ResultatControles>ACCEPTE</ResultatControles>
                    <DetailsAnomalies>
                      <NombreAnomalies>1</NombreAnomalies>
                      <Anomalie>
                        <DocRefID>FR2024123456789FIL20260602075331</DocRefID>
                        <AnomalieCode>CV50008</AnomalieCode>
                        <AnomalieDescriptif>Anomalie informative fictive.</AnomalieDescriptif>
                      </Anomalie>
                    </DetailsAnomalies>
                  </QualiteDepot>
                </crmGir>
                """);

        assertTrue(result.isSuccess(), "Accepted CRM with anomalies should import");
        CrmGir crm = result.getCrm();
        assertTrue(crm.isAccepted(), "CRM should be accepted");
        assertTrue(crm.hasAnomalies(), "CRM should expose anomalies");
        assertEquals(1, crm.getEffectiveAnomalyCount(), "Effective anomaly count should be 1");
        CrmAnomaly anomaly = crm.getDepositQuality().getAnomalyDetails().getAnomalies().get(0);
        assertEquals("CV50008", anomaly.getCode(), "Anomaly code should be imported");
        assertEquals(CrmAnomalySeverity.INFORMATIVE,
                new CrmAnomalyCatalog().severityOf(anomaly.getCode()), "Known informative code should be cataloged");
    }

    public void testRejectedWithBlockingAnomaly() {
        CrmImportResult result = importCrm("""
                <crmGir>
                  <InformationsCRM>
                    <CRMdate>2026-06-12T21:32:18</CRMdate>
                    <CRMnom>CRM_FICTIF_REJET_123456789.xml</CRMnom>
                  </InformationsCRM>
                  <IdentificationDepot>
                    <SIRENdeclarant>123456789</SIRENdeclarant>
                    <FichierDeposeNomInitial>FICTIF_2024_123456789.xml.gz</FichierDeposeNomInitial>
                    <ExerciceDeclareDateOuverture>2024-01-01</ExerciceDeclareDateOuverture>
                    <ExerciceDeclareDateCloture>2024-12-31</ExerciceDeclareDateCloture>
                    <MessageRefID>FR2024FR123456789D20260602094200</MessageRefID>
                  </IdentificationDepot>
                  <QualiteDepot>
                    <ResultatControles>Rejet\u00E9</ResultatControles>
                    <DetailsAnomalies>
                      <NombreAnomalies>1</NombreAnomalies>
                      <Anomalie>
                        <DocRefID>FR2024123456789FIL20260602075331</DocRefID>
                        <AnomalieCode>CV50009</AnomalieCode>
                        <AnomalieDescriptif>Anomalie bloquante fictive.</AnomalieDescriptif>
                      </Anomalie>
                    </DetailsAnomalies>
                  </QualiteDepot>
                </crmGir>
                """);

        assertTrue(result.isSuccess(), "Rejected CRM should import");
        assertTrue(result.getCrm().isRejected(), "CRM should be rejected");
        assertEquals(CrmControlResult.REJECTED, result.getCrm().getDepositQuality().getResult(),
                "Rejected result should be mapped");
        assertEquals(CrmAnomalySeverity.BLOCKING,
                new CrmAnomalyCatalog().severityOf("CV50009"), "Known blocking code should be cataloged");
    }

    public void testInvalidRootRejected() {
        CrmImportResult result = importCrm("<wrongRoot/>");

        assertTrue(!result.isSuccess(), "Invalid root should be refused");
        assertTrue(result.getCrm() == null, "Invalid root should not expose CRM data");
        assertTrue(result.getMessages().get(0).contains("crmGir"),
                "Invalid root should explain the expected root");
    }

    public void testEmptyXmlRejected() {
        CrmImportResult result = importCrm("");

        assertTrue(!result.isSuccess(), "Empty XML should be refused");
        assertTrue(result.getCrm() == null, "Empty XML should not expose CRM data");
    }

    public void testXxeProtection() {
        CrmImportResult result = importCrm("""
                <!DOCTYPE crmGir [
                  <!ENTITY xxe SYSTEM "file:///etc/passwd">
                ]>
                <crmGir>
                  <InformationsCRM>
                    <CRMnom>&xxe;</CRMnom>
                  </InformationsCRM>
                </crmGir>
                """);

        assertTrue(!result.isSuccess(), "CRM parser should refuse or neutralize DTD/XXE content");
        assertTrue(result.getCrm() == null, "XXE input should not expose CRM data");
    }

    private static CrmImportResult importCrm(String xml) {
        return new CrmImportService().importCrm(
                new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)),
                "crm-fictif.xml");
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
