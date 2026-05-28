package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Calcul des impots complementaires GloBE et domestiques.
 */
public class TopUpTaxComputation {

    private BigDecimal qdmttTopUpTax;
    private BigDecimal globeTopUpTax;
    private BigDecimal domesticTopUpTax;
    private BigDecimal allocatedTopUpTax;
    private BigDecimal residualTopUpTax;

    public TopUpTaxComputation() {
    }

    public boolean isComplete() {
        return qdmttTopUpTax != null
                && globeTopUpTax != null
                && domesticTopUpTax != null
                && allocatedTopUpTax != null
                && residualTopUpTax != null;
    }

    public BigDecimal getQdmttTopUpTax() {
        return qdmttTopUpTax;
    }

    public void setQdmttTopUpTax(BigDecimal qdmttTopUpTax) {
        this.qdmttTopUpTax = qdmttTopUpTax;
    }

    public BigDecimal getGlobeTopUpTax() {
        return globeTopUpTax;
    }

    public void setGlobeTopUpTax(BigDecimal globeTopUpTax) {
        this.globeTopUpTax = globeTopUpTax;
    }

    public BigDecimal getDomesticTopUpTax() {
        return domesticTopUpTax;
    }

    public void setDomesticTopUpTax(BigDecimal domesticTopUpTax) {
        this.domesticTopUpTax = domesticTopUpTax;
    }

    public BigDecimal getAllocatedTopUpTax() {
        return allocatedTopUpTax;
    }

    public void setAllocatedTopUpTax(BigDecimal allocatedTopUpTax) {
        this.allocatedTopUpTax = allocatedTopUpTax;
    }

    public BigDecimal getResidualTopUpTax() {
        return residualTopUpTax;
    }

    public void setResidualTopUpTax(BigDecimal residualTopUpTax) {
        this.residualTopUpTax = residualTopUpTax;
    }
}
