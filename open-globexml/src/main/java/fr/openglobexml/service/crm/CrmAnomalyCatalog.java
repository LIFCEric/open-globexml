package fr.openglobexml.service.crm;

import java.util.Map;

public class CrmAnomalyCatalog {

    private static final Map<String, CrmAnomalySeverity> SEVERITIES = Map.of(
            "CV50008", CrmAnomalySeverity.INFORMATIVE,
            "CV50009", CrmAnomalySeverity.BLOCKING);

    public CrmAnomalySeverity severityOf(String code) {
        if (code == null || code.isBlank()) {
            return CrmAnomalySeverity.UNKNOWN;
        }
        return SEVERITIES.getOrDefault(code.trim().toUpperCase(), CrmAnomalySeverity.UNKNOWN);
    }

    public boolean isInformative(String code) {
        return severityOf(code) == CrmAnomalySeverity.INFORMATIVE;
    }

    public boolean isBlocking(String code) {
        return severityOf(code) == CrmAnomalySeverity.BLOCKING;
    }
}
