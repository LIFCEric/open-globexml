package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

import java.math.BigDecimal;

/**
 * Informations QUTPR rattachees a une entite constitutive.
 */
public class Qutpr {

    @XsdElementMapping(name = "Art9.3", namespace = "urn:oecd:ties:globe:v2", required = true)
    private Boolean art93;

    @XsdElementMapping(name = "AggOwnership", namespace = "urn:oecd:ties:globe:v2")
    private BigDecimal aggregateOwnership;

    @XsdElementMapping(name = "UPEOwnership", namespace = "urn:oecd:ties:globe:v2")
    private Boolean upeOwnership;

    public Qutpr() {
    }

    public boolean isComplete() {
        return art93 != null;
    }

    public boolean hasAnyValue() {
        return art93 != null || aggregateOwnership != null || upeOwnership != null;
    }

    public Boolean getArt93() {
        return art93;
    }

    public void setArt93(Boolean art93) {
        this.art93 = art93;
    }

    public BigDecimal getAggregateOwnership() {
        return aggregateOwnership;
    }

    public void setAggregateOwnership(BigDecimal aggregateOwnership) {
        this.aggregateOwnership = aggregateOwnership;
    }

    public Boolean getUpeOwnership() {
        return upeOwnership;
    }

    public void setUpeOwnership(Boolean upeOwnership) {
        this.upeOwnership = upeOwnership;
    }
}
