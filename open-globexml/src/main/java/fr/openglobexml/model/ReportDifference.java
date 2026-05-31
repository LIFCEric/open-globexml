package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Optional difference report under JurWithTaxingRights.
 */
public class ReportDifference {

    private BigDecimal etrDifference;
    private AdjustedCoveredTaxDifference adjustedCoveredTaxDifference;
    private BigDecimal netGlobeDifference;
    private BigDecimal sbieDifference;
    private BigDecimal additionalCurrentTopUpTaxDifference;
    private BigDecimal topUpTaxDifference;
    private String electionsDifference;
    private BigDecimal qrtcIncome;
    private BigDecimal excessNegativeTaxCarryForward;
    private Boolean transitionDifference;

    public boolean hasAnyValue() {
        return etrDifference != null
                || adjustedCoveredTaxDifference != null && adjustedCoveredTaxDifference.hasAnyValue()
                || netGlobeDifference != null
                || sbieDifference != null
                || additionalCurrentTopUpTaxDifference != null
                || topUpTaxDifference != null
                || hasText(electionsDifference)
                || qrtcIncome != null
                || excessNegativeTaxCarryForward != null
                || transitionDifference != null;
    }

    public BigDecimal getEtrDifference() {
        return etrDifference;
    }

    public void setEtrDifference(BigDecimal etrDifference) {
        this.etrDifference = etrDifference;
    }

    public AdjustedCoveredTaxDifference getAdjustedCoveredTaxDifference() {
        return adjustedCoveredTaxDifference;
    }

    public void setAdjustedCoveredTaxDifference(AdjustedCoveredTaxDifference adjustedCoveredTaxDifference) {
        this.adjustedCoveredTaxDifference = adjustedCoveredTaxDifference;
    }

    public BigDecimal getNetGlobeDifference() {
        return netGlobeDifference;
    }

    public void setNetGlobeDifference(BigDecimal netGlobeDifference) {
        this.netGlobeDifference = netGlobeDifference;
    }

    public BigDecimal getSbieDifference() {
        return sbieDifference;
    }

    public void setSbieDifference(BigDecimal sbieDifference) {
        this.sbieDifference = sbieDifference;
    }

    public BigDecimal getAdditionalCurrentTopUpTaxDifference() {
        return additionalCurrentTopUpTaxDifference;
    }

    public void setAdditionalCurrentTopUpTaxDifference(BigDecimal additionalCurrentTopUpTaxDifference) {
        this.additionalCurrentTopUpTaxDifference = additionalCurrentTopUpTaxDifference;
    }

    public BigDecimal getTopUpTaxDifference() {
        return topUpTaxDifference;
    }

    public void setTopUpTaxDifference(BigDecimal topUpTaxDifference) {
        this.topUpTaxDifference = topUpTaxDifference;
    }

    public String getElectionsDifference() {
        return electionsDifference;
    }

    public void setElectionsDifference(String electionsDifference) {
        this.electionsDifference = electionsDifference;
    }

    public BigDecimal getQrtcIncome() {
        return qrtcIncome;
    }

    public void setQrtcIncome(BigDecimal qrtcIncome) {
        this.qrtcIncome = qrtcIncome;
    }

    public BigDecimal getExcessNegativeTaxCarryForward() {
        return excessNegativeTaxCarryForward;
    }

    public void setExcessNegativeTaxCarryForward(BigDecimal excessNegativeTaxCarryForward) {
        this.excessNegativeTaxCarryForward = excessNegativeTaxCarryForward;
    }

    public Boolean getTransitionDifference() {
        return transitionDifference;
    }

    public void setTransitionDifference(Boolean transitionDifference) {
        this.transitionDifference = transitionDifference;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
