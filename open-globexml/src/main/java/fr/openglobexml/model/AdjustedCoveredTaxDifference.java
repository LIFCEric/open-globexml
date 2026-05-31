package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Detail of AdjCoveredTaxDifference.
 */
public class AdjustedCoveredTaxDifference {

    private BigDecimal aggregateCurrentTaxExpense;
    private BigDecimal qrtcExpense;
    private BigDecimal otherTaxCredits;
    private BigDecimal deferredTaxExpense;

    public boolean hasAnyValue() {
        return aggregateCurrentTaxExpense != null
                || qrtcExpense != null
                || otherTaxCredits != null
                || deferredTaxExpense != null;
    }

    public BigDecimal getAggregateCurrentTaxExpense() {
        return aggregateCurrentTaxExpense;
    }

    public void setAggregateCurrentTaxExpense(BigDecimal aggregateCurrentTaxExpense) {
        this.aggregateCurrentTaxExpense = aggregateCurrentTaxExpense;
    }

    public BigDecimal getQrtcExpense() {
        return qrtcExpense;
    }

    public void setQrtcExpense(BigDecimal qrtcExpense) {
        this.qrtcExpense = qrtcExpense;
    }

    public BigDecimal getOtherTaxCredits() {
        return otherTaxCredits;
    }

    public void setOtherTaxCredits(BigDecimal otherTaxCredits) {
        this.otherTaxCredits = otherTaxCredits;
    }

    public BigDecimal getDeferredTaxExpense() {
        return deferredTaxExpense;
    }

    public void setDeferredTaxExpense(BigDecimal deferredTaxExpense) {
        this.deferredTaxExpense = deferredTaxExpense;
    }
}
