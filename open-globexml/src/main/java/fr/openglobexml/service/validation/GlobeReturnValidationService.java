package fr.openglobexml.service.validation;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.AdditionalDataPoint;
import fr.openglobexml.model.DeMinimisSimplifiedNmceCalculation;
import fr.openglobexml.model.ConstituentEntity;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.Etr;
import fr.openglobexml.model.EtrComputation;
import fr.openglobexml.model.EtrException;
import fr.openglobexml.model.EtrStatus;
import fr.openglobexml.model.ExcludedEntity;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.IirAllocation;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.JurisdictionSubgroup;
import fr.openglobexml.model.JurisdictionTaxingRight;
import fr.openglobexml.model.LowTaxConstituentEntity;
import fr.openglobexml.model.LowTaxJurisdiction;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.Ownership;
import fr.openglobexml.model.OwnershipChange;
import fr.openglobexml.model.ParentEntityAllocation;
import fr.openglobexml.model.PreOwnership;
import fr.openglobexml.model.Qiir;
import fr.openglobexml.model.QiirException;
import fr.openglobexml.model.Qutpr;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.ReportDifference;
import fr.openglobexml.model.SafeHarbourAndExclusion;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.SummaryTaxingRight;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.TopUpTaxComputation;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.model.Upe;
import fr.openglobexml.model.UtprJurisdiction;
import fr.openglobexml.model.UtprSafeHarbour;
import fr.openglobexml.model.UtprAttributionLine;
import fr.openglobexml.service.docspec.DocSpecValidationService;
import fr.openglobexml.service.identifier.FrenchIdentifierService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/**
 * Valide les principaux champs du brouillon sans validation XSD complete.
 */
public class GlobeReturnValidationService {

    private static final int MESSAGE_REF_ID_MAX_LENGTH = 170;
    private static final int FINANCIAL_ACCOUNTING_STANDARD_MAX_LENGTH = 200;

    private final DocSpecValidationService docSpecValidationService;
    private final FrenchIdentifierService frenchIdentifierService;

    public GlobeReturnValidationService() {
        this(new DocSpecValidationService(), new FrenchIdentifierService());
    }

    public GlobeReturnValidationService(DocSpecValidationService docSpecValidationService) {
        this(docSpecValidationService, new FrenchIdentifierService());
    }

    public GlobeReturnValidationService(
            DocSpecValidationService docSpecValidationService,
            FrenchIdentifierService frenchIdentifierService) {
        this.docSpecValidationService = docSpecValidationService;
        this.frenchIdentifierService = frenchIdentifierService;
    }

    public ValidationResult validateDraft(GlobeReturn draft) {
        ValidationResult result = new ValidationResult();
        if (draft == null) {
            result.addBlocking("draft", "draft.missing", "Aucun brouillon de declaration n'est disponible.");
            return result;
        }

        result.addAll(validateMessageSpec(draft.getMessageSpec()));
        result.addAll(validateFilingInfo(draft.getFilingInfo(), draft.getMessageSpec()));
        result.addAll(validateGeneralSection(draft.getGeneralSection(), draft.getMessageSpec(), draft.getFilingInfo()));

        result.addAll(validateSummaries(draft.getSummaries(), draft.getMessageSpec(), draft.getFilingInfo()));

        result.addAll(validateJurisdictionSections(
                draft.getJurisdictionSections(),
                draft.getMessageSpec(),
                draft.getFilingInfo()));

        if (draft.getUtprAttributions() != null) {
            for (int i = 0; i < draft.getUtprAttributions().size(); i++) {
                UTPRAttribution attribution = draft.getUtprAttributions().get(i);
                if (hasUtprAttributionData(attribution)) {
                    result.addAll(validateUtprAttribution(
                            attribution,
                            "utprAttributions[" + i + "]",
                            draft.getFilingInfo(),
                            draft.getMessageSpec()));
                }
            }
        }

        return result;
    }

    public ValidationResult validateMessageSpec(MessageSpec messageSpec) {
        ValidationResult result = new ValidationResult();
        if (messageSpec == null) {
            result.addBlocking("messageSpec", "messageSpec.missing", "Le bloc MessageSpec est absent.");
            return result;
        }

        requireText(result, "messageSpec.transmittingCountry", messageSpec.getTransmittingCountry(),
                "messageSpec.transmittingCountry.required", "Le pays emetteur est obligatoire.");
        requireText(result, "messageSpec.receivingCountry", messageSpec.getReceivingCountry(),
                "messageSpec.receivingCountry.required", "Le pays destinataire est obligatoire.");
        requireText(result, "messageSpec.messageType", messageSpec.getMessageType(),
                "messageSpec.messageType.required", "Le type de message est obligatoire.");
        requireText(result, "messageSpec.messageRefId", messageSpec.getMessageRefId(),
                "messageSpec.messageRefId.required", "La reference du message est obligatoire.");
        requireText(result, "messageSpec.messageTypeIndic", messageSpec.getMessageTypeIndic(),
                "messageSpec.messageTypeIndic.required", "L'indicateur de type de message est obligatoire.");
        if (messageSpec.getReportingPeriod() == null) {
            result.addError("messageSpec.reportingPeriod", "messageSpec.reportingPeriod.required",
                    "La periode de reporting est obligatoire.");
        }
        if (messageSpec.getTimestamp() == null) {
            result.addError("messageSpec.timestamp", "messageSpec.timestamp.required",
                    "L'horodatage du message est obligatoire.");
        }

        checkMessageSpecCountryCode(result, "messageSpec.transmittingCountry", messageSpec.getTransmittingCountry());
        checkMessageSpecCountryCode(result, "messageSpec.receivingCountry", messageSpec.getReceivingCountry());
        if (hasText(messageSpec.getMessageType()) && !"GIR".equals(messageSpec.getMessageType())) {
            result.addError("messageSpec.messageType", "messageSpec.messageType.invalid",
                    "Le type de message doit valoir GIR.");
        }
        if (hasText(messageSpec.getMessageTypeIndic()) && !isOneOf(
                messageSpec.getMessageTypeIndic(), "GIR101", "GIR102", "GIR103")) {
            result.addError("messageSpec.messageTypeIndic", "messageSpec.messageTypeIndic.invalid",
                    "L'indicateur de type de message doit etre GIR101, GIR102 ou GIR103.");
        }
        validateMessageRefIdFormat(result, messageSpec);
        checkMessageSpecReportingPeriod(result, messageSpec.getReportingPeriod());
        addFranceFilingHints(result, messageSpec);

        return result;
    }

    public ValidationResult validateFilingInfo(FilingInfo filingInfo) {
        return validateFilingInfo(filingInfo, null);
    }

    public ValidationResult validateFilingInfo(FilingInfo filingInfo, MessageSpec messageSpec) {
        ValidationResult result = new ValidationResult();
        if (filingInfo == null) {
            result.addBlocking("filingInfo", "filingInfo.missing", "Le bloc FilingInfo est absent.");
            return result;
        }

        validateFilingDocSpec(result, "filingInfo.docSpec", filingInfo, messageSpec);
        validateFilingEntity(result, "filingInfo.filingEntity", filingInfo.getFilingEntity());
        validateAccountingInfo(result, "filingInfo.accountingInfo", filingInfo.getAccountingInfo());
        validateReportingPeriod(result, "filingInfo.period", filingInfo.getPeriod());
        requireText(result, "filingInfo.mneGroupName", filingInfo.getMneGroupName(),
                "filingInfo.mneGroupName.required", "Le nom du groupe MNE est obligatoire.");

        return result;
    }

    public ValidationResult validateGeneralSection(GeneralSection generalSection) {
        return validateGeneralSection(generalSection, null, null);
    }

    public ValidationResult validateGeneralSection(
            GeneralSection generalSection,
            MessageSpec messageSpec,
            FilingInfo filingInfo) {
        ValidationResult result = new ValidationResult();
        if (generalSection == null) {
            result.addBlocking("generalSection", "generalSection.missing", "Le bloc GeneralSection est absent.");
            return result;
        }

        docSpecValidationService.validateDocSpecForBlock(
                result,
                "generalSection.docSpec",
                "GeneralSection",
                generalSection.getDocSpec(),
                filingInfo,
                messageSpec);
        requireCountryCodeList(result, "generalSection.recipientJurisdictionCodes",
                generalSection.getRecipientJurisdictionCodes(),
                "generalSection.recipientJurisdictionCodes.required",
                "Au moins une juridiction destinataire est attendue.");

        if (!hasValues(generalSection.getUltimateParentEntities())) {
            result.addError("generalSection.ultimateParentEntities",
                    "generalSection.ultimateParentEntities.required",
                    "Au moins une entite mere ultime est obligatoire.");
        }

        validateUpeList(result, "generalSection.ultimateParentEntities", generalSection.getUltimateParentEntities());
        validateConstituentEntityList(result, "generalSection.constituentEntities",
                generalSection.getConstituentEntities());
        validateExcludedEntityList(result, "generalSection.excludedEntities", generalSection.getExcludedEntities());
        validateAdditionalDataPoints(result, "generalSection.additionalDataPoints",
                generalSection.getAdditionalDataPoints());

        return result;
    }

    public ValidationResult validateSummary(Summary summary) {
        return validateSummary(summary, "summary", null, null);
    }

    public ValidationResult validateSummaries(List<Summary> summaries) {
        return validateSummaries(summaries, null, null);
    }

    public ValidationResult validateSummaries(
            List<Summary> summaries,
            MessageSpec messageSpec,
            FilingInfo filingInfo) {
        ValidationResult result = new ValidationResult();
        if (summaries == null || summaries.isEmpty()) {
            result.addError("summaries", "summary.required",
                    "Au moins une synthese complete est requise avant l'export XML.");
            return result;
        }
        for (int i = 0; i < summaries.size(); i++) {
            result.addAll(validateSummary(
                    summaries.get(i),
                    "summaries[" + i + "]",
                    filingInfo,
                    messageSpec));
        }
        return result;
    }

    public ValidationResult validateJurisdictionSection(JurisdictionSection jurisdictionSection) {
        return validateJurisdictionSection(jurisdictionSection, "jurisdictionSection", null, null);
    }

    public ValidationResult validateJurisdictionSections(List<JurisdictionSection> jurisdictionSections) {
        return validateJurisdictionSections(jurisdictionSections, null, null);
    }

    public ValidationResult validateJurisdictionSections(
            List<JurisdictionSection> jurisdictionSections,
            MessageSpec messageSpec,
            FilingInfo filingInfo) {
        ValidationResult result = new ValidationResult();
        if (jurisdictionSections == null || jurisdictionSections.isEmpty()) {
            result.addError(
                    "jurisdictionSections",
                    "jurisdictionSection.required",
                    "Au moins une section juridiction est attendue lorsque cette etape est renseignee.");
            return result;
        }
        for (int i = 0; i < jurisdictionSections.size(); i++) {
            result.addAll(validateJurisdictionSection(
                    jurisdictionSections.get(i),
                    "jurisdictionSections[" + i + "]",
                    filingInfo,
                    messageSpec));
        }
        return result;
    }

    public ValidationResult validateUtprAttribution(UTPRAttribution utprAttribution) {
        return validateUtprAttribution(utprAttribution, "utprAttribution", null, null);
    }

    public ValidationResult validateUtprAttributions(List<UTPRAttribution> utprAttributions) {
        return validateUtprAttributions(utprAttributions, null, null);
    }

    public ValidationResult validateUtprAttributions(
            List<UTPRAttribution> utprAttributions,
            MessageSpec messageSpec,
            FilingInfo filingInfo) {
        ValidationResult result = new ValidationResult();
        if (utprAttributions == null || utprAttributions.isEmpty()) {
            result.addInfo("utprAttributions", "utprAttribution.empty",
                    "Aucun bloc UTPRAttribution n'est encore cree.");
            return result;
        }
        for (int i = 0; i < utprAttributions.size(); i++) {
            result.addAll(validateUtprAttribution(
                    utprAttributions.get(i),
                    "utprAttributions[" + i + "]",
                    filingInfo,
                    messageSpec));
        }
        return result;
    }

    private ValidationResult validateSummary(
            Summary summary,
            String path,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        ValidationResult result = new ValidationResult();
        if (summary == null) {
            result.addBlocking(path, "summary.missing", "La synthese est absente.");
            return result;
        }

        docSpecValidationService.validateDocSpecForBlock(
                result,
                path + ".docSpec",
                "Summary",
                summary.getDocSpec(),
                filingInfo,
                messageSpec);
        requireCountryCodeList(result, path + ".recipientJurisdictionCodes", summary.getRecipientJurisdictionCodes(),
                "summary.recipientJurisdictionCodes.required",
                "Au moins une juridiction destinataire est attendue.");
        requireText(result, path + ".jurisdictionCode", summary.getJurisdictionCode(),
                "summary.jurisdictionCode.required",
                "La juridiction de synthese est obligatoire des qu'un bloc Summary est cree.");
        checkCountryCode(result, path + ".jurisdictionCode", summary.getJurisdictionCode());
        validateSummarySubgroups(result, path + ".subgroup", summary);
        validateSummaryTaxingRights(result, path + ".taxingRights", summary.getTaxingRights());
        validateSummaryConditionalRules(result, path, summary);
        validateSummaryEnums(result, path, summary);
        validateAdditionalDataPoints(result, path + ".additionalDataPoints", summary.getAdditionalDataPoints());

        return result;
    }

    private void validateSummarySubgroups(ValidationResult result, String path, Summary summary) {
        List<JurisdictionSubgroup> subgroups = summary.getSubgroups();
        if (subgroups != null && subgroups.size() > 1) {
            result.addError(path, "summary.subgroup.single",
                    "Un bloc Summary ne doit contenir qu'un seul sous-groupe. Creez un bloc Summary distinct pour chaque sous-groupe.");
        }
        JurisdictionSubgroup subgroup = summary.getSubgroup();
        if (subgroup == null || !subgroup.hasAnyValue()) {
            return;
        }
        validateTin(result, path + ".tin", subgroup.getTin());
        if (!hasTextValue(subgroup.getTypeOfSubGroups())) {
            result.addError(path + ".typeOfSubGroups", "summary.subgroup.type.required",
                    "Le type de sous-groupe est obligatoire lorsqu'un sous-groupe est renseigne.");
        }
        checkEnumValues(result, path + ".typeOfSubGroups", subgroup.getTypeOfSubGroups(),
                "GIR", 1101, 1106, "Le TypeofSubGroup doit etre compris entre GIR1101 et GIR1106.");
    }

    private void validateSummaryTaxingRights(
            ValidationResult result,
            String path,
            List<SummaryTaxingRight> taxingRights) {
        if (taxingRights == null) {
            return;
        }
        for (int i = 0; i < taxingRights.size(); i++) {
            SummaryTaxingRight taxingRight = taxingRights.get(i);
            String itemPath = path + "[" + i + "]";
            if (taxingRight == null || !taxingRight.hasAnyValue()) {
                result.addWarning(itemPath, "summary.taxingRight.empty",
                        "Une juridiction avec droit a taxer vide sera ignoree lors de l'export XML.");
                continue;
            }
            requireText(result, itemPath + ".jurisdictionName", taxingRight.getJurisdictionName(),
                    "summary.taxingRight.jurisdictionName.required",
                    "La juridiction disposant d'un droit a taxer est obligatoire lorsque la ligne est renseignee.");
            checkCountryCode(result, itemPath + ".jurisdictionName", taxingRight.getJurisdictionName());
            checkEnumValue(result, itemPath + ".diffDomesticTut", taxingRight.getDiffDomesticTut(),
                    "GIR", 1501, 1509,
                    "DiffDomesticTut doit etre compris entre GIR1501 et GIR1509.");
        }
    }

    private void validateSummaryConditionalRules(ValidationResult result, String path, Summary summary) {
        if (hasSummaryConditionalData(summary) && !hasSummaryTaxingRight(summary)) {
            result.addError(path + ".taxingRights", "summary.taxingRights.requiredForSummaryData",
                    "Ajoutez au moins une juridiction avec droit a taxer lorsque SafeHarbour, ETRRange, SBIE, QDMTTut ou GLoBETut est renseigne.");
        }

        if (hasSummaryTaxingRight(summary)
                && (!hasTextValue(summary.getSafeHarbours()) || containsValue(summary.getSafeHarbours(), "GIR1206"))) {
            requireText(result, path + ".globeTopUpTaxRange", summary.getGlobeTopUpTaxRange(),
                    "summary.globeTopUpTaxRange.required",
                    "GLoBETut est obligatoire lorsqu'une juridiction avec droit a taxer est renseignee sans SafeHarbour ou avec GIR1206.");
            requireText(result, path + ".etrRange", summary.getEtrRange(),
                    "summary.etrRange.required",
                    "ETRRange est obligatoire lorsqu'une juridiction avec droit a taxer est renseignee sans SafeHarbour ou avec GIR1206.");
            requireBoolean(result, path + ".sbieNotApplicable", summary.getSbieNotApplicable(),
                    "summary.sbieNotApplicable.required",
                    "SBIE/NotApplicable est obligatoire lorsqu'une juridiction avec droit a taxer est renseignee sans SafeHarbour ou avec GIR1206.");
            requireBoolean(result, path + ".sbieNoTopUpTax", summary.getSbieNoTopUpTax(),
                    "summary.sbieNoTopUpTax.required",
                    "SBIE/NoTut est obligatoire lorsqu'une juridiction avec droit a taxer est renseignee sans SafeHarbour ou avec GIR1206.");
            requireText(result, path + ".qdmttTopUpTaxRange", summary.getQdmttTopUpTaxRange(),
                    "summary.qdmttTopUpTaxRange.required",
                    "QDMTTut est obligatoire lorsqu'une juridiction avec droit a taxer est renseignee sans SafeHarbour ou avec GIR1206.");
        }

        if (containsValue(summary.getSafeHarbours(), "GIR1202")) {
            requireText(result, path + ".etrRange", summary.getEtrRange(),
                    "summary.etrRange.requiredForQdmttSafeHarbour",
                    "ETRRange est obligatoire lorsque SafeHarbour contient GIR1202.");
            requireBoolean(result, path + ".sbieNotApplicable", summary.getSbieNotApplicable(),
                    "summary.sbieNotApplicable.requiredForQdmttSafeHarbour",
                    "SBIE/NotApplicable est obligatoire lorsque SafeHarbour contient GIR1202.");
            requireBoolean(result, path + ".sbieNoTopUpTax", summary.getSbieNoTopUpTax(),
                    "summary.sbieNoTopUpTax.requiredForQdmttSafeHarbour",
                    "SBIE/NoTut est obligatoire lorsque SafeHarbour contient GIR1202.");
            requireText(result, path + ".qdmttTopUpTaxRange", summary.getQdmttTopUpTaxRange(),
                    "summary.qdmttTopUpTaxRange.requiredForQdmttSafeHarbour",
                    "QDMTTut est obligatoire lorsque SafeHarbour contient GIR1202.");
        }
    }

    private void validateSummaryEnums(ValidationResult result, String path, Summary summary) {
        checkEnumValues(result, path + ".safeHarbours", summary.getSafeHarbours(),
                "GIR", 1201, 1209, "SafeHarbour doit etre compris entre GIR1201 et GIR1209.");
        checkEnumValue(result, path + ".etrRange", summary.getEtrRange(),
                "GIR", 1301, 1314, "ETRRange doit etre compris entre GIR1301 et GIR1314.");
        checkEnumValue(result, path + ".qdmttTopUpTaxRange", summary.getQdmttTopUpTaxRange(),
                "GIR", 1401, 1409, "QDMTTut doit etre compris entre GIR1401 et GIR1409.");
        checkEnumValue(result, path + ".globeTopUpTaxRange", summary.getGlobeTopUpTaxRange(),
                "GIR", 1501, 1509, "GLoBETut doit etre compris entre GIR1501 et GIR1509.");
    }

    private ValidationResult validateJurisdictionSection(
            JurisdictionSection jurisdictionSection,
            String path,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        ValidationResult result = new ValidationResult();
        if (jurisdictionSection == null) {
            result.addBlocking(path, "jurisdictionSection.missing", "La section juridiction est absente.");
            return result;
        }

        docSpecValidationService.validateDocSpecForBlock(
                result,
                path + ".docSpec",
                "JurisdictionSection",
                jurisdictionSection.getDocSpec(),
                filingInfo,
                messageSpec);
        requireCountryCodeList(result, path + ".recipientJurisdictionCodes",
                jurisdictionSection.getRecipientJurisdictionCodes(),
                "jurisdictionSection.recipientJurisdictionCodes.required",
                "Au moins une juridiction destinataire est attendue.");
        requireText(result, path + ".jurisdictionCode", jurisdictionSection.getJurisdictionCode(),
                "jurisdictionSection.jurisdictionCode.required", "La juridiction est obligatoire.");
        checkCountryCode(result, path + ".jurisdictionCode", jurisdictionSection.getJurisdictionCode());
        checkCurrencyCode(result, path + ".localCurrencyCode", jurisdictionSection.getLocalCurrencyCode());
        validateJurisdictionTaxingRights(result, path + ".taxingRights", jurisdictionSection.getTaxingRights());
        validateGlobeTax(result, path + ".globeTax", jurisdictionSection.getGlobeTax());
        warnLegacyJurisdictionFacades(result, path, jurisdictionSection);
        validateLowTaxJurisdiction(result, path + ".lowTaxJurisdiction",
                jurisdictionSection.getLowTaxJurisdiction());
        validateAdditionalDataPoints(result, path + ".additionalDataPoints",
                jurisdictionSection.getAdditionalDataPoints());

        return result;
    }

    private void warnLegacyJurisdictionFacades(
            ValidationResult result,
            String path,
            JurisdictionSection jurisdictionSection) {
        if (hasSafeHarbourFacadeData(jurisdictionSection.getSafeHarbourAndExclusion())) {
            result.addWarning(
                    path + ".safeHarbourAndExclusion",
                    "jurisdictionSection.safeHarbourFacade.ignored",
                    "Anciennes donnees de synthese en lecture seule : saisir les SafeHarbour dans Summary "
                            + "ou dans les exceptions ETR detaillees pour qu'elles soient exportees.");
        }
        if (hasEtrComputationData(jurisdictionSection.getEtrComputation())) {
            result.addWarning(
                    path + ".etrComputation",
                    "jurisdictionSection.etrFacade.ignored",
                    "Ancien calcul ETR de facade ignore par l'export : saisir le calcul dans "
                            + "GLoBETax / ETR / ETRStatus / ETRComputation.");
        }
        if (hasTopUpTaxComputationData(jurisdictionSection.getTopUpTaxComputation())) {
            result.addWarning(
                    path + ".topUpTaxComputation",
                    "jurisdictionSection.topUpTaxFacade.ignored",
                    "Ancien calcul top-up tax de facade ignore par l'export : saisir le montant exportable "
                            + "dans LowTaxJurisdiction / TopUpTaxAmount ou dans les blocs canoniques disponibles.");
        }
    }

    private boolean hasSafeHarbourFacadeData(SafeHarbourAndExclusion safeHarbour) {
        return safeHarbour != null
                && (hasText(safeHarbour.getSelectedSafeHarbour())
                        || safeHarbour.getDeMinimisElection() != null
                        || safeHarbour.getTransitionalCbcrSafeHarbour() != null
                        || safeHarbour.getTransitionalUtprSafeHarbour() != null
                        || safeHarbour.getQdmttSafeHarbour() != null
                        || safeHarbour.getInitialPhaseOfInternationalActivity() != null);
    }

    private boolean hasEtrComputationData(EtrComputation computation) {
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

    private boolean hasTopUpTaxComputationData(TopUpTaxComputation computation) {
        return computation != null
                && (computation.getQdmttTopUpTax() != null
                        || computation.getGlobeTopUpTax() != null
                        || computation.getDomesticTopUpTax() != null
                        || computation.getAllocatedTopUpTax() != null
                        || computation.getResidualTopUpTax() != null);
    }

    private void validateJurisdictionTaxingRights(
            ValidationResult result,
            String path,
            List<JurisdictionTaxingRight> taxingRights) {
        if (taxingRights == null) {
            return;
        }
        for (int i = 0; i < taxingRights.size(); i++) {
            JurisdictionTaxingRight taxingRight = taxingRights.get(i);
            String itemPath = path + "[" + i + "]";
            if (taxingRight == null) {
                result.addWarning(itemPath, "jurisdictionTaxingRight.empty",
                        "Un droit a taxer vide sera ignore lors d'un futur export XML.");
                continue;
            }
            requireText(result, itemPath + ".jurisdictionName", taxingRight.getJurisdictionName(),
                    "jurisdictionTaxingRight.jurisdictionName.required",
                    "La juridiction disposant d'un droit a taxer est obligatoire.");
            checkCountryCode(result, itemPath + ".jurisdictionName", taxingRight.getJurisdictionName());
            validateJurisdictionSubgroups(result, itemPath + ".subgroups", taxingRight.getSubgroups());
            validateReportDifference(result, itemPath + ".reportDifference", taxingRight.getReportDifference());
        }
    }

    private void validateJurisdictionSubgroups(
            ValidationResult result,
            String path,
            List<JurisdictionSubgroup> subgroups) {
        if (subgroups == null) {
            return;
        }
        for (int i = 0; i < subgroups.size(); i++) {
            validateJurisdictionSubgroup(result, path + "[" + i + "]", subgroups.get(i), true);
        }
    }

    private void validateJurisdictionSubgroup(
            ValidationResult result,
            String path,
            JurisdictionSubgroup subgroup,
            boolean requireType) {
        if (subgroup == null) {
            result.addWarning(path, "jurisdictionSubgroup.empty",
                    "Un sous-groupe vide sera ignore lors d'un futur export XML.");
            return;
        }
        validateTin(result, path + ".tin", subgroup.getTin());
        if (requireType && !hasTextValue(subgroup.getTypeOfSubGroups())) {
            result.addError(path + ".typeOfSubGroups", "jurisdictionSubgroup.type.required",
                    "Au moins un TypeofSubGroup est obligatoire pour un sous-groupe.");
        }
    }

    private void validateReportDifference(ValidationResult result, String path, ReportDifference difference) {
        if (difference == null) {
            return;
        }
        checkUnitPercentage(result, path + ".etrDifference", difference.getEtrDifference());
    }

    private void validateGlobeTax(ValidationResult result, String path, GlobeTax globeTax) {
        if (globeTax == null) {
            result.addError(path, "globeTax.required",
                    "Le bloc GLoBETax doit exister, meme s'il reste vide dans cette version.");
            return;
        }
        if (globeTax.getEtrs() != null) {
            for (int i = 0; i < globeTax.getEtrs().size(); i++) {
                validateEtr(result, path + ".etrs[" + i + "]", globeTax.getEtrs().get(i));
            }
        }
    }

    private void validateEtr(ValidationResult result, String path, Etr etr) {
        if (etr == null) {
            result.addWarning(path, "etr.empty", "Une entree ETR vide sera ignoree lors d'un futur export XML.");
            return;
        }
        if (etr.getSubgroup() != null) {
            validateJurisdictionSubgroup(result, path + ".subgroup", etr.getSubgroup(), false);
        }
        validateEtrStatus(result, path + ".etrStatus", etr.getEtrStatus());
        if (etr.getElection() != null && etr.getElection().hasAnyValue()) {
            result.addWarning(path + ".election", "etrElection.synthetic",
                    "Les elections ETR sont saisies en mode synthetique ; le mapping XSD complet reste a finaliser.");
        }
    }

    private void validateEtrStatus(ValidationResult result, String path, EtrStatus status) {
        if (status == null) {
            result.addWarning(path, "etrStatus.partial",
                    "ETRStatus est obligatoire dans le XSD ; ajouter une exception ou un calcul si l'ETR est applicable.");
            return;
        }
        validateEtrException(result, path + ".etrException", status.getEtrException());
        validateEtrComputation(result, path + ".etrComputation", status.getEtrComputation());
    }

    private void validateEtrException(ValidationResult result, String path, EtrException exception) {
        if (exception == null) {
            return;
        }
        DeMinimisSimplifiedNmceCalculation deMinimis =
                exception.getDeMinimisSimplifiedNmceCalculation();
        if (deMinimis != null && deMinimis.hasAnyValue() && !hasText(deMinimis.getBasis())) {
            result.addWarning(path + ".deMinimisSimplifiedNmceCalculation.basis",
                    "etrException.deMinimis.basis.recommended",
                    "La base De minimis / NMCE simplifiee est recommandee lorsque ce bloc est renseigne.");
        }
        UtprSafeHarbour utprSafeHarbour = exception.getUtprSafeHarbour();
        if (utprSafeHarbour != null) {
            checkUnitPercentage(result, path + ".utprSafeHarbour.citRate", utprSafeHarbour.getCitRate());
        }
    }

    private void validateLowTaxJurisdiction(
            ValidationResult result,
            String path,
            LowTaxJurisdiction lowTaxJurisdiction) {
        if (lowTaxJurisdiction == null || !lowTaxJurisdiction.hasAnyValue()) {
            return;
        }
        if (lowTaxJurisdiction.getTopUpTaxAmount() == null) {
            result.addError(path + ".topUpTaxAmount", "lowTaxJurisdiction.topUpTaxAmount.required",
                    "TopUpTaxAmount est obligatoire lorsqu'un bloc LowTaxJurisdiction est renseigne.");
        }
        if (lowTaxJurisdiction.getLowTaxConstituentEntities() != null) {
            for (int i = 0; i < lowTaxJurisdiction.getLowTaxConstituentEntities().size(); i++) {
                validateLowTaxConstituentEntity(
                        result,
                        path + ".lowTaxConstituentEntities[" + i + "]",
                        lowTaxJurisdiction.getLowTaxConstituentEntities().get(i));
            }
        }
        validateUtprJurisdiction(result, path + ".utpr", lowTaxJurisdiction.getUtpr());
    }

    private void validateLowTaxConstituentEntity(
            ValidationResult result,
            String path,
            LowTaxConstituentEntity entity) {
        if (entity == null) {
            result.addError(path, "lowTaxConstituentEntity.required", "La LTCE ne doit pas etre vide.");
            return;
        }
        validateTin(result, path + ".tin", entity.getTin());
        if (entity.getIirAllocations() != null) {
            for (int i = 0; i < entity.getIirAllocations().size(); i++) {
                validateIirAllocation(result, path + ".iirAllocations[" + i + "]",
                        entity.getIirAllocations().get(i));
            }
        }
    }

    private void validateIirAllocation(ValidationResult result, String path, IirAllocation allocation) {
        if (allocation == null) {
            result.addError(path, "iirAllocation.required", "L'allocation IIR ne doit pas etre vide.");
            return;
        }
        if (allocation.getTopUpTax() == null) {
            result.addError(path + ".topUpTax", "iirAllocation.topUpTax.required",
                    "TopUpTax est obligatoire pour chaque IIR.");
        }
        if (allocation.getParentEntities() != null) {
            for (int i = 0; i < allocation.getParentEntities().size(); i++) {
                validateParentEntityAllocation(result, path + ".parentEntities[" + i + "]",
                        allocation.getParentEntities().get(i));
            }
        }
    }

    private void validateParentEntityAllocation(
            ValidationResult result,
            String path,
            ParentEntityAllocation allocation) {
        if (allocation == null) {
            result.addWarning(path, "parentEntityAllocation.empty",
                    "Une allocation ParentEntity vide sera ignoree lors d'un futur export XML.");
            return;
        }
        validateTin(result, path + ".tin", allocation.getTin(), isFrance(allocation.getResidenceCountryCode()));
        checkCountryCode(result, path + ".residenceCountryCode", allocation.getResidenceCountryCode());
        checkUnitPercentage(result, path + ".inclusionRatio", allocation.getInclusionRatio());
    }

    private void validateUtprJurisdiction(ValidationResult result, String path, UtprJurisdiction utpr) {
        if (utpr == null || !utpr.hasAnyValue()) {
            return;
        }
        String mode = utpr.getMode();
        if (!hasText(mode)) {
            result.addError(path + ".mode", "utprJurisdiction.mode.required",
                    "Le mode UTPR doit etre SAFE_HARBOUR ou CALCULATION lorsque le bloc UTPR est renseigne.");
            return;
        }
        if (!UtprJurisdiction.MODE_SAFE_HARBOUR.equals(mode)
                && !UtprJurisdiction.MODE_CALCULATION.equals(mode)) {
            result.addError(path + ".mode", "utprJurisdiction.mode.invalid",
                    "Le mode UTPR doit etre SAFE_HARBOUR ou CALCULATION.");
        }
        if (UtprJurisdiction.MODE_SAFE_HARBOUR.equals(mode) && utpr.getCitRate() == null) {
            result.addError(path + ".citRate", "utprJurisdiction.citRate.required",
                    "CITRate est obligatoire en mode SAFE_HARBOUR.");
        }
        if (UtprJurisdiction.MODE_CALCULATION.equals(mode)) {
            if (utpr.getTotalUtprTopUpTax() == null) {
                result.addError(path + ".totalUtprTopUpTax",
                        "utprJurisdiction.totalUtprTopUpTax.required",
                        "TotalUTPRTopUpTax est obligatoire en mode CALCULATION.");
            }
            if (utpr.getArticle251TopUpTax() == null) {
                result.addError(path + ".article251TopUpTax",
                        "utprJurisdiction.article251TopUpTax.required",
                        "Article2.5.1TopUpTax est obligatoire en mode CALCULATION.");
            }
        }
        checkUnitPercentage(result, path + ".citRate", utpr.getCitRate());
    }

    private ValidationResult validateUtprAttribution(
            UTPRAttribution utprAttribution,
            String path,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        ValidationResult result = new ValidationResult();
        if (utprAttribution == null) {
            result.addBlocking(path, "utprAttribution.missing", "Le bloc UTPRAttribution est absent.");
            return result;
        }

        docSpecValidationService.validateDocSpecForBlock(
                result,
                path + ".docSpec",
                "UTPRAttribution",
                utprAttribution.getDocSpec(),
                filingInfo,
                messageSpec);
        requireCountryCodeList(result, path + ".recipientJurisdictionCodes",
                utprAttribution.getRecipientJurisdictionCodes(),
                "utprAttribution.recipientJurisdictionCodes.required",
                "Au moins une juridiction destinataire est attendue.");
        if (!hasValues(utprAttribution.getAttributionLines())) {
            result.addError(path + ".attributionLines", "utprAttribution.attributionLines.required",
                    "Au moins une ligne d'attribution UTPR est attendue.");
        } else {
            for (int i = 0; i < utprAttribution.getAttributionLines().size(); i++) {
                validateUtprAttributionLine(result, path + ".attributionLines[" + i + "]",
                        utprAttribution.getAttributionLines().get(i));
            }
        }
        validateAdditionalDataPoints(result, path + ".additionalDataPoints",
                utprAttribution.getAdditionalDataPoints());

        return result;
    }

    private void validateFilingDocSpec(
            ValidationResult result,
            String path,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        DocSpec docSpec = filingInfo != null ? filingInfo.getDocSpec() : null;
        docSpecValidationService.validateDocSpecForBlock(
                result,
                path,
                "FilingInfo",
                docSpec,
                filingInfo,
                messageSpec);
    }

    private void validateFilingEntity(ValidationResult result, String path, FilingEntity entity) {
        if (entity == null) {
            result.addError(path, "filingEntity.required", "L'entite declarante est obligatoire.");
            return;
        }
        requireText(result, path + ".name", entity.getName(),
                "filingEntity.name.required", "Le nom de l'entite declarante est obligatoire.");
        requireText(result, path + ".tin", entity.getTin(),
                "filingEntity.tin.required", "Le TIN de l'entite declarante est obligatoire.");
        requireText(result, path + ".residenceCountryCode", entity.getResidenceCountryCode(),
                "filingEntity.residenceCountryCode.required",
                "Le pays de residence de l'entite declarante est obligatoire.");
        requireText(result, path + ".role", entity.getRole(),
                "filingEntity.role.required", "Le role de l'entite declarante est obligatoire.");
        checkCountryCode(result, path + ".residenceCountryCode", entity.getResidenceCountryCode());
        checkCountryCode(result, path + ".tinIssuedBy", entity.getTinIssuedBy());

        validateFilingEntityTin(result, path, entity, isFrance(entity.getResidenceCountryCode()));
    }

    private void validateFilingEntityTin(
            ValidationResult result,
            String path,
            FilingEntity entity,
            boolean frenchEntityContext) {
        if (entity == null) {
            return;
        }

        if (isNoTinContext(entity.getTin(), entity.getTinType(), entity.getTinDetail())) {
            validateNoTin(result, path + ".tin", path + ".tinIssuedBy", path + ".tinType",
                    entity.getTin(), entity.getTinIssuedBy(), entity.getTinType(), entity.getTinDetail());
            return;
        }

        if (!hasText(entity.getTinIssuedBy())) {
            result.addWarning(path + ".tinIssuedBy", "filingEntity.tinIssuedBy.recommended",
                    "Le pays emetteur du TIN est recommande pour faciliter le controle.");
        }
        if (!hasText(entity.getTinType())) {
            result.addWarning(path + ".tinType", "filingEntity.tinType.recommended",
                    "Le TypeOfTIN est recommande pour qualifier l'identifiant fiscal.");
        }

        boolean issuedByFrance = isFrance(entity.getTinIssuedBy());
        boolean frenchIdentifier = frenchIdentifierService.looksLikeFrenchIdentifier(entity.getTin());
        boolean shouldCheckFrenchTin = frenchEntityContext || issuedByFrance || frenchIdentifier;
        if (!shouldCheckFrenchTin) {
            return;
        }

        if ((frenchEntityContext || issuedByFrance)
                && hasText(entity.getTin())
                && !frenchIdentifier) {
            result.addWarning(path + ".tin", "filingEntity.france.tinFormat",
                    "Le TIN d'une entite francaise devrait ressembler a un SIREN ou a un IDSP.");
        }
        if (frenchIdentifier && !isFrance(entity.getTinIssuedBy())) {
            result.addWarning(path + ".tinIssuedBy", "filingEntity.france.tinIssuedBy",
                    "Pour un SIREN ou IDSP francais, TIN issuedBy doit valoir FR.");
        }
        if (frenchIdentifier && !frenchIdentifierService.isFrenchTinType(entity.getTinType())) {
            result.addWarning(path + ".tinType", "filingEntity.france.tinType",
                    "Pour un SIREN ou IDSP francais, TypeOfTIN doit valoir GIR3001.");
        }
    }

    private void validateAccountingInfo(ValidationResult result, String path, AccountingInfo accountingInfo) {
        if (accountingInfo == null) {
            result.addError(path, "accountingInfo.required", "Les informations comptables sont obligatoires.");
            return;
        }
        requireText(result, path + ".consolidatedFinancialStatementType",
                accountingInfo.getConsolidatedFinancialStatementType(),
                "accountingInfo.consolidatedFinancialStatementType.required",
                "Le type d'etats financiers consolides est obligatoire.");
        requireText(result, path + ".financialAccountingStandard", accountingInfo.getFinancialAccountingStandard(),
                "accountingInfo.financialAccountingStandard.required",
                "Le referentiel comptable est obligatoire.");
        requireText(result, path + ".currencyCode", accountingInfo.getCurrencyCode(),
                "accountingInfo.currencyCode.required", "La monnaie de presentation est obligatoire.");
        checkCfsOfUpe(result, path + ".consolidatedFinancialStatementType",
                accountingInfo.getConsolidatedFinancialStatementType());
        checkFinancialAccountingStandardLength(result, path + ".financialAccountingStandard",
                accountingInfo.getFinancialAccountingStandard());
        checkCurrencyCode(result, path + ".currencyCode", accountingInfo.getCurrencyCode());
    }

    private void validateReportingPeriod(ValidationResult result, String path, ReportingPeriod period) {
        if (period == null) {
            result.addError(path, "period.required", "La periode fiscale est obligatoire.");
            return;
        }
        if (period.getStartDate() == null) {
            result.addError(path + ".startDate", "period.startDate.required",
                    "La date de debut de periode est obligatoire.");
        }
        if (period.getEndDate() == null) {
            result.addError(path + ".endDate", "period.endDate.required",
                    "La date de fin de periode est obligatoire.");
        }
        if (!period.isChronologicallyValid()) {
            result.addError(path, "period.invalidRange",
                    "La date de debut de periode doit etre anterieure ou egale a la date de fin.");
        }
        if (period.getStartDate() != null
                && period.getEndDate() != null
                && !period.getStartDate().isAfter(period.getEndDate())) {
            long inclusiveDays = ChronoUnit.DAYS.between(period.getStartDate(), period.getEndDate()) + 1;
            if (inclusiveDays < 28) {
                result.addWarning(path, "period.unusuallyShort",
                        "La periode fiscale semble tres courte ; verifier l'exercice declare.");
            }
            if (inclusiveDays > 371) {
                result.addWarning(path, "period.unusuallyLong",
                        "La periode fiscale semble superieure a un exercice standard ; verifier l'exercice declare.");
            }
        }
    }

    private void validateUpeList(ValidationResult result, String path, List<Upe> entities) {
        if (entities == null) {
            return;
        }
        for (int i = 0; i < entities.size(); i++) {
            Upe entity = entities.get(i);
            String itemPath = path + "[" + i + "]";
            if (entity == null) {
                result.addError(itemPath, "upe.required", "L'entite UPE ne doit pas etre vide.");
                continue;
            }
            // TODO: verify whether ExcludedUPE identification can be relaxed under OECD guidance.
            // The form keeps the current strict validation until the business rule is confirmed.
            validateEntityIdentification(result, itemPath + ".identification", entity.getIdentification());
            checkCountryCode(result, itemPath + ".article1035JurisdictionCode",
                    entity.getArticle1035JurisdictionCode());
            if (Boolean.TRUE.equals(entity.getExcludedEntity()) && !hasText(entity.getExcludedUpeStatus())) {
                result.addError(itemPath + ".excludedUpeStatus", "upe.excludedUpeStatus.required",
                        "Le statut d'exclusion de l'UPE est obligatoire lorsque l'UPE est exclue.");
            }
        }
    }

    private void validateConstituentEntityList(
            ValidationResult result,
            String path,
            List<ConstituentEntity> entities) {
        if (entities == null) {
            return;
        }
        for (int i = 0; i < entities.size(); i++) {
            ConstituentEntity entity = entities.get(i);
            String itemPath = path + "[" + i + "]";
            if (entity == null) {
                result.addError(itemPath, "constituentEntity.required",
                        "L'entite constitutive ne doit pas etre vide.");
                continue;
            }
            validateEntityIdentification(result, itemPath + ".identification", entity.getIdentification());
            validateOwnershipChanges(result, itemPath + ".ownershipChanges", entity.getOwnershipChanges());
            if (!hasValues(entity.getOwnerships())) {
                result.addError(itemPath + ".ownerships", "constituentEntity.ownerships.required",
                        "Aucune detention n'est encore renseignee pour cette entite.");
            } else {
                for (int j = 0; j < entity.getOwnerships().size(); j++) {
                    validateOwnership(result, itemPath + ".ownerships[" + j + "]", entity.getOwnerships().get(j));
                }
            }
            validateQiir(result, itemPath + ".qiir", entity.getQiir());
            validateQutpr(result, itemPath + ".qutpr", entity.getQutpr());
        }
    }

    private void validateExcludedEntityList(ValidationResult result, String path, List<ExcludedEntity> entities) {
        if (entities == null) {
            return;
        }
        for (int i = 0; i < entities.size(); i++) {
            ExcludedEntity entity = entities.get(i);
            String itemPath = path + "[" + i + "]";
            if (entity == null) {
                result.addError(itemPath, "excludedEntity.required", "L'entite exclue ne doit pas etre vide.");
                continue;
            }
            requireText(result, itemPath + ".name", entity.getName(),
                    "excludedEntity.name.required", "Le nom de l'entite exclue est obligatoire.");
            requireText(result, itemPath + ".type", entity.getType(),
                    "excludedEntity.type.required", "Le type de l'entite exclue est obligatoire.");
            if (entity.getChangedSincePreviousYear() == null) {
                result.addError(itemPath + ".changedSincePreviousYear", "excludedEntity.change.required",
                        "L'indicateur de changement depuis l'exercice precedent est obligatoire.");
            }
        }
    }

    private void validateEntityIdentification(ValidationResult result, String path, EntityIdentification identification) {
        if (identification == null) {
            result.addError(path, "entityIdentification.required", "L'identification de l'entite est obligatoire.");
            return;
        }
        requireText(result, path + ".name", identification.getName(),
                "entityIdentification.name.required", "Le nom de l'entite est obligatoire.");
        requireCountryCodeList(result, path + ".residenceCountryCodes", identification.getResidenceCountryCodes(),
                "entityIdentification.residenceCountryCodes.required",
                "Au moins un pays de residence est obligatoire.");
        boolean frenchEntityContext = containsFrance(identification.getResidenceCountryCodes());
        if (!hasValues(identification.getTins())) {
            result.addError(path + ".tins", "entityIdentification.tins.required",
                    "Au moins un TIN est obligatoire.");
        } else {
            for (int i = 0; i < identification.getTins().size(); i++) {
                validateTin(result, path + ".tins[" + i + "]", identification.getTins().get(i), frenchEntityContext);
            }
        }
        if (!hasTextValue(identification.getRules())) {
            result.addError(path + ".rules", "entityIdentification.rules.required",
                    "Au moins une regle GloBE est obligatoire.");
        }
        if (!hasTextValue(identification.getGlobeStatuses())) {
            result.addError(path + ".globeStatuses", "entityIdentification.globeStatuses.required",
                    "Au moins un statut GloBE est obligatoire.");
        }
    }

    private void validateTin(ValidationResult result, String path, Tin tin) {
        validateTin(result, path, tin, false);
    }

    private void validateTin(ValidationResult result, String path, Tin tin, boolean frenchEntityContext) {
        if (tin == null) {
            result.addError(path, "tin.required", "Le TIN ne doit pas etre vide.");
            return;
        }
        requireText(result, path + ".value", tin.getValue(), "tin.value.required", "La valeur du TIN est obligatoire.");
        checkCountryCode(result, path + ".issuedBy", tin.getIssuedBy());
        validateNoTin(result, path + ".value", path + ".issuedBy", path + ".typeOfTin",
                tin.getValue(), tin.getIssuedBy(), tin.getTypeOfTin(), tin);
        if (isNoTinContext(tin.getValue(), tin.getTypeOfTin(), tin)) {
            return;
        }
        validateFrenchTin(result, path, tin, frenchEntityContext);
    }

    private void validateNoTin(
            ValidationResult result,
            String valuePath,
            String issuedByPath,
            String typePath,
            String value,
            String issuedBy,
            String typeOfTin,
            Tin tin) {
        boolean noTinValue = frenchIdentifierService.isNoTinValue(value);
        boolean noTinType = frenchIdentifierService.isNoTinType(typeOfTin);
        boolean unknown = tin != null && Boolean.TRUE.equals(tin.getUnknown());
        if (!noTinValue && !noTinType && !unknown) {
            return;
        }

        if (!noTinValue) {
            result.addWarning(valuePath, "tin.notin.value",
                    "Lorsque le TIN est indisponible, la valeur attendue est NOTIN.");
        }
        if (!noTinType) {
            result.addWarning(typePath, "tin.notin.type",
                    "Lorsque TIN vaut NOTIN, TypeOfTIN doit valoir GIR3004.");
        }
        if (!unknown) {
            result.addWarning(valuePath, "tin.notin.unknown",
                    "Lorsque TIN vaut NOTIN, l'attribut unknown doit valoir true.");
        }
        if (hasText(issuedBy)) {
            result.addWarning(issuedByPath, "tin.notin.issuedBy",
                    "Lorsque TIN vaut NOTIN, TIN issuedBy ne doit pas etre renseigne.");
        }
    }

    private boolean isNoTinContext(String value, String typeOfTin, Tin tin) {
        return frenchIdentifierService.isNoTinValue(value)
                || frenchIdentifierService.isNoTinType(typeOfTin)
                || tin != null && Boolean.TRUE.equals(tin.getUnknown());
    }

    private void validateFrenchTin(ValidationResult result, String path, Tin tin, boolean frenchEntityContext) {
        if (tin == null || !hasText(tin.getValue()) || frenchIdentifierService.isNoTinValue(tin.getValue())) {
            return;
        }

        boolean issuedByFrance = isFrance(tin.getIssuedBy());
        boolean frenchIdentifier = frenchIdentifierService.looksLikeFrenchIdentifier(tin.getValue());
        boolean shouldCheckFrenchTin = frenchEntityContext || issuedByFrance || frenchIdentifier;
        if (!shouldCheckFrenchTin) {
            return;
        }

        if ((frenchEntityContext || issuedByFrance) && !frenchIdentifier) {
            result.addWarning(path + ".value", "tin.france.format",
                    "Pour une entite francaise, le TIN devrait ressembler a un SIREN ou a un IDSP.");
        }
        if (frenchIdentifier && !isFrance(tin.getIssuedBy())) {
            result.addWarning(path + ".issuedBy", "tin.france.issuedBy",
                    "Pour un SIREN ou IDSP francais, TIN issuedBy doit valoir FR.");
        }
        if (frenchIdentifier && !frenchIdentifierService.isFrenchTinType(tin.getTypeOfTin())) {
            result.addWarning(path + ".typeOfTin", "tin.france.typeOfTin",
                    "Pour un SIREN ou IDSP francais, TypeOfTIN doit valoir GIR3001.");
        }
    }

    private void validateOwnership(ValidationResult result, String path, Ownership ownership) {
        if (ownership == null) {
            result.addError(path, "ownership.required", "La detention ne doit pas etre vide.");
            return;
        }
        requireText(result, path + ".ownershipType", ownership.getOwnershipType(),
                "ownership.ownershipType.required", "Le type de detention est obligatoire.");
        validateTin(result, path + ".ownerTinDetail", ownership.getOwnerTinDetail());
        if (ownership.getOwnershipPercentage() == null) {
            result.addError(path + ".ownershipPercentage", "ownership.ownershipPercentage.required",
                    "Le pourcentage de detention est obligatoire.");
        }
        checkUnitPercentage(result, path + ".ownershipPercentage", ownership.getOwnershipPercentage());
    }

    private void validateOwnershipChanges(ValidationResult result, String path, List<OwnershipChange> changes) {
        if (changes == null) {
            return;
        }
        for (int i = 0; i < changes.size(); i++) {
            OwnershipChange change = changes.get(i);
            String itemPath = path + "[" + i + "]";
            if (change == null) {
                result.addError(itemPath, "ownershipChange.required",
                        "Le changement de detention ne doit pas etre vide.");
                continue;
            }
            if (change.getChangeDate() == null) {
                result.addError(itemPath + ".changeDate", "ownershipChange.changeDate.required",
                        "La date du changement est obligatoire.");
            }
            if (!hasTextValue(change.getPreGlobeStatuses())) {
                result.addError(itemPath + ".preGlobeStatuses", "ownershipChange.preGlobeStatuses.required",
                        "Au moins un statut GloBE anterieur est obligatoire.");
            }
            if (!hasValues(change.getPreOwnerships())) {
                result.addWarning(itemPath + ".preOwnerships", "ownershipChange.preOwnerships.missing",
                        "Aucune detention anterieure n'est renseignee ; verifier que le cas ne l'exige pas.");
            } else {
                for (int j = 0; j < change.getPreOwnerships().size(); j++) {
                    validatePreOwnership(result, itemPath + ".preOwnerships[" + j + "]",
                            change.getPreOwnerships().get(j));
                }
            }
        }
    }

    private void validatePreOwnership(ValidationResult result, String path, PreOwnership ownership) {
        if (ownership == null) {
            result.addError(path, "preOwnership.required", "La detention anterieure ne doit pas etre vide.");
            return;
        }
        requireText(result, path + ".ownershipType", ownership.getOwnershipType(),
                "preOwnership.ownershipType.required", "Le type de detention anterieure est obligatoire.");
        validateTin(result, path + ".tin", ownership.getTin());
        if (ownership.getPreOwnershipPercentage() == null) {
            result.addError(path + ".preOwnershipPercentage", "preOwnership.percentage.required",
                    "Le pourcentage anterieur est obligatoire.");
        }
        checkUnitPercentage(result, path + ".preOwnershipPercentage", ownership.getPreOwnershipPercentage());
    }

    private void validateQiir(ValidationResult result, String path, Qiir qiir) {
        if (qiir == null) {
            return;
        }
        requireText(result, path + ".popeIpe", qiir.getPopeIpe(),
                "qiir.popeIpe.required", "Le statut POPE-IPE est obligatoire lorsque QIIR est renseigne.");
        QiirException exception = qiir.getException();
        if (exception == null) {
            return;
        }
        if (exception.hasConflictingRules()) {
            result.addError(path + ".exception.exceptionRule", "qiir.exceptionRule.exclusive",
                    "Une exception QIIR ne peut pas contenir simultanement Art2.1.3 et Art2.1.5.");
        }
        if (!exception.hasExclusiveRule()) {
            result.addError(path + ".exception.exceptionRule", "qiir.exceptionRule.required",
                    "La regle d'exception QIIR doit etre Art2.1.3 ou Art2.1.5.");
        }
        validateTin(result, path + ".exception.tin", exception.getTin());
    }

    private void validateQutpr(ValidationResult result, String path, Qutpr qutpr) {
        if (qutpr == null) {
            return;
        }
        if (qutpr.getArt93() == null) {
            result.addError(path + ".art93", "qutpr.art93.required",
                    "Art9.3 est obligatoire lorsque QUTPR est renseigne.");
        }
        checkUnitPercentage(result, path + ".aggregateOwnership", qutpr.getAggregateOwnership());
    }

    private void validateEtrComputation(ValidationResult result, String path, EtrComputation computation) {
        if (computation == null) {
            return;
        }
        checkUnitPercentage(result, path + ".effectiveTaxRate", computation.getEffectiveTaxRate());
        checkUnitPercentage(result, path + ".topUpTaxPercentage", computation.getTopUpTaxPercentage());
    }

    private void validateTopUpTaxComputation(
            ValidationResult result,
            String path,
            TopUpTaxComputation computation) {
        if (computation == null) {
            return;
        }
        // Pas de controle fiscal detaille ici. Les montants seront verifies par des regles dediees plus tard.
    }

    private void validateUtprAttributionLine(ValidationResult result, String path, UtprAttributionLine line) {
        if (line == null) {
            result.addError(path, "utprAttributionLine.required", "La ligne d'attribution ne doit pas etre vide.");
            return;
        }
        requireText(result, path + ".jurisdictionCode", line.getJurisdictionCode(),
                "utprAttributionLine.jurisdictionCode.required", "La juridiction est obligatoire.");
        checkCountryCode(result, path + ".jurisdictionCode", line.getJurisdictionCode());
        if (line.getUtprTopUpTaxCarryForward() == null) {
            result.addError(path + ".utprTopUpTaxCarryForward",
                    "utprAttributionLine.utprTopUpTaxCarryForward.required",
                    "Le report d'impot complementaire UTPR entrant est obligatoire.");
        }
        checkIntegerWarning(result, path + ".utprTopUpTaxCarryForward", line.getUtprTopUpTaxCarryForward(),
                "utprAttributionLine.utprTopUpTaxCarryForward.integer",
                "UTPRTopUpTaxCarryForward est un entier dans le schema XML.");
        checkIntegerWarning(result, path + ".employees", line.getEmployees(),
                "utprAttributionLine.employees.integer",
                "Employees est un entier dans le schema XML.");
        checkIntegerWarning(result, path + ".tangibleAssetValue", line.getTangibleAssetValue(),
                "utprAttributionLine.tangibleAssetValue.integer",
                "TangibleAssetValue est un entier dans le schema XML.");
        if (line.getUtprPercentage() == null) {
            result.addError(path + ".utprPercentage", "utprAttributionLine.utprPercentage.required",
                    "Le pourcentage UTPR est obligatoire.");
        }
        checkUnitPercentage(result, path + ".utprPercentage", line.getUtprPercentage());
        if (line.getAllocatedTopUpTaxAmount() == null) {
            result.addError(path + ".allocatedTopUpTaxAmount",
                    "utprAttributionLine.allocatedTopUpTaxAmount.required",
                    "Le montant d'impot complementaire attribue est obligatoire.");
        }
        checkIntegerWarning(result, path + ".allocatedTopUpTaxAmount", line.getAllocatedTopUpTaxAmount(),
                "utprAttributionLine.allocatedTopUpTaxAmount.integer",
                "UTPRTopUpTaxAttributed est un entier dans le schema XML.");
        if (line.getAdditionalCashTaxExpense() == null) {
            result.addError(path + ".additionalCashTaxExpense",
                    "utprAttributionLine.additionalCashTaxExpense.required",
                    "La charge d'impot additionnelle est obligatoire.");
        }
        checkIntegerWarning(result, path + ".additionalCashTaxExpense", line.getAdditionalCashTaxExpense(),
                "utprAttributionLine.additionalCashTaxExpense.integer",
                "AddCashTaxExpense est un entier dans le schema XML.");
        if (line.getUtprTopUpTaxCarriedForward() == null) {
            result.addError(path + ".utprTopUpTaxCarriedForward",
                    "utprAttributionLine.utprTopUpTaxCarriedForward.required",
                    "Le report d'impot complementaire UTPR sortant est obligatoire.");
        }
        checkIntegerWarning(result, path + ".utprTopUpTaxCarriedForward", line.getUtprTopUpTaxCarriedForward(),
                "utprAttributionLine.utprTopUpTaxCarriedForward.integer",
                "UTPRTopUpTaxCarriedForward est un entier dans le schema XML.");
    }

    private void validateAdditionalDataPoints(ValidationResult result, String path, List<AdditionalDataPoint> points) {
        if (points == null) {
            return;
        }
        for (int i = 0; i < points.size(); i++) {
            AdditionalDataPoint point = points.get(i);
            String itemPath = path + "[" + i + "]";
            if (point == null) {
                result.addWarning(itemPath, "additionalDataPoint.empty",
                        "Un point de donnees additionnelles vide sera ignore.");
                continue;
            }
            if (!point.hasAnyValue()) {
                result.addWarning(itemPath, "additionalDataPoint.empty",
                        "Un point de donnees additionnelles vide sera ignore.");
                continue;
            }
            checkIntegerWarning(result, itemPath + ".amount", point.getAmount(),
                    "additionalDataPoint.amount.integer",
                    "Amount est un entier dans le schema XML.");
            checkUnitPercentage(result, itemPath + ".percentage", point.getPercentage());
        }
    }

    private void requireCountryCodeList(
            ValidationResult result,
            String path,
            List<String> countryCodes,
            String code,
            String message) {
        if (!hasTextValue(countryCodes)) {
            result.addError(path, code, message);
            return;
        }
        checkCountryCodeList(result, path, countryCodes);
    }

    private void checkCountryCodeList(ValidationResult result, String path, List<String> countryCodes) {
        if (countryCodes == null) {
            return;
        }
        for (int i = 0; i < countryCodes.size(); i++) {
            checkCountryCode(result, path + "[" + i + "]", countryCodes.get(i));
        }
    }

    private void checkCountryCode(ValidationResult result, String fieldPath, String value) {
        if (hasText(value) && value.trim().length() != 2) {
            result.addError(fieldPath, "countryCode.invalidLength",
                    "Le code pays doit contenir deux caracteres lorsqu'il est renseigne.");
        }
    }

    private void checkMessageSpecCountryCode(ValidationResult result, String fieldPath, String value) {
        if (!hasText(value)) {
            return;
        }
        String cleanValue = value.trim();
        if (cleanValue.length() != 2) {
            result.addError(fieldPath, "countryCode.invalidLength",
                    "Le code pays doit contenir deux caracteres lorsqu'il est renseigne.");
            return;
        }
        if (!cleanValue.equals(cleanValue.toUpperCase(Locale.ROOT))) {
            result.addError(fieldPath, "countryCode.invalidCase",
                    "Le code pays doit etre saisi en majuscules.");
        }
    }

    private void checkMessageSpecReportingPeriod(ValidationResult result, LocalDate reportingPeriod) {
        if (reportingPeriod != null && reportingPeriod.getYear() > LocalDate.now().getYear() + 1) {
            result.addWarning("messageSpec.reportingPeriod", "messageSpec.reportingPeriod.future",
                    "La periode de reporting semble tres future pour un depot courant ; verifier l'exercice declare.");
        }
    }

    private void addFranceFilingHints(ValidationResult result, MessageSpec messageSpec) {
        boolean transmittingFrance = isFrance(messageSpec.getTransmittingCountry());
        boolean receivingFrance = isFrance(messageSpec.getReceivingCountry());
        boolean frenchFiling = transmittingFrance || receivingFrance;

        if (transmittingFrance && hasText(messageSpec.getReceivingCountry()) && !receivingFrance) {
            result.addWarning("messageSpec.receivingCountry", "franceFiling.receivingCountry.check",
                    "Pour un depot France, le pays destinataire est generalement FR.");
        }
        if (receivingFrance && hasText(messageSpec.getTransmittingCountry()) && !transmittingFrance) {
            result.addWarning("messageSpec.transmittingCountry", "franceFiling.transmittingCountry.check",
                    "Pour un depot France, le pays emetteur est generalement FR.");
        }
        if (frenchFiling && hasText(messageSpec.getMessageRefId())
                && !messageSpec.getMessageRefId().trim().toUpperCase(Locale.ROOT).startsWith("FR")) {
            result.addWarning("messageSpec.messageRefId", "franceFiling.messageRefId.prefix",
                    "Pour un depot France, la reference MessageRefId devrait commencer par FR.");
        }
        if (frenchFiling && hasText(messageSpec.getMessageRefId()) && messageSpec.getReportingPeriod() != null) {
            String expectedPrefix = "FR" + messageSpec.getReportingPeriod().getYear() + "FR";
            if (!messageSpec.getMessageRefId().trim().toUpperCase(Locale.ROOT).startsWith(expectedPrefix)) {
                result.addWarning("messageSpec.messageRefId", "franceFiling.messageRefId.expectedPrefix",
                        "Pour un depot France, la reference MessageRefId devrait commencer par "
                                + expectedPrefix + ".");
            }
        }
    }

    private void validateMessageRefIdFormat(ValidationResult result, MessageSpec messageSpec) {
        String messageRefId = messageSpec.getMessageRefId();
        if (!hasText(messageRefId)) {
            return;
        }

        String cleanValue = messageRefId.trim();
        if (cleanValue.length() > MESSAGE_REF_ID_MAX_LENGTH) {
            result.addWarning("messageSpec.messageRefId", "messageSpec.messageRefId.tooLong",
                    "La reference du message ne devrait pas depasser 170 caracteres.");
        }
        if (containsWhitespace(cleanValue)) {
            result.addWarning("messageSpec.messageRefId", "messageSpec.messageRefId.space",
                    "La reference MessageRefId doit etre concatenee sans espace.");
        }
        if (cleanValue.contains("_")) {
            result.addWarning("messageSpec.messageRefId", "messageSpec.messageRefId.underscore",
                    "La reference MessageRefId ne devrait pas contenir de underscore.");
        }
        if (cleanValue.contains("-")) {
            result.addWarning("messageSpec.messageRefId", "messageSpec.messageRefId.hyphen",
                    "La reference MessageRefId ne devrait pas contenir de tiret.");
        }
        if (!cleanValue.matches("[A-Za-z0-9]+")) {
            result.addWarning("messageSpec.messageRefId", "messageSpec.messageRefId.nonAlphanumeric",
                    "La reference MessageRefId devrait contenir uniquement des caracteres alphanumeriques.");
        }
    }

    private void checkCurrencyCode(ValidationResult result, String fieldPath, String value) {
        if (hasText(value) && value.trim().length() != 3) {
            result.addError(fieldPath, "currencyCode.invalidLength",
                    "Le code monnaie doit contenir trois caracteres lorsqu'il est renseigne.");
        }
    }

    private void checkCfsOfUpe(ValidationResult result, String fieldPath, String value) {
        if (!hasText(value)) {
            return;
        }
        String cleanValue = removeWhitespace(value).toUpperCase(Locale.ROOT);
        if (!isOneOf(cleanValue, "GIR501", "GIR502", "GIR503", "GIR504")) {
            result.addError(fieldPath, "accountingInfo.consolidatedFinancialStatementType.invalid",
                    "Le type d\u2019\u00E9tats financiers consolid\u00E9s doit \u00EAtre GIR501, GIR502, GIR503 ou GIR504.");
        }
    }

    private void checkFinancialAccountingStandardLength(ValidationResult result, String fieldPath, String value) {
        if (!hasText(value)) {
            return;
        }
        String cleanValue = value.trim();
        if (cleanValue.length() > FINANCIAL_ACCOUNTING_STANDARD_MAX_LENGTH) {
            result.addError(fieldPath, "accountingInfo.financialAccountingStandard.tooLong",
                    "Le r\u00E9f\u00E9rentiel comptable ne doit pas d\u00E9passer 200 caract\u00E8res.");
        }
    }

    private void checkNonNegativePercentage(ValidationResult result, String fieldPath, BigDecimal value) {
        if (value != null && value.signum() < 0) {
            result.addError(fieldPath, "percentage.negative",
                    "Le pourcentage ne doit pas etre negatif lorsqu'il est renseigne.");
        }
    }

    private void checkUnitPercentage(ValidationResult result, String fieldPath, BigDecimal value) {
        checkNonNegativePercentage(result, fieldPath, value);
        if (value != null && value.compareTo(BigDecimal.ONE) > 0) {
            result.addError(fieldPath, "percentage.tooHigh",
                    "Le pourcentage stocke doit etre compris entre 0 et 1.");
        }
    }

    private void checkIntegerWarning(
            ValidationResult result,
            String fieldPath,
            BigDecimal value,
            String code,
            String message) {
        if (value != null && value.stripTrailingZeros().scale() > 0) {
            result.addWarning(fieldPath, code, message);
        }
    }

    private void requireText(
            ValidationResult result,
            String fieldPath,
            String value,
            String code,
            String message) {
        if (!hasText(value)) {
            result.addError(fieldPath, code, message);
        }
    }

    private void requireBoolean(
            ValidationResult result,
            String fieldPath,
            Boolean value,
            String code,
            String message) {
        if (value == null) {
            result.addError(fieldPath, code, message);
        }
    }

    private void checkEnumValues(
            ValidationResult result,
            String fieldPath,
            List<String> values,
            String prefix,
            int firstCode,
            int lastCode,
            String message) {
        if (values == null) {
            return;
        }
        for (int i = 0; i < values.size(); i++) {
            checkEnumValue(result, fieldPath + "[" + i + "]", values.get(i), prefix, firstCode, lastCode, message);
        }
    }

    private void checkEnumValue(
            ValidationResult result,
            String fieldPath,
            String value,
            String prefix,
            int firstCode,
            int lastCode,
            String message) {
        if (!hasText(value)) {
            return;
        }
        String normalizedValue = value.trim().toUpperCase(Locale.ROOT);
        if (!normalizedValue.startsWith(prefix)) {
            result.addError(fieldPath, "enum.invalid", message);
            return;
        }
        try {
            int numericValue = Integer.parseInt(normalizedValue.substring(prefix.length()));
            if (numericValue < firstCode || numericValue > lastCode) {
                result.addError(fieldPath, "enum.invalid", message);
            }
        } catch (NumberFormatException exception) {
            result.addError(fieldPath, "enum.invalid", message);
        }
    }

    private boolean hasSummaryConditionalData(Summary summary) {
        return summary != null
                && (hasTextValue(summary.getSafeHarbours())
                        || hasText(summary.getEtrRange())
                        || summary.getSbieNotApplicable() != null
                        || summary.getSbieNoTopUpTax() != null
                        || hasText(summary.getQdmttTopUpTaxRange())
                        || hasText(summary.getGlobeTopUpTaxRange()));
    }

    private boolean hasSummaryTaxingRight(Summary summary) {
        return summary != null
                && summary.getTaxingRights() != null
                && summary.getTaxingRights().stream()
                        .anyMatch(taxingRight -> taxingRight != null && taxingRight.hasAnyValue());
    }

    private boolean containsValue(List<String> values, String expectedValue) {
        if (values == null || expectedValue == null) {
            return false;
        }
        return values.stream()
                .anyMatch(value -> hasText(value) && expectedValue.equalsIgnoreCase(value.trim()));
    }

    private boolean containsFrance(List<String> countryCodes) {
        if (countryCodes == null) {
            return false;
        }
        return countryCodes.stream().anyMatch(this::isFrance);
    }

    private boolean isFrance(String value) {
        return frenchIdentifierService.isFrance(value);
    }

    private String removeWhitespace(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (!Character.isWhitespace(character) && character != '\u00A0') {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    private boolean containsWhitespace(String value) {
        if (value == null) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i)) || value.charAt(i) == '\u00A0') {
                return true;
            }
        }
        return false;
    }

    private boolean hasUtprAttributionData(UTPRAttribution attribution) {
        return attribution != null
                && (attribution.getDocSpec() != null
                        || hasTextValue(attribution.getRecipientJurisdictionCodes())
                        || hasValues(attribution.getAttributionLines())
                        || hasText(attribution.getAdditionalInfo())
                        || hasValues(attribution.getAdditionalDataPoints()));
    }

    private boolean hasTextValue(List<String> values) {
        if (values == null) {
            return false;
        }
        return values.stream().anyMatch(this::hasText);
    }

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private boolean isOneOf(String value, String... expectedValues) {
        for (String expectedValue : expectedValues) {
            if (expectedValue.equals(value)) {
                return true;
            }
        }
        return false;
    }
}
