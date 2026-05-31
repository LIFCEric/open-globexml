package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * ParentEntity allocation under LTCE/IIR.
 */
public class ParentEntityAllocation {

    private Tin tin;
    private String residenceCountryCode;
    private BigDecimal otherOwnershipAllocation;
    private BigDecimal inclusionRatio;
    private BigDecimal topUpTaxShare;
    private BigDecimal iirOffset;
    private BigDecimal topUpTax;

    public boolean hasAnyValue() {
        return hasTinValue(tin)
                || hasText(residenceCountryCode)
                || otherOwnershipAllocation != null
                || inclusionRatio != null
                || topUpTaxShare != null
                || iirOffset != null
                || topUpTax != null;
    }

    public Tin getTin() {
        return tin;
    }

    public void setTin(Tin tin) {
        this.tin = tin;
    }

    public String getResidenceCountryCode() {
        return residenceCountryCode;
    }

    public void setResidenceCountryCode(String residenceCountryCode) {
        this.residenceCountryCode = residenceCountryCode;
    }

    public BigDecimal getOtherOwnershipAllocation() {
        return otherOwnershipAllocation;
    }

    public void setOtherOwnershipAllocation(BigDecimal otherOwnershipAllocation) {
        this.otherOwnershipAllocation = otherOwnershipAllocation;
    }

    public BigDecimal getInclusionRatio() {
        return inclusionRatio;
    }

    public void setInclusionRatio(BigDecimal inclusionRatio) {
        this.inclusionRatio = inclusionRatio;
    }

    public BigDecimal getTopUpTaxShare() {
        return topUpTaxShare;
    }

    public void setTopUpTaxShare(BigDecimal topUpTaxShare) {
        this.topUpTaxShare = topUpTaxShare;
    }

    public BigDecimal getIirOffset() {
        return iirOffset;
    }

    public void setIirOffset(BigDecimal iirOffset) {
        this.iirOffset = iirOffset;
    }

    public BigDecimal getTopUpTax() {
        return topUpTax;
    }

    public void setTopUpTax(BigDecimal topUpTax) {
        this.topUpTax = topUpTax;
    }

    private boolean hasTinValue(Tin value) {
        return value != null
                && (hasText(value.getValue())
                        || hasText(value.getIssuedBy())
                        || hasText(value.getTypeOfTin())
                        || value.getUnknown() != null);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
