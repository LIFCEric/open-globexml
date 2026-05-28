package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Identification commune des entites UPE, CE, JV et JV Subsidiary.
 */
public class EntityIdentification {

    private String name;
    private List<String> residenceCountryCodes;
    private String tin;
    private String tinIssuedBy;
    private String tinType;
    private List<String> rules;
    private List<String> globeStatuses;

    public EntityIdentification() {
        this.residenceCountryCodes = new ArrayList<>();
        this.rules = new ArrayList<>();
        this.globeStatuses = new ArrayList<>();
    }

    public boolean isComplete() {
        return hasText(name) && residenceCountryCodes != null && !residenceCountryCodes.isEmpty();
    }

    public String getDisplayName() {
        if (hasText(name) && hasText(tin)) {
            return name + " (" + tin + ")";
        }
        if (hasText(name)) {
            return name;
        }
        if (hasText(tin)) {
            return tin;
        }
        return "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getResidenceCountryCodes() {
        return residenceCountryCodes;
    }

    public void setResidenceCountryCodes(List<String> residenceCountryCodes) {
        this.residenceCountryCodes = residenceCountryCodes != null ? residenceCountryCodes : new ArrayList<>();
    }

    public String getTin() {
        return tin;
    }

    public void setTin(String tin) {
        this.tin = tin;
    }

    public String getTinIssuedBy() {
        return tinIssuedBy;
    }

    public void setTinIssuedBy(String tinIssuedBy) {
        this.tinIssuedBy = tinIssuedBy;
    }

    public String getTinType() {
        return tinType;
    }

    public void setTinType(String tinType) {
        this.tinType = tinType;
    }

    public List<String> getRules() {
        return rules;
    }

    public void setRules(List<String> rules) {
        this.rules = rules != null ? rules : new ArrayList<>();
    }

    public List<String> getGlobeStatuses() {
        return globeStatuses;
    }

    public void setGlobeStatuses(List<String> globeStatuses) {
        this.globeStatuses = globeStatuses != null ? globeStatuses : new ArrayList<>();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
