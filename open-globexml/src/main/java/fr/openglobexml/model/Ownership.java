package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

import java.math.BigDecimal;

/**
 * Lien de detention entre une entite et son proprietaire.
 */
@XsdElementMapping(
        name = "Ownership",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/Ownership",
        required = true,
        repeatable = true
)
public class Ownership {

    @XsdElementMapping(name = "OwnershipType", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String ownershipType;

    @XsdElementMapping(name = "TIN", namespace = "urn:oecd:ties:globe:v2", required = true)
    private Tin ownerTin;

    @XsdElementMapping(name = "OwnershipPercentage", namespace = "urn:oecd:ties:globe:v2", required = true)
    private BigDecimal ownershipPercentage;

    public Ownership() {
    }

    public boolean isComplete() {
        return hasText(ownershipType)
                && ownerTin != null && ownerTin.isComplete()
                && ownershipPercentage != null;
    }

    public String getOwnershipType() {
        return ownershipType;
    }

    public void setOwnershipType(String ownershipType) {
        this.ownershipType = ownershipType;
    }

    public String getOwnerTin() {
        return ownerTin != null ? ownerTin.getValue() : null;
    }

    public void setOwnerTin(String ownerTin) {
        ensureOwnerTin().setValue(ownerTin);
    }

    public Tin getOwnerTinDetail() {
        return ownerTin;
    }

    public void setOwnerTinDetail(Tin ownerTin) {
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

    private Tin ensureOwnerTin() {
        if (ownerTin == null) {
            ownerTin = new Tin();
        }
        return ownerTin;
    }
}
