package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure organisationnelle du groupe declare.
 */
@XsdTypeMapping(typeName = "GeneralSectionType", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(
        name = "GeneralSection",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/GeneralSection"
)
public class GeneralSection {

    @XsdElementMapping(
            name = "DocSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/GeneralSection/DocSpec",
            required = true
    )
    private DocSpec docSpec;

    @XsdElementMapping(
            name = "RecJurCode",
            namespace = "urn:oecd:ties:globe:v2",
            required = true,
            repeatable = true
    )
    private List<String> recipientJurisdictionCodes;

    @XsdElementMapping(
            name = "UPE",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE",
            required = true,
            repeatable = true
    )
    private List<Upe> ultimateParentEntities;

    @XsdElementMapping(
            name = "CE",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE",
            repeatable = true
    )
    private List<ConstituentEntity> constituentEntities;

    @XsdElementMapping(
            name = "ExcludedEntity",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/ExcludedEntity",
            repeatable = true
    )
    private List<ExcludedEntity> excludedEntities;

    // TODO verify exact XSD mapping: OwnershipChange is nested below CE in CorporateStructureType.
    private List<OwnershipChange> ownershipChanges;

    @XsdElementMapping(
            name = "UnreportChangeCorpStr",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UnreportChangeCorpStr"
    )
    private Boolean unreportedChangesInCorporateStructure;

    // TODO verify exact XSD mapping: use AdditionalDataPoint for XML export.
    private String additionalInfo;

    @XsdElementMapping(
            name = "AdditionalDataPoint",
            namespace = "urn:oecd:ties:globe:v2",
            repeatable = true
    )
    private List<AdditionalDataPoint> additionalDataPoints;

    public GeneralSection() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.ultimateParentEntities = new ArrayList<>();
        this.constituentEntities = new ArrayList<>();
        this.excludedEntities = new ArrayList<>();
        this.ownershipChanges = new ArrayList<>();
        this.additionalDataPoints = new ArrayList<>();
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && hasValues(recipientJurisdictionCodes)
                && hasValues(ultimateParentEntities)
                && ultimateParentEntities.stream().allMatch(entity -> entity != null && entity.isComplete())
                && constituentEntities.stream().allMatch(entity -> entity != null && entity.isComplete())
                && excludedEntities.stream().allMatch(entity -> entity != null && entity.isComplete())
                && ownershipChanges.stream().allMatch(change -> change != null && change.isComplete())
                && additionalDataPoints.stream().allMatch(point -> point != null && point.isComplete());
    }

    public boolean hasEntities() {
        return hasValues(ultimateParentEntities)
                || hasValues(constituentEntities)
                || hasValues(excludedEntities);
    }

    public DocSpec getDocSpec() {
        return docSpec;
    }

    public void setDocSpec(DocSpec docSpec) {
        this.docSpec = docSpec;
    }

    public List<String> getRecipientJurisdictionCodes() {
        return recipientJurisdictionCodes;
    }

    public void setRecipientJurisdictionCodes(List<String> recipientJurisdictionCodes) {
        this.recipientJurisdictionCodes = recipientJurisdictionCodes != null ? recipientJurisdictionCodes : new ArrayList<>();
    }

    public List<Upe> getUltimateParentEntities() {
        return ultimateParentEntities;
    }

    public void setUltimateParentEntities(List<Upe> ultimateParentEntities) {
        this.ultimateParentEntities = ultimateParentEntities != null ? ultimateParentEntities : new ArrayList<>();
    }

    public List<ConstituentEntity> getConstituentEntities() {
        return constituentEntities;
    }

    public void setConstituentEntities(List<ConstituentEntity> constituentEntities) {
        this.constituentEntities = constituentEntities != null ? constituentEntities : new ArrayList<>();
    }

    public List<ExcludedEntity> getExcludedEntities() {
        return excludedEntities;
    }

    public void setExcludedEntities(List<ExcludedEntity> excludedEntities) {
        this.excludedEntities = excludedEntities != null ? excludedEntities : new ArrayList<>();
    }

    public List<OwnershipChange> getOwnershipChanges() {
        return ownershipChanges;
    }

    public void setOwnershipChanges(List<OwnershipChange> ownershipChanges) {
        this.ownershipChanges = ownershipChanges != null ? ownershipChanges : new ArrayList<>();
    }

    public Boolean getUnreportedChangesInCorporateStructure() {
        return unreportedChangesInCorporateStructure;
    }

    public void setUnreportedChangesInCorporateStructure(Boolean unreportedChangesInCorporateStructure) {
        this.unreportedChangesInCorporateStructure = unreportedChangesInCorporateStructure;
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

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }
}
