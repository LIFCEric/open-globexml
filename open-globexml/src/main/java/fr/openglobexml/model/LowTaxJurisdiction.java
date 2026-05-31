package fr.openglobexml.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * LowTaxJurisdiction block.
 */
public class LowTaxJurisdiction {

    private BigDecimal topUpTaxAmount;
    private List<LowTaxConstituentEntity> lowTaxConstituentEntities;
    private UtprJurisdiction utpr;

    public LowTaxJurisdiction() {
        this.lowTaxConstituentEntities = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return topUpTaxAmount != null
                || lowTaxConstituentEntities != null && !lowTaxConstituentEntities.isEmpty()
                || utpr != null && utpr.hasAnyValue();
    }

    public BigDecimal getTopUpTaxAmount() {
        return topUpTaxAmount;
    }

    public void setTopUpTaxAmount(BigDecimal topUpTaxAmount) {
        this.topUpTaxAmount = topUpTaxAmount;
    }

    public List<LowTaxConstituentEntity> getLowTaxConstituentEntities() {
        return lowTaxConstituentEntities;
    }

    public void setLowTaxConstituentEntities(List<LowTaxConstituentEntity> lowTaxConstituentEntities) {
        this.lowTaxConstituentEntities = lowTaxConstituentEntities != null
                ? lowTaxConstituentEntities
                : new ArrayList<>();
    }

    public UtprJurisdiction getUtpr() {
        return utpr;
    }

    public void setUtpr(UtprJurisdiction utpr) {
        this.utpr = utpr;
    }
}
