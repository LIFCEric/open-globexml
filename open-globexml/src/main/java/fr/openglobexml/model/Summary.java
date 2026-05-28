package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Synthese des informations par juridiction ou sous-groupe.
 */
@XsdTypeMapping(typeName = "SummaryType", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(
        name = "Summary",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/Summary",
        repeatable = true
)
public class Summary {

    @XsdElementMapping(
            name = "DocSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary/DocSpec",
            required = true
    )
    private DocSpec docSpec;

    @XsdElementMapping(name = "RecJurCode", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<String> recipientJurisdictionCodes;

    @XsdElementMapping(
            name = "JurisdictionName",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary/Jurisdiction/JurisdictionName"
    )
    private String jurisdictionCode;

    // TODO verify exact XSD mapping: Summary/Jurisdiction/Subgroup is repeatable.
    private String subgroupType;

    // TODO verify exact XSD mapping before replacing this simplified value with Tin.
    private String subgroupTin;

    @XsdElementMapping(
            name = "JurWithTaxingRights",
            namespace = "urn:oecd:ties:globe:v2",
            repeatable = true
    )
    private List<String> jurisdictionsWithTaxingRights;

    @XsdElementMapping(name = "SafeHarbour", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<String> safeHarbours;

    // Legacy single-value view of SafeHarbour.
    private String safeHarbour;

    @XsdElementMapping(name = "ETRRange", namespace = "urn:oecd:ties:globe:v2")
    private String etrRange;

    @XsdElementMapping(name = "NotApplicable", namespace = "urn:oecd:ties:globe:v2", path = "Summary/SBIE/NotApplicable")
    private Boolean sbieNotApplicable;

    @XsdElementMapping(name = "NoTut", namespace = "urn:oecd:ties:globe:v2", path = "Summary/SBIE/NoTut")
    private Boolean sbieNoTopUpTax;

    @XsdElementMapping(name = "QDMTTut", namespace = "urn:oecd:ties:globe:v2")
    private String qdmttTopUpTaxRange;

    @XsdElementMapping(name = "GLoBETut", namespace = "urn:oecd:ties:globe:v2")
    private String globeTopUpTaxRange;

    // TODO verify exact XSD mapping: DiffDomesticTut is nested below JurWithTaxingRights.
    private String differentDomesticTopUpTaxRange;

    // TODO verify exact XSD mapping: use AdditionalDataPoint for XML export.
    private String additionalInfo;

    @XsdElementMapping(name = "AdditionalDataPoint", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<AdditionalDataPoint> additionalDataPoints;

    public Summary() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.jurisdictionsWithTaxingRights = new ArrayList<>();
        this.safeHarbours = new ArrayList<>();
        this.additionalDataPoints = new ArrayList<>();
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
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

    public List<String> getJurisdictionsWithTaxingRights() {
        return jurisdictionsWithTaxingRights;
    }

    public void setJurisdictionsWithTaxingRights(List<String> jurisdictionsWithTaxingRights) {
        this.jurisdictionsWithTaxingRights = jurisdictionsWithTaxingRights != null ? jurisdictionsWithTaxingRights : new ArrayList<>();
    }

    public String getSafeHarbour() {
        if (safeHarbour != null) {
            return safeHarbour;
        }
        return safeHarbours != null && !safeHarbours.isEmpty() ? safeHarbours.get(0) : null;
    }

    public void setSafeHarbour(String safeHarbour) {
        this.safeHarbour = safeHarbour;
        this.safeHarbours.clear();
        if (safeHarbour != null) {
            this.safeHarbours.add(safeHarbour);
        }
    }

    public List<String> getSafeHarbours() {
        return safeHarbours;
    }

    public void setSafeHarbours(List<String> safeHarbours) {
        this.safeHarbours = safeHarbours != null ? safeHarbours : new ArrayList<>();
        this.safeHarbour = this.safeHarbours.isEmpty() ? null : this.safeHarbours.get(0);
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
