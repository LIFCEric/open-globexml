package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Synthese des informations par juridiction ou sous-groupe.
 */
public class Summary {

    private List<String> recipientJurisdictionCodes;
    private String jurisdictionCode;
    private String subgroupType;
    private String subgroupTin;
    private List<String> jurisdictionsWithTaxingRights;
    private String safeHarbour;
    private String etrRange;
    private Boolean sbieNotApplicable;
    private Boolean sbieNoTopUpTax;
    private String qdmttTopUpTaxRange;
    private String globeTopUpTaxRange;
    private String differentDomesticTopUpTaxRange;
    private String additionalInfo;

    public Summary() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.jurisdictionsWithTaxingRights = new ArrayList<>();
    }

    public boolean isComplete() {
        return recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
                && hasText(jurisdictionCode);
    }

    public String getDisplayName() {
        if (hasText(jurisdictionCode) && hasText(subgroupTin)) {
            return jurisdictionCode + " - " + subgroupTin;
        }
        if (hasText(jurisdictionCode)) {
            return jurisdictionCode;
        }
        if (hasText(subgroupTin)) {
            return subgroupTin;
        }
        return "";
    }

    public List<String> getRecipientJurisdictionCodes() {
        return recipientJurisdictionCodes;
    }

    public void setRecipientJurisdictionCodes(List<String> recipientJurisdictionCodes) {
        this.recipientJurisdictionCodes = recipientJurisdictionCodes != null ? recipientJurisdictionCodes : new ArrayList<>();
    }

    public String getJurisdictionCode() {
        return jurisdictionCode;
    }

    public void setJurisdictionCode(String jurisdictionCode) {
        this.jurisdictionCode = jurisdictionCode;
    }

    public String getSubgroupType() {
        return subgroupType;
    }

    public void setSubgroupType(String subgroupType) {
        this.subgroupType = subgroupType;
    }

    public String getSubgroupTin() {
        return subgroupTin;
    }

    public void setSubgroupTin(String subgroupTin) {
        this.subgroupTin = subgroupTin;
    }

    public List<String> getJurisdictionsWithTaxingRights() {
        return jurisdictionsWithTaxingRights;
    }

    public void setJurisdictionsWithTaxingRights(List<String> jurisdictionsWithTaxingRights) {
        this.jurisdictionsWithTaxingRights = jurisdictionsWithTaxingRights != null ? jurisdictionsWithTaxingRights : new ArrayList<>();
    }

    public String getSafeHarbour() {
        return safeHarbour;
    }

    public void setSafeHarbour(String safeHarbour) {
        this.safeHarbour = safeHarbour;
    }

    public String getEtrRange() {
        return etrRange;
    }

    public void setEtrRange(String etrRange) {
        this.etrRange = etrRange;
    }

    public Boolean getSbieNotApplicable() {
        return sbieNotApplicable;
    }

    public void setSbieNotApplicable(Boolean sbieNotApplicable) {
        this.sbieNotApplicable = sbieNotApplicable;
    }

    public Boolean getSbieNoTopUpTax() {
        return sbieNoTopUpTax;
    }

    public void setSbieNoTopUpTax(Boolean sbieNoTopUpTax) {
        this.sbieNoTopUpTax = sbieNoTopUpTax;
    }

    public String getQdmttTopUpTaxRange() {
        return qdmttTopUpTaxRange;
    }

    public void setQdmttTopUpTaxRange(String qdmttTopUpTaxRange) {
        this.qdmttTopUpTaxRange = qdmttTopUpTaxRange;
    }

    public String getGlobeTopUpTaxRange() {
        return globeTopUpTaxRange;
    }

    public void setGlobeTopUpTaxRange(String globeTopUpTaxRange) {
        this.globeTopUpTaxRange = globeTopUpTaxRange;
    }

    public String getDifferentDomesticTopUpTaxRange() {
        return differentDomesticTopUpTaxRange;
    }

    public void setDifferentDomesticTopUpTaxRange(String differentDomesticTopUpTaxRange) {
        this.differentDomesticTopUpTaxRange = differentDomesticTopUpTaxRange;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
