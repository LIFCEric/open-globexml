package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Pragmatic first-version view of Deminimis-SimplifiedNMCECalc.
 */
public class DeMinimisSimplifiedNmceCalculation {

    private String basis;
    private BigDecimal revenue;
    private BigDecimal globeRevenue;
    private BigDecimal netGlobeIncome;
    private BigDecimal financialAccountingNetIncomeOrLoss;

    public boolean hasAnyValue() {
        return hasText(basis)
                || revenue != null
                || globeRevenue != null
                || netGlobeIncome != null
                || financialAccountingNetIncomeOrLoss != null;
    }

    public String getBasis() {
        return basis;
    }

    public void setBasis(String basis) {
        this.basis = basis;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public BigDecimal getGlobeRevenue() {
        return globeRevenue;
    }

    public void setGlobeRevenue(BigDecimal globeRevenue) {
        this.globeRevenue = globeRevenue;
    }

    public BigDecimal getNetGlobeIncome() {
        return netGlobeIncome;
    }

    public void setNetGlobeIncome(BigDecimal netGlobeIncome) {
        this.netGlobeIncome = netGlobeIncome;
    }

    public BigDecimal getFinancialAccountingNetIncomeOrLoss() {
        return financialAccountingNetIncomeOrLoss;
    }

    public void setFinancialAccountingNetIncomeOrLoss(BigDecimal financialAccountingNetIncomeOrLoss) {
        this.financialAccountingNetIncomeOrLoss = financialAccountingNetIncomeOrLoss;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
