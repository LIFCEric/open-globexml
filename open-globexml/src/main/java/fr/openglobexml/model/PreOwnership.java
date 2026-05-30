package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

import java.math.BigDecimal;

/**
 * Detention anterieure a un changement de structure d'une CE.
 */
public class PreOwnership {

    @XsdElementMapping(name = "OwnershipType", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String ownershipType;

    @XsdElementMapping(name = "TIN", namespace = "urn:oecd:ties:globe:v2", required = true)
    private Tin tin;

    @XsdElementMapping(name = "PreOwnershipPercentage", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal preOwnershipPercentage;

    public PreOwnership() {
    }

    public boolean isComplete() {
        return hasText(ownershipType)
                && tin != null && tin.isComplete()
                && preOwnershipPercentage != null;
    }

    public String getOwnershipType() {
        return ownershipType;
    }

    public void setOwnershipType(String ownershipType) {
        this.ownershipType = ownershipType;
    }

    public Tin getTin() {
        return tin;
    }

    public void setTin(Tin tin) {
        this.tin = tin;
    }

    public BigDecimal getPreOwnershipPercentage() {
        return preOwnershipPercentage;
    }

    public void setPreOwnershipPercentage(BigDecimal preOwnershipPercentage) {
        this.preOwnershipPercentage = preOwnershipPercentage;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
