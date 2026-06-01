package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.util.ArrayList;
import java.util.Collections;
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

    @XsdElementMapping(name = "RecJurCode", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<String> recipientJurisdictionCodes;

    @XsdElementMapping(
            name = "JurisdictionName",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary/Jurisdiction/JurisdictionName"
    )
    private String jurisdictionCode;

    private JurisdictionSubgroup subgroup;

    /*
     * France-side entry keeps one subgroup per Summary. This compatibility list
     * lets validation detect legacy/imported data with several Subgroup nodes.
     */
    private List<JurisdictionSubgroup> subgroups;

    @XsdElementMapping(
            name = "JurWithTaxingRights",
            namespace = "urn:oecd:ties:globe:v2",
            repeatable = true
    )
    private List<SummaryTaxingRight> taxingRights;

    @XsdElementMapping(name = "SafeHarbour", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<String> safeHarbours;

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

    private String additionalInfo;

    @XsdElementMapping(name = "AdditionalDataPoint", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<AdditionalDataPoint> additionalDataPoints;

    @XsdElementMapping(
            name = "DocSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary/DocSpec",
            required = true
    )
    private DocSpec docSpec;

    public Summary() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.subgroups = new ArrayList<>();
        this.taxingRights = new ArrayList<>();
        this.safeHarbours = new ArrayList<>();
        this.additionalDataPoints = new ArrayList<>();
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && hasTextValue(recipientJurisdictionCodes)
                && hasText(jurisdictionCode)
                && hasCompleteSubgroupState()
                && hasCompleteTaxingRights()
                && hasCoherentConditionalData()
                && additionalDataPoints.stream().allMatch(point -> point != null && point.isComplete());
    }

    public boolean hasAnyValue() {
        return docSpec != null && hasDocSpecValue(docSpec)
                || hasTextValue(recipientJurisdictionCodes)
                || hasText(jurisdictionCode)
                || hasSubgroupValue()
                || hasTaxingRightValue()
                || hasTextValue(safeHarbours)
                || hasText(etrRange)
                || sbieNotApplicable != null
                || sbieNoTopUpTax != null
                || hasText(qdmttTopUpTaxRange)
                || hasText(globeTopUpTaxRange)
                || hasText(additionalInfo)
                || hasAdditionalDataPointValue(additionalDataPoints);
    }

    public String getDisplayName() {
        Tin tin = getSubgroupTinDetail();
        if (hasText(jurisdictionCode) && tin != null && hasText(tin.getValue())) {
            return jurisdictionCode + " - " + tin.getValue();
        }
        if (hasText(jurisdictionCode)) {
            return jurisdictionCode;
        }
        if (tin != null && hasText(tin.getValue())) {
            return tin.getValue();
        }
        return "";
    }

    public List<String> getRecipientJurisdictionCodes() {
        return recipientJurisdictionCodes;
    }

    public void setRecipientJurisdictionCodes(List<String> recipientJurisdictionCodes) {
        this.recipientJurisdictionCodes = recipientJurisdictionCodes != null
                ? recipientJurisdictionCodes
                : new ArrayList<>();
    }

    public String getJurisdictionCode() {
        return jurisdictionCode;
    }

    public void setJurisdictionCode(String jurisdictionCode) {
        this.jurisdictionCode = jurisdictionCode;
    }

    public JurisdictionSubgroup getSubgroup() {
        if (subgroup != null) {
            return subgroup;
        }
        return subgroups != null && !subgroups.isEmpty() ? subgroups.get(0) : null;
    }

    public void setSubgroup(JurisdictionSubgroup subgroup) {
        this.subgroup = subgroup;
        this.subgroups = new ArrayList<>();
        if (subgroup != null) {
            this.subgroups.add(subgroup);
        }
    }

    public List<JurisdictionSubgroup> getSubgroups() {
        if (subgroups != null && !subgroups.isEmpty()) {
            return subgroups;
        }
        if (subgroup == null) {
            return Collections.emptyList();
        }
        List<JurisdictionSubgroup> values = new ArrayList<>();
        values.add(subgroup);
        return values;
    }

    public void setSubgroups(List<JurisdictionSubgroup> subgroups) {
        this.subgroups = subgroups != null ? subgroups : new ArrayList<>();
        this.subgroup = this.subgroups.isEmpty() ? null : this.subgroups.get(0);
    }

    public List<SummaryTaxingRight> getTaxingRights() {
        return taxingRights;
    }

    public void setTaxingRights(List<SummaryTaxingRight> taxingRights) {
        this.taxingRights = taxingRights != null ? taxingRights : new ArrayList<>();
    }

    public String getSubgroupType() {
        JurisdictionSubgroup currentSubgroup = getSubgroup();
        if (currentSubgroup == null
                || currentSubgroup.getTypeOfSubGroups() == null
                || currentSubgroup.getTypeOfSubGroups().isEmpty()) {
            return null;
        }
        return currentSubgroup.getTypeOfSubGroups().get(0);
    }

    public void setSubgroupType(String subgroupType) {
        JurisdictionSubgroup currentSubgroup = ensureSubgroup();
        currentSubgroup.getTypeOfSubGroups().clear();
        if (hasText(subgroupType)) {
            currentSubgroup.getTypeOfSubGroups().add(subgroupType);
        }
    }

    public String getSubgroupTin() {
        Tin tin = getSubgroupTinDetail();
        return tin != null ? tin.getValue() : null;
    }

    public void setSubgroupTin(String subgroupTin) {
        JurisdictionSubgroup currentSubgroup = ensureSubgroup();
        if (currentSubgroup.getTin() == null) {
            currentSubgroup.setTin(new Tin());
        }
        currentSubgroup.getTin().setValue(subgroupTin);
    }

    public List<String> getJurisdictionsWithTaxingRights() {
        List<String> jurisdictions = new ArrayList<>();
        if (taxingRights == null) {
            return jurisdictions;
        }
        for (SummaryTaxingRight taxingRight : taxingRights) {
            if (taxingRight != null && hasText(taxingRight.getJurisdictionName())) {
                jurisdictions.add(taxingRight.getJurisdictionName());
            }
        }
        return jurisdictions;
    }

    public void setJurisdictionsWithTaxingRights(List<String> jurisdictionsWithTaxingRights) {
        List<SummaryTaxingRight> values = new ArrayList<>();
        if (jurisdictionsWithTaxingRights != null) {
            for (String jurisdiction : jurisdictionsWithTaxingRights) {
                SummaryTaxingRight taxingRight = new SummaryTaxingRight();
                taxingRight.setJurisdictionName(jurisdiction);
                values.add(taxingRight);
            }
        }
        this.taxingRights = values;
    }

    public String getDifferentDomesticTopUpTaxRange() {
        if (taxingRights == null) {
            return null;
        }
        for (SummaryTaxingRight taxingRight : taxingRights) {
            if (taxingRight != null && hasText(taxingRight.getDiffDomesticTut())) {
                return taxingRight.getDiffDomesticTut();
            }
        }
        return null;
    }

    public void setDifferentDomesticTopUpTaxRange(String differentDomesticTopUpTaxRange) {
        if (taxingRights == null) {
            taxingRights = new ArrayList<>();
        }
        if (taxingRights.isEmpty()) {
            SummaryTaxingRight taxingRight = new SummaryTaxingRight();
            taxingRight.setDiffDomesticTut(differentDomesticTopUpTaxRange);
            taxingRights.add(taxingRight);
            return;
        }
        for (SummaryTaxingRight taxingRight : taxingRights) {
            if (taxingRight != null) {
                taxingRight.setDiffDomesticTut(differentDomesticTopUpTaxRange);
            }
        }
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

    public DocSpec getDocSpec() {
        return docSpec;
    }

    public void setDocSpec(DocSpec docSpec) {
        this.docSpec = docSpec;
    }

    private JurisdictionSubgroup ensureSubgroup() {
        JurisdictionSubgroup currentSubgroup = getSubgroup();
        if (currentSubgroup == null) {
            currentSubgroup = new JurisdictionSubgroup();
            setSubgroup(currentSubgroup);
        }
        return currentSubgroup;
    }

    private Tin getSubgroupTinDetail() {
        JurisdictionSubgroup currentSubgroup = getSubgroup();
        return currentSubgroup != null ? currentSubgroup.getTin() : null;
    }

    private boolean hasCompleteSubgroupState() {
        List<JurisdictionSubgroup> currentSubgroups = getSubgroups();
        if (currentSubgroups.size() > 1) {
            return false;
        }
        JurisdictionSubgroup currentSubgroup = getSubgroup();
        return currentSubgroup == null || !currentSubgroup.hasAnyValue() || currentSubgroup.isComplete();
    }

    private boolean hasCompleteTaxingRights() {
        if (taxingRights == null) {
            return true;
        }
        return taxingRights.stream()
                .allMatch(taxingRight -> taxingRight != null && taxingRight.isComplete());
    }

    private boolean hasCoherentConditionalData() {
        if (hasSummaryConditionalData() && !hasTaxingRightValue()) {
            return false;
        }
        if (hasTaxingRightValue() && requiresFullTopUpRanges()) {
            return hasText(globeTopUpTaxRange)
                    && hasText(etrRange)
                    && sbieNotApplicable != null
                    && sbieNoTopUpTax != null
                    && hasText(qdmttTopUpTaxRange);
        }
        if (containsValue(safeHarbours, "GIR1202")) {
            return hasText(etrRange)
                    && sbieNotApplicable != null
                    && sbieNoTopUpTax != null
                    && hasText(qdmttTopUpTaxRange);
        }
        return true;
    }

    private boolean requiresFullTopUpRanges() {
        return !hasTextValue(safeHarbours) || containsValue(safeHarbours, "GIR1206");
    }

    private boolean hasSummaryConditionalData() {
        return hasTextValue(safeHarbours)
                || hasText(etrRange)
                || sbieNotApplicable != null
                || sbieNoTopUpTax != null
                || hasText(qdmttTopUpTaxRange)
                || hasText(globeTopUpTaxRange);
    }

    private boolean hasSubgroupValue() {
        return getSubgroups().stream().anyMatch(value -> value != null && value.hasAnyValue());
    }

    private boolean hasTaxingRightValue() {
        return taxingRights != null && taxingRights.stream()
                .anyMatch(value -> value != null && value.hasAnyValue());
    }

    private boolean hasDocSpecValue(DocSpec value) {
        return hasText(value.getDocTypeIndic())
                || hasText(value.getDocRefId())
                || hasText(value.getCorrDocRefId());
    }

    private boolean hasAdditionalDataPointValue(List<AdditionalDataPoint> values) {
        return values != null && values.stream().anyMatch(point -> point != null && point.hasAnyValue());
    }

    private boolean hasTextValue(List<String> values) {
        return values != null && values.stream().anyMatch(this::hasText);
    }

    private boolean containsValue(List<String> values, String expectedValue) {
        if (values == null || expectedValue == null) {
            return false;
        }
        return values.stream().anyMatch(value -> expectedValue.equalsIgnoreCase(value != null ? value.trim() : null));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
