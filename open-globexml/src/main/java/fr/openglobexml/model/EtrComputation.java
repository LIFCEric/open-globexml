package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Calcul simplifie du taux effectif d'imposition GloBE.
 */
public class EtrComputation {

    private BigDecimal financialAccountingNetIncomeOrLoss;
    private BigDecimal globeIncomeOrLoss;
    private BigDecimal adjustedCoveredTaxes;
    private BigDecimal effectiveTaxRate;
    private BigDecimal substanceBasedIncomeExclusion;
    private BigDecimal additionalTopUpTax;

    public EtrComputation() {
    }

    public boolean isComplete() {
        return financialAccountingNetIncomeOrLoss != null
                && globeIncomeOrLoss != null
                && adjustedCoveredTaxes != null
                && effectiveTaxRate != null;
    }

    public BigDecimal getFinancialAccountingNetIncomeOrLoss() {
        return financialAccountingNetIncomeOrLoss;
    }

    public void setFinancialAccountingNetIncomeOrLoss(BigDecimal financialAccountingNetIncomeOrLoss) {
        this.financialAccountingNetIncomeOrLoss = financialAccountingNetIncomeOrLoss;
    }

    public BigDecimal getGlobeIncomeOrLoss() {
        return globeIncomeOrLoss;
    }

    public void setGlobeIncomeOrLoss(BigDecimal globeIncomeOrLoss) {
        this.globeIncomeOrLoss = globeIncomeOrLoss;
    }

    public BigDecimal getAdjustedCoveredTaxes() {
        return adjustedCoveredTaxes;
    }

    public void setAdjustedCoveredTaxes(BigDecimal adjustedCoveredTaxes) {
        this.adjustedCoveredTaxes = adjustedCoveredTaxes;
    }

    public BigDecimal getEffectiveTaxRate() {
        return effectiveTaxRate;
    }

    public void setEffectiveTaxRate(BigDecimal effectiveTaxRate) {
        this.effectiveTaxRate = effectiveTaxRate;
    }

    public BigDecimal getSubstanceBasedIncomeExclusion() {
        return substanceBasedIncomeExclusion;
    }

    public void setSubstanceBasedIncomeExclusion(BigDecimal substanceBasedIncomeExclusion) {
        this.substanceBasedIncomeExclusion = substanceBasedIncomeExclusion;
    }

    public BigDecimal getAdditionalTopUpTax() {
        return additionalTopUpTax;
    }

    public void setAdditionalTopUpTax(BigDecimal additionalTopUpTax) {
        this.additionalTopUpTax = additionalTopUpTax;
    }
}
