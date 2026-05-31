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

    @XsdElementMapping(name = "JurWithTaxingRights", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<JurisdictionTaxingRight> taxingRights;

    @XsdElementMapping(name = "LocalCurrency", namespace = "urn:oecd:ties:globe:v2")
    private String localCurrencyCode;

    // Facade simplifiee conservee pour la saisie progressive des regimes et exclusions.
    private SafeHarbourAndExclusion safeHarbourAndExclusion;

    // Facade simplifiee conservee pour le calcul ETR synthetique.
    private EtrComputation etrComputation;

    // Facade simplifiee conservee pour le calcul d'impot complementaire synthetique.
    private TopUpTaxComputation topUpTaxComputation;

    @XsdElementMapping(name = "GLoBETax", namespace = "urn:oecd:ties:globe:v2", required = true)
    private GlobeTax globeTax;

    @XsdElementMapping(name = "LowTaxJurisdiction", namespace = "urn:oecd:ties:globe:v2")
    private LowTaxJurisdiction lowTaxJurisdiction;

    // TODO verify exact XSD mapping: use AdditionalDataPoint for XML export.
    private String additionalInfo;

    @XsdElementMapping(name = "AdditionalDataPoint", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<AdditionalDataPoint> additionalDataPoints;

    public JurisdictionSection() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.taxingRights = new ArrayList<>();
        this.globeTax = new GlobeTax();
        this.additionalDataPoints = new ArrayList<>();
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
                && hasText(jurisdictionCode)
                && globeTax != null
                && additionalDataPoints.stream().allMatch(point -> point != null && point.isComplete());
    }

    public String getDisplayName() {
        String primaryTin = getSubgroupTin();
        if (hasText(jurisdictionCode) && hasText(primaryTin)) {
            return jurisdictionCode + " - " + primaryTin;
        }
        if (hasText(jurisdictionCode)) {
            return jurisdictionCode;
        }
        if (hasText(primaryTin)) {
            return primaryTin;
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

    public List<JurisdictionTaxingRight> getTaxingRights() {
        return taxingRights;
    }

    public void setTaxingRights(List<JurisdictionTaxingRight> taxingRights) {
        this.taxingRights = taxingRights != null ? taxingRights : new ArrayList<>();
    }

    /**
     * Legacy accessor kept while older screens migrate away from the flat subgroup fields.
     */
    public String getSubgroupType() {
        JurisdictionSubgroup subgroup = getPrimaryTaxingRightSubgroup();
        if (subgroup == null || subgroup.getTypeOfSubGroups() == null || subgroup.getTypeOfSubGroups().isEmpty()) {
            return null;
        }
        return subgroup.getTypeOfSubGroups().get(0);
    }

    /**
     * Legacy mutator kept as a facade over the first taxing-right subgroup.
     */
    public void setSubgroupType(String subgroupType) {
        JurisdictionSubgroup subgroup = ensurePrimaryTaxingRightSubgroup();
        subgroup.getTypeOfSubGroups().clear();
        if (hasText(subgroupType)) {
            subgroup.getTypeOfSubGroups().add(subgroupType);
        }
    }

    /**
     * Legacy accessor kept while older screens migrate away from the flat subgroup fields.
     */
    public String getSubgroupTin() {
        JurisdictionSubgroup subgroup = getPrimaryTaxingRightSubgroup();
        Tin tin = subgroup != null ? subgroup.getTin() : null;
        return tin != null ? tin.getValue() : null;
    }

    /**
     * Legacy mutator kept as a facade over the first taxing-right subgroup.
     */
    public void setSubgroupTin(String subgroupTin) {
        JurisdictionSubgroup subgroup = ensurePrimaryTaxingRightSubgroup();
        if (subgroup.getTin() == null) {
            subgroup.setTin(new Tin());
        }
        subgroup.getTin().setValue(subgroupTin);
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

    public GlobeTax getGlobeTax() {
        return globeTax;
    }

    public void setGlobeTax(GlobeTax globeTax) {
        this.globeTax = globeTax;
    }

    public LowTaxJurisdiction getLowTaxJurisdiction() {
        return lowTaxJurisdiction;
    }

    public void setLowTaxJurisdiction(LowTaxJurisdiction lowTaxJurisdiction) {
        this.lowTaxJurisdiction = lowTaxJurisdiction;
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

    private JurisdictionSubgroup getPrimaryTaxingRightSubgroup() {
        if (taxingRights == null || taxingRights.isEmpty()) {
            return null;
        }
        JurisdictionTaxingRight taxingRight = taxingRights.get(0);
        if (taxingRight == null
                || taxingRight.getSubgroups() == null
                || taxingRight.getSubgroups().isEmpty()) {
            return null;
        }
        return taxingRight.getSubgroups().get(0);
    }

    private JurisdictionSubgroup ensurePrimaryTaxingRightSubgroup() {
        if (taxingRights == null) {
            taxingRights = new ArrayList<>();
        }
        if (taxingRights.isEmpty()) {
            taxingRights.add(new JurisdictionTaxingRight());
        }
        JurisdictionTaxingRight taxingRight = taxingRights.get(0);
        if (taxingRight == null) {
            taxingRight = new JurisdictionTaxingRight();
            taxingRights.set(0, taxingRight);
        }
        if (taxingRight.getSubgroups() == null) {
            taxingRight.setSubgroups(new ArrayList<>());
        }
        if (taxingRight.getSubgroups().isEmpty()) {
            taxingRight.getSubgroups().add(new JurisdictionSubgroup());
        }
        JurisdictionSubgroup subgroup = taxingRight.getSubgroups().get(0);
        if (subgroup == null) {
            subgroup = new JurisdictionSubgroup();
            taxingRight.getSubgroups().set(0, subgroup);
        }
        return subgroup;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
