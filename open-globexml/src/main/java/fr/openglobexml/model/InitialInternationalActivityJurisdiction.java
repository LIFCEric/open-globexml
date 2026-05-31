package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Other jurisdiction entry for InitialInternationalActivity.
 */
public class InitialInternationalActivityJurisdiction {

    private String jurisdictionCode;
    private BigDecimal tangibleAssetValue;

    public boolean hasAnyValue() {
        return hasText(jurisdictionCode) || tangibleAssetValue != null;
    }

    public String getJurisdictionCode() {
        return jurisdictionCode;
    }

    public void setJurisdictionCode(String jurisdictionCode) {
        this.jurisdictionCode = jurisdictionCode;
    }

    public BigDecimal getTangibleAssetValue() {
        return tangibleAssetValue;
    }

    public void setTangibleAssetValue(BigDecimal tangibleAssetValue) {
        this.tangibleAssetValue = tangibleAssetValue;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
