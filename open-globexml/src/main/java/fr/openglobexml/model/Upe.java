package fr.openglobexml.model;

/**
 * Entite mere ultime du groupe declare.
 */
public class Upe {

    private EntityIdentification identification;
    private Boolean excludedEntity;
    private String excludedUpeStatus;
    private String article1035JurisdictionCode;

    public Upe() {
    }

    public boolean isComplete() {
        return identification != null && identification.isComplete()
                && excludedEntity != null;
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
}
