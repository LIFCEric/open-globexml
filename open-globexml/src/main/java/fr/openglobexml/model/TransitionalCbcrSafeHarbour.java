package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Transitional CbCR Safe Harbour amounts.
 */
public class TransitionalCbcrSafeHarbour {

    private BigDecimal revenue;
    private BigDecimal profit;
    private BigDecimal incomeTax;

    public boolean hasAnyValue() {
        return revenue != null || profit != null || incomeTax != null;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    public void setProfit(BigDecimal profit) {
        this.profit = profit;
    }

    public BigDecimal getIncomeTax() {
        return incomeTax;
    }

    public void setIncomeTax(BigDecimal incomeTax) {
        this.incomeTax = incomeTax;
    }
}
