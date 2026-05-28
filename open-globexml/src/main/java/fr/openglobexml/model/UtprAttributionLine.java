package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Ligne d'attribution UTPR pour une juridiction.
 */
public class UtprAttributionLine {

    private String jurisdictionCode;
    private BigDecimal utprPercentage;
    private BigDecimal allocatedTopUpTaxAmount;
    private String comment;

    public UtprAttributionLine() {
    }

    public boolean isComplete() {
        return hasText(jurisdictionCode)
                && utprPercentage != null
                && allocatedTopUpTaxAmount != null;
    }

    public String getJurisdictionCode() {
        return jurisdictionCode;
    }

    public void setJurisdictionCode(String jurisdictionCode) {
        this.jurisdictionCode = jurisdictionCode;
    }

    public BigDecimal getUtprPercentage() {
        return utprPercentage;
    }

    public void setUtprPercentage(BigDecimal utprPercentage) {
        this.utprPercentage = utprPercentage;
    }

    public BigDecimal getAllocatedTopUpTaxAmount() {
        return allocatedTopUpTaxAmount;
    }

    public void setAllocatedTopUpTaxAmount(BigDecimal allocatedTopUpTaxAmount) {
        this.allocatedTopUpTaxAmount = allocatedTopUpTaxAmount;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
