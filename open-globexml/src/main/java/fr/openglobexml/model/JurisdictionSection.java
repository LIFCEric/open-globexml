package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Bloc detaille des donnees GloBE par juridiction.
 */
@XsdTypeMapping(typeName = "JurisdictionSectionType", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(
        name = "JurisdictionSection",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/JurisdictionSection",
        repeatable = true
)
public class JurisdictionSection {

    @XsdElementMapping(
            name = "DocSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/JurisdictionSection/DocSpec",
            required = true
    )
    private DocSpec docSpec;

    @XsdElementMapping(name = "RecJurCode", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<String> recipientJurisdictionCodes;

    @XsdElementMapping(name = "Jurisdiction", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String jurisdictionCode;

    // TODO verify exact XSD mapping: JurWithTaxingRights/Subgroup is repeatable.
    private String subgroupType;

    // TODO verify exact XSD mapping before replacing this simplified value with Tin.
    private String subgroupTin;

    @XsdElementMapping(name = "LocalCurrency", namespace = "urn:oecd:ties:globe:v2")
    private String localCurrencyCode;

    // TODO verify exact XSD mapping: this is a simplified view of ETR exceptions and safe harbours.
    private SafeHarbourAndExclusion safeHarbourAndExclusion;

    // TODO verify exact XSD mapping: this is a simplified view of GLoBETax/ETR.
    private EtrComputation etrComputation;

    // TODO verify exact XSD mapping: this is a simplified view of LowTaxJurisdiction and TopUpTax.
    private TopUpTaxComputation topUpTaxComputation;

    // TODO verify exact XSD mapping: use AdditionalDataPoint for XML export.
    private String additionalInfo;

    @XsdElementMapping(name = "AdditionalDataPoint", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<AdditionalDataPoint> additionalDataPoints;

    public JurisdictionSection() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.additionalDataPoints = new ArrayList<>();
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
                && hasText(jurisdictionCode)
                && (safeHarbourAndExclusion == null || safeHarbourAndExclusion.isComplete())
                && (etrComputation == null || etrComputation.isComplete())
                && (topUpTaxComputation == null || topUpTaxComputation.isComplete())
                && additionalDataPoints.stream().allMatch(point -> point != null && point.isComplete());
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

    public DocSpec getDocSpec() {
        return docSpec;
    }

    public void setDocSpec(DocSpec docSpec) {
        this.docSpec = docSpec;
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

    public String getLocalCurrencyCode() {
        return localCurrencyCode;
    }

    public void setLocalCurrencyCode(String localCurrencyCode) {
        this.localCurrencyCode = localCurrencyCode;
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

    public List<AdditionalDataPoint> getAdditionalDataPoints() {
        return additionalDataPoints;
    }

    public void setAdditionalDataPoints(List<AdditionalDataPoint> additionalDataPoints) {
        this.additionalDataPoints = additionalDataPoints != null ? additionalDataPoints : new ArrayList<>();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
