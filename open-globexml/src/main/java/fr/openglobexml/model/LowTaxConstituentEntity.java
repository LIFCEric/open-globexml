package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * LTCE entry.
 */
public class LowTaxConstituentEntity {

    private Tin tin;
    private List<IirAllocation> iirAllocations;

    public LowTaxConstituentEntity() {
        this.iirAllocations = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return hasTinValue(tin) || iirAllocations != null && !iirAllocations.isEmpty();
    }

    public Tin getTin() {
        return tin;
    }

    public void setTin(Tin tin) {
        this.tin = tin;
    }

    public List<IirAllocation> getIirAllocations() {
        return iirAllocations;
    }

    public void setIirAllocations(List<IirAllocation> iirAllocations) {
        this.iirAllocations = iirAllocations != null ? iirAllocations : new ArrayList<>();
    }

    private boolean hasTinValue(Tin value) {
        return value != null
                && (hasText(value.getValue())
                        || hasText(value.getIssuedBy())
                        || hasText(value.getTypeOfTin())
                        || value.getUnknown() != null);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
