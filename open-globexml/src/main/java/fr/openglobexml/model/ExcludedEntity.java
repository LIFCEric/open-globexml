package fr.openglobexml.model;

/**
 * Entite exclue du champ de la declaration.
 */
public class ExcludedEntity {

    private String name;
    private String type;
    private Boolean changedSincePreviousYear;

    public ExcludedEntity() {
    }

    public boolean isComplete() {
        return hasText(name) && hasText(type);
    }

    public String getDisplayName() {
        if (hasText(name)) {
            return name;
        }
        if (hasText(type)) {
            return type;
        }
        return "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getChangedSincePreviousYear() {
        return changedSincePreviousYear;
    }

    public void setChangedSincePreviousYear(Boolean changedSincePreviousYear) {
        this.changedSincePreviousYear = changedSincePreviousYear;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
