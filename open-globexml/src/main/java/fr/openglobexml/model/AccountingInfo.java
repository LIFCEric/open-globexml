package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Informations comptables utilisees pour la declaration.
 */
@XsdElementMapping(
        name = "AccountingInfo",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/FilingInfo/AccountingInfo",
        required = true
)
public class AccountingInfo {

    @XsdElementMapping(name = "CFSofUPE", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String consolidatedFinancialStatementType;

    @XsdElementMapping(name = "FAS", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String financialAccountingStandard;

    @XsdElementMapping(name = "Currency", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String currencyCode;

    public AccountingInfo() {
    }

    public boolean isComplete() {
        return hasText(consolidatedFinancialStatementType)
                && hasText(financialAccountingStandard)
                && hasText(currencyCode);
    }

    public String getConsolidatedFinancialStatementType() {
        return consolidatedFinancialStatementType;
    }

    public void setConsolidatedFinancialStatementType(String consolidatedFinancialStatementType) {
        this.consolidatedFinancialStatementType = consolidatedFinancialStatementType;
    }

    public String getFinancialAccountingStandard() {
        return financialAccountingStandard;
    }

    public void setFinancialAccountingStandard(String financialAccountingStandard) {
        this.financialAccountingStandard = financialAccountingStandard;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
