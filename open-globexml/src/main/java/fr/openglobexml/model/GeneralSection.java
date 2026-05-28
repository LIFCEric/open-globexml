package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure organisationnelle du groupe declare.
 */
public class GeneralSection {

    private List<String> recipientJurisdictionCodes;
    private List<Upe> ultimateParentEntities;
    private List<ConstituentEntity> constituentEntities;
    private List<ExcludedEntity> excludedEntities;
    private List<OwnershipChange> ownershipChanges;
    private Boolean unreportedChangesInCorporateStructure;
    private String additionalInfo;

    public GeneralSection() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.ultimateParentEntities = new ArrayList<>();
        this.constituentEntities = new ArrayList<>();
        this.excludedEntities = new ArrayList<>();
        this.ownershipChanges = new ArrayList<>();
    }

    public boolean isComplete() {
        return hasValues(recipientJurisdictionCodes)
                && hasEntities()
                && unreportedChangesInCorporateStructure != null
                && ultimateParentEntities.stream().allMatch(entity -> entity != null && entity.isComplete())
                && constituentEntities.stream().allMatch(entity -> entity != null && entity.isComplete())
                && excludedEntities.stream().allMatch(entity -> entity != null && entity.isComplete())
                && ownershipChanges.stream().allMatch(change -> change != null && change.isComplete());
    }

    public boolean hasEntities() {
        return hasValues(ultimateParentEntities)
                || hasValues(constituentEntities)
                || hasValues(excludedEntities);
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

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }
}
