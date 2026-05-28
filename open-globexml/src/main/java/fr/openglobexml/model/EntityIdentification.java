package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Identification commune des entites UPE, CE, JV et JV Subsidiary.
 */
@XsdTypeMapping(typeName = "ID_Type", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(name = "ID", namespace = "urn:oecd:ties:globe:v2")
public class EntityIdentification {

    @XsdElementMapping(name = "Name", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String name;

    @XsdElementMapping(
            name = "ResCountryCode",
            namespace = "urn:oecd:ties:globe:v2",
            required = true,
            repeatable = true
    )
    private List<String> residenceCountryCodes;

    @XsdElementMapping(
            name = "TIN",
            namespace = "urn:oecd:ties:globe:v2",
            required = true,
            repeatable = true
    )
    private List<Tin> tins;

    @XsdElementMapping(
            name = "Rules",
            namespace = "urn:oecd:ties:globe:v2",
            required = true,
            repeatable = true
    )
    private List<String> rules;

    @XsdElementMapping(
            name = "GlobeStatus",
            namespace = "urn:oecd:ties:globe:v2",
            required = true,
            repeatable = true
    )
    private List<String> globeStatuses;

    public EntityIdentification() {
        this.residenceCountryCodes = new ArrayList<>();
        this.tins = new ArrayList<>();
        this.rules = new ArrayList<>();
        this.globeStatuses = new ArrayList<>();
    }

    public boolean isComplete() {
        // TODO verify exact XSD mapping for ExcludedUPE_ID_Type, where some ID fields are optional.
        return hasText(name)
                && hasValues(residenceCountryCodes)
                && hasValues(tins)
                && tins.stream().allMatch(tin -> tin != null && tin.isComplete())
                && hasValues(rules)
                && hasValues(globeStatuses);
    }

    public String getDisplayName() {
        if (hasText(name) && hasText(getTin())) {
            return name + " (" + getTin() + ")";
        }
        if (hasText(name)) {
            return name;
        }
        if (hasText(getTin())) {
            return getTin();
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
        Tin primaryTin = getPrimaryTin();
        return primaryTin != null ? primaryTin.getValue() : null;
    }

    public void setTin(String tin) {
        ensurePrimaryTin().setValue(tin);
    }

    public List<Tin> getTins() {
        return tins;
    }

    public void setTins(List<Tin> tins) {
        this.tins = tins != null ? tins : new ArrayList<>();
    }

    public String getTinIssuedBy() {
        Tin primaryTin = getPrimaryTin();
        return primaryTin != null ? primaryTin.getIssuedBy() : null;
    }

    public void setTinIssuedBy(String tinIssuedBy) {
        ensurePrimaryTin().setIssuedBy(tinIssuedBy);
    }

    public String getTinType() {
        Tin primaryTin = getPrimaryTin();
        return primaryTin != null ? primaryTin.getTypeOfTin() : null;
    }

    public void setTinType(String tinType) {
        ensurePrimaryTin().setTypeOfTin(tinType);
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

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }

    private Tin getPrimaryTin() {
        return hasValues(tins) ? tins.get(0) : null;
    }

    private Tin ensurePrimaryTin() {
        if (tins == null) {
            tins = new ArrayList<>();
        }
        if (tins.isEmpty()) {
            tins.add(new Tin());
        }
        return tins.get(0);
    }
}
