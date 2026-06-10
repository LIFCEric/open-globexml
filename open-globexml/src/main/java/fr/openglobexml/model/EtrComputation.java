package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * Calcul simplifie du taux effectif d'imposition GloBE.
 */
public class EtrComputation {

    private BigDecimal financialAccountingNetIncomeOrLoss;
    private BigDecimal adjustedFinancialAccountingNetIncomeOrLoss;
    private BigDecimal globeIncomeOrLoss;
    private BigDecimal adjustedCoveredTaxes;
    private BigDecimal incomeTaxExpense;
    private BigDecimal effectiveTaxRate;
    private BigDecimal topUpTaxPercentage;
    private BigDecimal substanceBasedIncomeExclusion;
    private BigDecimal additionalTopUpTax;
    private BigDecimal excessProfits;
    private BigDecimal topUpTax;
    private BigDecimal excessNegativeTaxExpensePriorYearBalance;
    private BigDecimal excessNegativeTaxExpenseGeneratedInReportingFiscalYear;
    private BigDecimal excessNegativeTaxExpenseUtilizedInReportingFiscalYear;
    private BigDecimal excessNegativeTaxExpenseRemaining;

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

    public BigDecimal getAdjustedFinancialAccountingNetIncomeOrLoss() {
        return adjustedFinancialAccountingNetIncomeOrLoss;
    }

    public void setAdjustedFinancialAccountingNetIncomeOrLoss(BigDecimal adjustedFinancialAccountingNetIncomeOrLoss) {
        this.adjustedFinancialAccountingNetIncomeOrLoss = adjustedFinancialAccountingNetIncomeOrLoss;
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

    public BigDecimal getIncomeTaxExpense() {
        return incomeTaxExpense;
    }

    public void setIncomeTaxExpense(BigDecimal incomeTaxExpense) {
        this.incomeTaxExpense = incomeTaxExpense;
    }

    public BigDecimal getEffectiveTaxRate() {
        return effectiveTaxRate;
    }

    public void setEffectiveTaxRate(BigDecimal effectiveTaxRate) {
        this.effectiveTaxRate = effectiveTaxRate;
    }

    public BigDecimal getTopUpTaxPercentage() {
        return topUpTaxPercentage;
    }

    public void setTopUpTaxPercentage(BigDecimal topUpTaxPercentage) {
        this.topUpTaxPercentage = topUpTaxPercentage;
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

    public BigDecimal getExcessProfits() {
        return excessProfits;
    }

    public void setExcessProfits(BigDecimal excessProfits) {
        this.excessProfits = excessProfits;
    }

    public BigDecimal getTopUpTax() {
        return topUpTax;
    }

    public void setTopUpTax(BigDecimal topUpTax) {
        this.topUpTax = topUpTax;
    }

    public BigDecimal getExcessNegativeTaxExpensePriorYearBalance() {
        return excessNegativeTaxExpensePriorYearBalance;
    }

    public void setExcessNegativeTaxExpensePriorYearBalance(BigDecimal excessNegativeTaxExpensePriorYearBalance) {
        this.excessNegativeTaxExpensePriorYearBalance = excessNegativeTaxExpensePriorYearBalance;
    }

    public BigDecimal getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() {
        return excessNegativeTaxExpenseGeneratedInReportingFiscalYear;
    }

    public void setExcessNegativeTaxExpenseGeneratedInReportingFiscalYear(
            BigDecimal excessNegativeTaxExpenseGeneratedInReportingFiscalYear) {
        this.excessNegativeTaxExpenseGeneratedInReportingFiscalYear =
                excessNegativeTaxExpenseGeneratedInReportingFiscalYear;
    }

    public BigDecimal getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() {
        return excessNegativeTaxExpenseUtilizedInReportingFiscalYear;
    }

    public void setExcessNegativeTaxExpenseUtilizedInReportingFiscalYear(
            BigDecimal excessNegativeTaxExpenseUtilizedInReportingFiscalYear) {
        this.excessNegativeTaxExpenseUtilizedInReportingFiscalYear =
                excessNegativeTaxExpenseUtilizedInReportingFiscalYear;
    }

    public BigDecimal getExcessNegativeTaxExpenseRemaining() {
        return excessNegativeTaxExpenseRemaining;
    }

    public void setExcessNegativeTaxExpenseRemaining(BigDecimal excessNegativeTaxExpenseRemaining) {
        this.excessNegativeTaxExpenseRemaining = excessNegativeTaxExpenseRemaining;
    }
}
