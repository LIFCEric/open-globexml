package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

import java.math.BigDecimal;

/**
 * Ligne d'attribution UTPR pour une juridiction.
 */
@XsdElementMapping(
        name = "Attribution",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution",
        required = true,
        repeatable = true
)
public class UtprAttributionLine {

    @XsdElementMapping(name = "ResCountryCode", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String jurisdictionCode;

    @XsdElementMapping(name = "UTPRTopUpTaxCarryForward", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal utprTopUpTaxCarryForward;

    @XsdElementMapping(name = "Employees", namespace = "urn:oecd:ties:globe:v2")
    private BigDecimal employees;

    @XsdElementMapping(name = "TangibleAssetValue", namespace = "urn:oecd:ties:globe:v2")
    private BigDecimal tangibleAssetValue;

    @XsdElementMapping(name = "UTPRPercentage", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal utprPercentage;

    @XsdElementMapping(name = "UTPRTopUpTaxAttributed", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal allocatedTopUpTaxAmount;

    @XsdElementMapping(name = "AddCashTaxExpense", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal additionalCashTaxExpense;

    @XsdElementMapping(name = "UTPRTopUpTaxCarriedForward", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal utprTopUpTaxCarriedForward;

    // Internal note only: Attribution has no direct Comment element in the GLOBE XML schema.
    private String comment;

    public UtprAttributionLine() {
    }

    public boolean isComplete() {
        return hasText(jurisdictionCode)
                && utprTopUpTaxCarryForward != null
                && utprPercentage != null
                && allocatedTopUpTaxAmount != null
                && additionalCashTaxExpense != null
                && utprTopUpTaxCarriedForward != null;
    }

    public String getJurisdictionCode() {
        return jurisdictionCode;
    }

    public void setJurisdictionCode(String jurisdictionCode) {
        this.jurisdictionCode = jurisdictionCode;
    }

    public BigDecimal getUtprTopUpTaxCarryForward() {
        return utprTopUpTaxCarryForward;
    }

    public void setUtprTopUpTaxCarryForward(BigDecimal utprTopUpTaxCarryForward) {
        this.utprTopUpTaxCarryForward = utprTopUpTaxCarryForward;
    }

    public BigDecimal getEmployees() {
        return employees;
    }

    public void setEmployees(BigDecimal employees) {
        this.employees = employees;
    }

    public BigDecimal getTangibleAssetValue() {
        return tangibleAssetValue;
    }

    public void setTangibleAssetValue(BigDecimal tangibleAssetValue) {
        this.tangibleAssetValue = tangibleAssetValue;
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

    public BigDecimal getAdditionalCashTaxExpense() {
        return additionalCashTaxExpense;
    }

    public void setAdditionalCashTaxExpense(BigDecimal additionalCashTaxExpense) {
        this.additionalCashTaxExpense = additionalCashTaxExpense;
    }

    public BigDecimal getUtprTopUpTaxCarriedForward() {
        return utprTopUpTaxCarriedForward;
    }

    public void setUtprTopUpTaxCarriedForward(BigDecimal utprTopUpTaxCarriedForward) {
        this.utprTopUpTaxCarriedForward = utprTopUpTaxCarriedForward;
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
