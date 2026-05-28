package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Bloc detaille des donnees GloBE par juridiction.
 */
public class JurisdictionSection {

    private List<String> recipientJurisdictionCodes;
    private String jurisdictionCode;
    private String subgroupType;
    private String subgroupTin;
    private SafeHarbourAndExclusion safeHarbourAndExclusion;
    private EtrComputation etrComputation;
    private TopUpTaxComputation topUpTaxComputation;
    private String additionalInfo;

    public JurisdictionSection() {
        this.recipientJurisdictionCodes = new ArrayList<>();
    }

    public boolean isComplete() {
        return recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
                && hasText(jurisdictionCode)
                && safeHarbourAndExclusion != null && safeHarbourAndExclusion.isComplete()
                && etrComputation != null && etrComputation.isComplete()
                && topUpTaxComputation != null && topUpTaxComputation.isComplete();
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

    public SafeHarbourAndExclusion getSafeHarbourAndExclusion() {
        return safeHarbourAndExclusion;
    }

    public void setSafeHarbourAndExclusion(SafeHarbourAndExclusion safeHarbourAndExclusion) {
        this.safeHarbourAndExclusion = safeHarbourAndExclusion;
    }

    public EtrComputation getEtrComputation() {
        return etrComputation;
    }

    public void setEtrComputation(EtrComputation etrComputation) {
        this.etrComputation = etrComputation;
    }

    public TopUpTaxComputation getTopUpTaxComputation() {
        return topUpTaxComputation;
    }

    public void setTopUpTaxComputation(TopUpTaxComputation topUpTaxComputation) {
        this.topUpTaxComputation = topUpTaxComputation;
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
