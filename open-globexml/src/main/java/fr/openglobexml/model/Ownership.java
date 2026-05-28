package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Lien de detention entre une entite et son proprietaire.
 */
public class Ownership {

    private String ownershipType;
    private String ownerTin;
    private BigDecimal ownershipPercentage;

    public Ownership() {
    }

    public boolean isComplete() {
        return hasText(ownershipType)
                && hasText(ownerTin)
                && ownershipPercentage != null;
    }

    public String getOwnershipType() {
        return ownershipType;
    }

    public void setOwnershipType(String ownershipType) {
        this.ownershipType = ownershipType;
    }

    public String getOwnerTin() {
        return ownerTin;
    }

    public void setOwnerTin(String ownerTin) {
        this.ownerTin = ownerTin;
    }

    public BigDecimal getOwnershipPercentage() {
        return ownershipPercentage;
    }

    public void setOwnershipPercentage(BigDecimal ownershipPercentage) {
        this.ownershipPercentage = ownershipPercentage;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
