package fr.openglobexml.model;

/**
 * Informations comptables utilisees pour la declaration.
 */
public class AccountingInfo {

    private String consolidatedFinancialStatementType;
    private String financialAccountingStandard;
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
