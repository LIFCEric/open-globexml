package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdChoiceMapping;
import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Entite mere ultime du groupe declare.
 */
@XsdChoiceMapping(description = "CorporateStructure/UPE choice: ExcludedUPE or OtherUPE.")
@XsdElementMapping(
        name = "UPE",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE",
        required = true,
        repeatable = true
)
public class Upe {

    @XsdElementMapping(name = "ID", namespace = "urn:oecd:ties:globe:v2", required = true)
    private EntityIdentification identification;

    @XsdChoiceMapping(description = "true maps to ExcludedUPE; false maps to OtherUPE.")
    private Boolean excludedEntity;

    @XsdElementMapping(name = "ExcludedUPEStatus", namespace = "urn:oecd:ties:globe:v2")
    private String excludedUpeStatus;

    @XsdElementMapping(name = "Art10.3.5", namespace = "urn:oecd:ties:globe:v2")
    private String article1035JurisdictionCode;

    public Upe() {
    }

    public boolean isComplete() {
        return identification != null && identification.isComplete()
                && excludedEntity != null
                && (!Boolean.TRUE.equals(excludedEntity) || hasText(excludedUpeStatus));
    }

    public String getDisplayName() {
        return identification != null ? identification.getDisplayName() : "";
    }

    public EntityIdentification getIdentification() {
        return identification;
    }

    public void setIdentification(EntityIdentification identification) {
        this.identification = identification;
    }

    public Boolean getExcludedEntity() {
        return excludedEntity;
    }

    public void setExcludedEntity(Boolean excludedEntity) {
        this.excludedEntity = excludedEntity;
    }

    public String getExcludedUpeStatus() {
        return excludedUpeStatus;
    }

    public void setExcludedUpeStatus(String excludedUpeStatus) {
        this.excludedUpeStatus = excludedUpeStatus;
    }

    public String getArticle1035JurisdictionCode() {
        return article1035JurisdictionCode;
    }

    public void setArticle1035JurisdictionCode(String article1035JurisdictionCode) {
        this.article1035JurisdictionCode = article1035JurisdictionCode;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
