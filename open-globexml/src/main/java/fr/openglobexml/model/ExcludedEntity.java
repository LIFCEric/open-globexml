package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Entite exclue du champ de la declaration.
 */
@XsdElementMapping(
        name = "ExcludedEntity",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/ExcludedEntity",
        repeatable = true
)
public class ExcludedEntity {

    @XsdElementMapping(name = "Name", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String name;

    @XsdElementMapping(name = "Type", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String type;

    @XsdElementMapping(name = "Change", namespace = "urn:oecd:ties:globe:v2", required = true)
    private Boolean changedSincePreviousYear;

    public ExcludedEntity() {
    }

    public boolean isComplete() {
        return hasText(name) && hasText(type) && changedSincePreviousYear != null;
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
