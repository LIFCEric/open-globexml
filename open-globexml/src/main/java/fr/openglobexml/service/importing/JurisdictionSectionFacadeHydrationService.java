package fr.openglobexml.service.importing;

import fr.openglobexml.model.Etr;
import fr.openglobexml.model.EtrComputation;
import fr.openglobexml.model.EtrException;
import fr.openglobexml.model.EtrStatus;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.SafeHarbourAndExclusion;
import fr.openglobexml.model.Summary;

import java.util.List;

/**
 * Legacy migration only. Do not expose facade fields in the UI.
 *
 * <p>The application import flow now leaves the read-only jurisdiction summary
 * backed by canonical XML blocks instead of rebuilding editable facades.</p>
 */
public class JurisdictionSectionFacadeHydrationService {

    public void hydrate(GlobeReturn draft) {
        if (draft == null || draft.getJurisdictionSections() == null) {
            return;
        }
        for (JurisdictionSection section : draft.getJurisdictionSections()) {
            if (section == null) {
                continue;
            }
            hydrateSafeHarbourAndExclusion(draft.getSummaries(), section);
            hydrateEtrComputation(section);
            hydrateTopUpTaxComputation(section);
        }
    }

    private void hydrateSafeHarbourAndExclusion(List<Summary> summaries, JurisdictionSection section) {
        SafeHarbourAndExclusion safeHarbour = section.getSafeHarbourAndExclusion();
        if (safeHarbour == null) {
            safeHarbour = new SafeHarbourAndExclusion();
        }

        if (!hasText(safeHarbour.getSelectedSafeHarbour())) {
            safeHarbour.setSelectedSafeHarbour(firstUnambiguousSafeHarbour(summaries, section.getJurisdictionCode()));
        }
        if (safeHarbour.getTransitionalCbcrSafeHarbour() == null && hasTransitionalCbcrSafeHarbour(section)) {
            safeHarbour.setTransitionalCbcrSafeHarbour(Boolean.TRUE);
        }
        if (safeHarbour.getTransitionalUtprSafeHarbour() == null && hasTransitionalUtprSafeHarbour(section)) {
            safeHarbour.setTransitionalUtprSafeHarbour(Boolean.TRUE);
        }
        if (safeHarbour.getInitialPhaseOfInternationalActivity() == null && hasInitialInternationalActivity(section)) {
            safeHarbour.setInitialPhaseOfInternationalActivity(Boolean.TRUE);
        }

        if (hasSafeHarbourValue(safeHarbour)) {
            section.setSafeHarbourAndExclusion(safeHarbour);
        }
    }

    private String firstUnambiguousSafeHarbour(List<Summary> summaries, String jurisdictionCode) {
        if (!hasText(jurisdictionCode) || summaries == null) {
            return null;
        }

        String selectedSafeHarbour = null;
        int matchingSummaries = 0;
        for (Summary summary : summaries) {
            if (summary == null || !sameCode(jurisdictionCode, summary.getJurisdictionCode())) {
                continue;
            }
            List<String> safeHarbours = summary.getSafeHarbours();
            if (safeHarbours == null || safeHarbours.stream().noneMatch(this::hasText)) {
                continue;
            }
            matchingSummaries++;
            if (matchingSummaries > 1) {
                // Several Summary blocks can represent different subgroups in the same jurisdiction.
                // Without a subgroup-level match, choosing one safe harbour would invent data.
                return null;
            }
            selectedSafeHarbour = firstText(safeHarbours);
        }
        return selectedSafeHarbour;
    }

    private void hydrateEtrComputation(JurisdictionSection section) {
        EtrComputation target = section.getEtrComputation();
        EtrComputation source = firstCanonicalEtrComputation(section);
        if (source == null) {
            return;
        }
        if (target == null) {
            target = new EtrComputation();
        }
        copyMissingEtrComputationValues(target, source);
        if (hasEtrComputationValue(target)) {
            section.setEtrComputation(target);
        }
    }

    private EtrComputation firstCanonicalEtrComputation(JurisdictionSection section) {
        GlobeTax globeTax = section.getGlobeTax();
        if (globeTax == null || globeTax.getEtrs() == null) {
            return null;
        }
        for (Etr etr : globeTax.getEtrs()) {
            EtrStatus status = etr != null ? etr.getEtrStatus() : null;
            EtrComputation computation = status != null ? status.getEtrComputation() : null;
            if (hasEtrComputationValue(computation)) {
                return computation;
            }
        }
        return null;
    }

    private void hydrateTopUpTaxComputation(JurisdictionSection section) {
        /*
         * LowTaxJurisdiction/TopUpTaxAmount is a global canonical amount. The current facade
         * separates QDMTT, GLoBE, domestic, allocated and residual top-up tax, so there is no
         * bijective mapping here without adding fiscal assumptions.
         */
    }

    private void copyMissingEtrComputationValues(EtrComputation target, EtrComputation source) {
        if (target.getFinancialAccountingNetIncomeOrLoss() == null) {
            target.setFinancialAccountingNetIncomeOrLoss(source.getFinancialAccountingNetIncomeOrLoss());
        }
        if (target.getAdjustedFinancialAccountingNetIncomeOrLoss() == null) {
            target.setAdjustedFinancialAccountingNetIncomeOrLoss(
                    source.getAdjustedFinancialAccountingNetIncomeOrLoss());
        }
        if (target.getGlobeIncomeOrLoss() == null) {
            target.setGlobeIncomeOrLoss(source.getGlobeIncomeOrLoss());
        }
        if (target.getAdjustedCoveredTaxes() == null) {
            target.setAdjustedCoveredTaxes(source.getAdjustedCoveredTaxes());
        }
        if (target.getIncomeTaxExpense() == null) {
            target.setIncomeTaxExpense(source.getIncomeTaxExpense());
        }
        if (target.getEffectiveTaxRate() == null) {
            target.setEffectiveTaxRate(source.getEffectiveTaxRate());
        }
        if (target.getTopUpTaxPercentage() == null) {
            target.setTopUpTaxPercentage(source.getTopUpTaxPercentage());
        }
        if (target.getSubstanceBasedIncomeExclusion() == null) {
            target.setSubstanceBasedIncomeExclusion(source.getSubstanceBasedIncomeExclusion());
        }
        if (target.getAdditionalTopUpTax() == null) {
            target.setAdditionalTopUpTax(source.getAdditionalTopUpTax());
        }
        if (target.getExcessProfits() == null) {
            target.setExcessProfits(source.getExcessProfits());
        }
        if (target.getTopUpTax() == null) {
            target.setTopUpTax(source.getTopUpTax());
        }
        if (target.getExcessNegativeTaxExpensePriorYearBalance() == null) {
            target.setExcessNegativeTaxExpensePriorYearBalance(
                    source.getExcessNegativeTaxExpensePriorYearBalance());
        }
        if (target.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() == null) {
            target.setExcessNegativeTaxExpenseGeneratedInReportingFiscalYear(
                    source.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear());
        }
        if (target.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() == null) {
            target.setExcessNegativeTaxExpenseUtilizedInReportingFiscalYear(
                    source.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear());
        }
        if (target.getExcessNegativeTaxExpenseRemaining() == null) {
            target.setExcessNegativeTaxExpenseRemaining(source.getExcessNegativeTaxExpenseRemaining());
        }
    }

    private boolean hasTransitionalCbcrSafeHarbour(JurisdictionSection section) {
        GlobeTax globeTax = section.getGlobeTax();
        if (globeTax == null || globeTax.getEtrs() == null) {
            return false;
        }
        for (Etr etr : globeTax.getEtrs()) {
            EtrException exception = exception(etr);
            if (exception != null && exception.getTransitionalCbcrSafeHarbour() != null) {
                return true;
            }
        }
        return false;
    }

    private boolean hasTransitionalUtprSafeHarbour(JurisdictionSection section) {
        GlobeTax globeTax = section.getGlobeTax();
        if (globeTax == null || globeTax.getEtrs() == null) {
            return false;
        }
        for (Etr etr : globeTax.getEtrs()) {
            EtrException exception = exception(etr);
            if (exception != null && exception.getUtprSafeHarbour() != null) {
                return true;
            }
        }
        return false;
    }

    private EtrException exception(Etr etr) {
        EtrStatus status = etr != null ? etr.getEtrStatus() : null;
        return status != null ? status.getEtrException() : null;
    }

    private boolean hasInitialInternationalActivity(JurisdictionSection section) {
        GlobeTax globeTax = section.getGlobeTax();
        return globeTax != null && globeTax.getInitialInternationalActivity() != null;
    }

    private boolean hasSafeHarbourValue(SafeHarbourAndExclusion safeHarbour) {
        return safeHarbour != null
                && (hasText(safeHarbour.getSelectedSafeHarbour())
                        || safeHarbour.getDeMinimisElection() != null
                        || safeHarbour.getTransitionalCbcrSafeHarbour() != null
                        || safeHarbour.getTransitionalUtprSafeHarbour() != null
                        || safeHarbour.getQdmttSafeHarbour() != null
                        || safeHarbour.getInitialPhaseOfInternationalActivity() != null);
    }

    private boolean hasEtrComputationValue(EtrComputation computation) {
        return computation != null
                && (computation.getFinancialAccountingNetIncomeOrLoss() != null
                        || computation.getAdjustedFinancialAccountingNetIncomeOrLoss() != null
                        || computation.getGlobeIncomeOrLoss() != null
                        || computation.getAdjustedCoveredTaxes() != null
                        || computation.getIncomeTaxExpense() != null
                        || computation.getEffectiveTaxRate() != null
                        || computation.getTopUpTaxPercentage() != null
                        || computation.getSubstanceBasedIncomeExclusion() != null
                        || computation.getAdditionalTopUpTax() != null
                        || computation.getExcessProfits() != null
                        || computation.getTopUpTax() != null
                        || computation.getExcessNegativeTaxExpensePriorYearBalance() != null
                        || computation.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() != null
                        || computation.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() != null
                        || computation.getExcessNegativeTaxExpenseRemaining() != null);
    }

    private String firstText(List<String> values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private boolean sameCode(String left, String right) {
        return hasText(left) && hasText(right) && left.trim().equalsIgnoreCase(right.trim());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
