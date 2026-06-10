package fr.openglobexml.model;

/**
 * ETRStatus choice holder.
 */
public class EtrStatus {

    private EtrException etrException;
    private EtrComputation etrComputation;

    public boolean hasAnyValue() {
        return etrException != null && etrException.hasAnyValue()
                || hasEtrComputationValue(etrComputation);
    }

    public EtrException getEtrException() {
        return etrException;
    }

    public void setEtrException(EtrException etrException) {
        this.etrException = etrException;
    }

    public EtrComputation getEtrComputation() {
        return etrComputation;
    }

    public void setEtrComputation(EtrComputation etrComputation) {
        this.etrComputation = etrComputation;
    }

    private boolean hasEtrComputationValue(EtrComputation value) {
        return value != null
                && (value.getFinancialAccountingNetIncomeOrLoss() != null
                        || value.getAdjustedFinancialAccountingNetIncomeOrLoss() != null
                        || value.getGlobeIncomeOrLoss() != null
                        || value.getAdjustedCoveredTaxes() != null
                        || value.getIncomeTaxExpense() != null
                        || value.getEffectiveTaxRate() != null
                        || value.getTopUpTaxPercentage() != null
                        || value.getSubstanceBasedIncomeExclusion() != null
                        || value.getAdditionalTopUpTax() != null
                        || value.getExcessProfits() != null
                        || value.getTopUpTax() != null
                        || value.getExcessNegativeTaxExpensePriorYearBalance() != null
                        || value.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() != null
                        || value.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() != null
                        || value.getExcessNegativeTaxExpenseRemaining() != null);
    }
}
