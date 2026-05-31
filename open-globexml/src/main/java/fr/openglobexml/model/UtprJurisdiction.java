package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * UTPR choice under LowTaxJurisdiction.
 */
public class UtprJurisdiction {

    public static final String MODE_SAFE_HARBOUR = "SAFE_HARBOUR";
    public static final String MODE_CALCULATION = "CALCULATION";

    private String mode;
    private BigDecimal citRate;
    private BigDecimal totalUtprTopUpTax;
    private BigDecimal article251TopUpTax;

    public boolean hasAnyValue() {
        return hasText(mode)
                || citRate != null
                || totalUtprTopUpTax != null
                || article251TopUpTax != null;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public BigDecimal getCitRate() {
        return citRate;
    }

    public void setCitRate(BigDecimal citRate) {
        this.citRate = citRate;
    }

    public BigDecimal getTotalUtprTopUpTax() {
        return totalUtprTopUpTax;
    }

    public void setTotalUtprTopUpTax(BigDecimal totalUtprTopUpTax) {
        this.totalUtprTopUpTax = totalUtprTopUpTax;
    }

    public BigDecimal getArticle251TopUpTax() {
        return article251TopUpTax;
    }

    public void setArticle251TopUpTax(BigDecimal article251TopUpTax) {
        this.article251TopUpTax = article251TopUpTax;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
