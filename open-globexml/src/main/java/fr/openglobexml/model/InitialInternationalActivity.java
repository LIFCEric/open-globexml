package fr.openglobexml.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Initial international activity values under GLoBETax.
 */
public class InitialInternationalActivity {

    private LocalDate startDate;
    private String referenceJurisdictionCode;
    private BigDecimal referenceTangibleAssetValue;
    private List<InitialInternationalActivityJurisdiction> otherJurisdictions;
    private Integer numberOfJurisdictions;
    private BigDecimal sumTangibleAssetValue;

    public InitialInternationalActivity() {
        this.otherJurisdictions = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return startDate != null
                || hasText(referenceJurisdictionCode)
                || referenceTangibleAssetValue != null
                || otherJurisdictions != null && !otherJurisdictions.isEmpty()
                || numberOfJurisdictions != null
                || sumTangibleAssetValue != null;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getReferenceJurisdictionCode() {
        return referenceJurisdictionCode;
    }

    public void setReferenceJurisdictionCode(String referenceJurisdictionCode) {
        this.referenceJurisdictionCode = referenceJurisdictionCode;
    }

    public BigDecimal getReferenceTangibleAssetValue() {
        return referenceTangibleAssetValue;
    }

    public void setReferenceTangibleAssetValue(BigDecimal referenceTangibleAssetValue) {
        this.referenceTangibleAssetValue = referenceTangibleAssetValue;
    }

    public List<InitialInternationalActivityJurisdiction> getOtherJurisdictions() {
        return otherJurisdictions;
    }

    public void setOtherJurisdictions(List<InitialInternationalActivityJurisdiction> otherJurisdictions) {
        this.otherJurisdictions = otherJurisdictions != null ? otherJurisdictions : new ArrayList<>();
    }

    public Integer getNumberOfJurisdictions() {
        return numberOfJurisdictions;
    }

    public void setNumberOfJurisdictions(Integer numberOfJurisdictions) {
        this.numberOfJurisdictions = numberOfJurisdictions;
    }

    public BigDecimal getSumTangibleAssetValue() {
        return sumTangibleAssetValue;
    }

    public void setSumTangibleAssetValue(BigDecimal sumTangibleAssetValue) {
        this.sumTangibleAssetValue = sumTangibleAssetValue;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
