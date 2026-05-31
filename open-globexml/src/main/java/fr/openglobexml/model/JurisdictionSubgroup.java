package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Subgroup reference used under JurWithTaxingRights and ETR.
 */
public class JurisdictionSubgroup {

    private Tin tin;
    private List<String> typeOfSubGroups;

    public JurisdictionSubgroup() {
        this.typeOfSubGroups = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return hasTinValue(tin) || hasTextValue(typeOfSubGroups);
    }

    public boolean isComplete() {
        return tin != null && tin.isComplete() && hasTextValue(typeOfSubGroups);
    }

    public Tin getTin() {
        return tin;
    }

    public void setTin(Tin tin) {
        this.tin = tin;
    }

    public List<String> getTypeOfSubGroups() {
        return typeOfSubGroups;
    }

    public void setTypeOfSubGroups(List<String> typeOfSubGroups) {
        this.typeOfSubGroups = typeOfSubGroups != null ? typeOfSubGroups : new ArrayList<>();
    }

    private boolean hasTinValue(Tin value) {
        return value != null
                && (hasText(value.getValue())
                        || hasText(value.getIssuedBy())
                        || hasText(value.getTypeOfTin())
                        || value.getUnknown() != null);
    }

    private boolean hasTextValue(List<String> values) {
        return values != null && values.stream().anyMatch(this::hasText);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
