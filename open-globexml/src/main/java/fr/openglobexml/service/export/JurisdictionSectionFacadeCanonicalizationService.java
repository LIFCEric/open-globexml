package fr.openglobexml.service.export;

import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.Etr;
import fr.openglobexml.model.EtrComputation;
import fr.openglobexml.model.EtrStatus;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.SafeHarbourAndExclusion;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.TopUpTaxComputation;
import fr.openglobexml.service.docspec.DocSpecDefaultsService;

import java.util.ArrayList;
import java.util.List;

/**
 * Legacy migration only. Do not expose facade fields in the UI.
 *
 * <p>The normal XML export path no longer invokes this service. It is kept only
 * for explicit migration of older drafts that already contain jurisdiction
 * facade data.</p>
 */
public class JurisdictionSectionFacadeCanonicalizationService {

    private final DocSpecDefaultsService docSpecDefaultsService;

    public JurisdictionSectionFacadeCanonicalizationService() {
        this(new DocSpecDefaultsService());
    }

    public JurisdictionSectionFacadeCanonicalizationService(DocSpecDefaultsService docSpecDefaultsService) {
        this.docSpecDefaultsService = docSpecDefaultsService;
    }

    public void canonicalize(GlobeReturn draft) {
        if (draft == null || draft.getJurisdictionSections() == null) {
            return;
        }
        if (draft.getSummaries() == null) {
            draft.setSummaries(new ArrayList<>());
        }
        for (JurisdictionSection section : draft.getJurisdictionSections()) {
            if (section == null) {
                continue;
            }
            canonicalizeSafeHarbour(draft, section);
            canonicalizeSafeHarbourExceptionFlags(section.getSafeHarbourAndExclusion());
            canonicalizeEtrComputation(section);
            canonicalizeTopUpTaxComputation(section.getTopUpTaxComputation());
        }
    }

    private void canonicalizeSafeHarbour(GlobeReturn draft, JurisdictionSection section) {
        SafeHarbourAndExclusion facade = section.getSafeHarbourAndExclusion();
        String selectedSafeHarbour = facade != null ? clean(facade.getSelectedSafeHarbour()) : null;
        if (!hasText(selectedSafeHarbour) || !hasText(section.getJurisdictionCode())) {
            return;
        }

        Summary summary = resolveUnambiguousSummary(draft, section);
        if (summary == null) {
            return;
        }
        addSafeHarbourIfMissing(summary, selectedSafeHarbour);
    }

    private void canonicalizeSafeHarbourExceptionFlags(SafeHarbourAndExclusion facade) {
        /*
         * transitionalCbcrSafeHarbour, transitionalUtprSafeHarbour and
         * initialPhaseOfInternationalActivity are only booleans in the facade.
         * Their canonical XSD blocks require detailed values, so the export layer
         * must not create empty TransitionalCbCRSafeHarbour, UTPRSafeHarbour or
         * InitialIntActivity elements from these flags alone. deMinimisElection
         * and qdmttSafeHarbour likewise have no represented bijective target here.
         */
    }

    private Summary resolveUnambiguousSummary(GlobeReturn draft, JurisdictionSection section) {
        List<Summary> matches = new ArrayList<>();
        for (Summary summary : draft.getSummaries()) {
            if (summary != null && sameCode(section.getJurisdictionCode(), summary.getJurisdictionCode())) {
                matches.add(summary);
            }
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        if (matches.size() > 1) {
            /*
             * Several Summary blocks for the same jurisdiction can represent distinct subgroups.
             * Without a subgroup-level facade key, choosing one target would invent a mapping.
             */
            return null;
        }
        return createSummaryIfExportable(draft, section);
    }

    private Summary createSummaryIfExportable(GlobeReturn draft, JurisdictionSection section) {
        if (!hasTextValue(section.getRecipientJurisdictionCodes())) {
            return null;
        }
        DocSpec docSpec = new DocSpec();
        docSpecDefaultsService.applyDefaultDocTypeIndic(docSpec);
        docSpecDefaultsService.applySuggestedDocRefId(
                docSpec,
                draft.getMessageSpec(),
                draft.getFilingInfo(),
                DocSpecDefaultsService.SUMMARY);
        if (!hasCompleteDocSpec(docSpec)) {
            return null;
        }

        Summary summary = new Summary();
        summary.setDocSpec(docSpec);
        summary.setRecipientJurisdictionCodes(new ArrayList<>(section.getRecipientJurisdictionCodes()));
        summary.setJurisdictionCode(section.getJurisdictionCode());
        draft.getSummaries().add(summary);
        return summary;
    }

    private void addSafeHarbourIfMissing(Summary summary, String safeHarbour) {
        if (summary.getSafeHarbours() == null) {
            summary.setSafeHarbours(new ArrayList<>());
        }
        for (String existingSafeHarbour : summary.getSafeHarbours()) {
            if (sameCode(existingSafeHarbour, safeHarbour)) {
                return;
            }
        }
        summary.getSafeHarbours().add(safeHarbour);
    }

    private void canonicalizeEtrComputation(JurisdictionSection section) {
        EtrComputation facade = section.getEtrComputation();
        if (!canExportOverallComputation(facade)) {
            return;
        }
        EtrStatus targetStatus = ensurePrimaryEtrStatus(section);
        if (targetStatus == null) {
            return;
        }
        EtrComputation target = targetStatus.getEtrComputation();
        if (target == null) {
            target = new EtrComputation();
            targetStatus.setEtrComputation(target);
        }
        copyMissingEtrComputationValues(target, facade);
    }

    private EtrStatus ensurePrimaryEtrStatus(JurisdictionSection section) {
        GlobeTax globeTax = section.getGlobeTax();
        if (globeTax == null) {
            globeTax = new GlobeTax();
            section.setGlobeTax(globeTax);
        }
        if (globeTax.getEtrs() == null) {
            globeTax.setEtrs(new ArrayList<>());
        }
        Etr etr = globeTax.getEtrs().isEmpty() ? null : globeTax.getEtrs().get(0);
        if (etr == null) {
            etr = new Etr();
            globeTax.getEtrs().add(etr);
        }
        if (etr.getEtrStatus() == null) {
            etr.setEtrStatus(new EtrStatus());
        }
        return etr.getEtrStatus();
    }

    private void canonicalizeTopUpTaxComputation(TopUpTaxComputation computation) {
        /*
         * The facade splits QDMTT, GLoBE, domestic, allocated and residual top-up tax.
         * The currently represented canonical model has no bijective target for these
         * values, so mapping them to LowTaxJurisdiction/TopUpTaxAmount would be unsafe.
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

    private boolean canExportOverallComputation(EtrComputation computation) {
        return computation != null
                && computation.getFinancialAccountingNetIncomeOrLoss() != null
                && computation.getAdjustedFinancialAccountingNetIncomeOrLoss() != null
                && computation.getGlobeIncomeOrLoss() != null
                && computation.getIncomeTaxExpense() != null
                && computation.getEffectiveTaxRate() != null
                && computation.getTopUpTaxPercentage() != null
                && computation.getExcessProfits() != null
                && computation.getTopUpTax() != null
                && computation.getExcessNegativeTaxExpensePriorYearBalance() != null
                && computation.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() != null
                && computation.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() != null
                && computation.getExcessNegativeTaxExpenseRemaining() != null;
    }

    private boolean hasCompleteDocSpec(DocSpec docSpec) {
        return docSpec != null && hasText(docSpec.getDocTypeIndic()) && hasText(docSpec.getDocRefId());
    }

    private boolean hasTextValue(List<String> values) {
        return values != null && values.stream().anyMatch(this::hasText);
    }

    private boolean sameCode(String left, String right) {
        return hasText(left) && hasText(right) && left.trim().equalsIgnoreCase(right.trim());
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
