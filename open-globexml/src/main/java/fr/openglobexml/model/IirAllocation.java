package fr.openglobexml.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * IIR allocation for an LTCE.
 */
public class IirAllocation {

    private BigDecimal netGlobeIncome;
    private BigDecimal topUpTax;
    private List<ParentEntityAllocation> parentEntities;

    public IirAllocation() {
        this.parentEntities = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return netGlobeIncome != null
                || topUpTax != null
                || parentEntities != null && !parentEntities.isEmpty();
    }

    public BigDecimal getNetGlobeIncome() {
        return netGlobeIncome;
    }

    public void setNetGlobeIncome(BigDecimal netGlobeIncome) {
        this.netGlobeIncome = netGlobeIncome;
    }

    public BigDecimal getTopUpTax() {
        return topUpTax;
    }

    public void setTopUpTax(BigDecimal topUpTax) {
        this.topUpTax = topUpTax;
    }

    public List<ParentEntityAllocation> getParentEntities() {
        return parentEntities;
    }

    public void setParentEntities(List<ParentEntityAllocation> parentEntities) {
        this.parentEntities = parentEntities != null ? parentEntities : new ArrayList<>();
    }
}
