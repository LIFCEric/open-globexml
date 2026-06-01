package fr.openglobexml.service.form;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.service.docspec.DocSpecDefaultsService;
import fr.openglobexml.service.docspec.DocSpecFormModel;
import fr.openglobexml.service.filing.FilingInfoDefaultsService;
import fr.openglobexml.service.message.MessageSpecDefaultsService;
import fr.openglobexml.service.reference.ReferenceDataService;
import fr.openglobexml.service.reference.ReferenceOption;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Prepare les modeles de donnees transmis aux futures JSP.
 */
public class FormModelService {

    private static final String MESSAGE_REF_ID_FORMAT = "FRYYYYFRSIRENX";
    private static final String MESSAGE_REF_ID_EXAMPLE = "FR2024FR123456789D20260529143015";

    private final GlobeWorkflowService workflowService;
    private final GlobeReturnValidationService validationService;
    private final ReferenceDataService referenceDataService;
    private final MessageSpecDefaultsService messageSpecDefaultsService;
    private final FilingInfoDefaultsService filingInfoDefaultsService;
    private final DocSpecDefaultsService docSpecDefaultsService;

    public FormModelService() {
        this(new GlobeWorkflowService(), new GlobeReturnValidationService(), new ReferenceDataService(),
                new MessageSpecDefaultsService());
    }

    public FormModelService(
            GlobeWorkflowService workflowService,
            GlobeReturnValidationService validationService,
            ReferenceDataService referenceDataService) {
        this(workflowService, validationService, referenceDataService, new MessageSpecDefaultsService());
    }

    public FormModelService(
            GlobeWorkflowService workflowService,
            GlobeReturnValidationService validationService,
            ReferenceDataService referenceDataService,
            MessageSpecDefaultsService messageSpecDefaultsService) {
        this(workflowService, validationService, referenceDataService, messageSpecDefaultsService,
                new FilingInfoDefaultsService());
    }

    public FormModelService(
            GlobeWorkflowService workflowService,
            GlobeReturnValidationService validationService,
            ReferenceDataService referenceDataService,
            MessageSpecDefaultsService messageSpecDefaultsService,
            FilingInfoDefaultsService filingInfoDefaultsService) {
        this.workflowService = workflowService;
        this.validationService = validationService;
        this.referenceDataService = referenceDataService;
        this.messageSpecDefaultsService = messageSpecDefaultsService;
        this.filingInfoDefaultsService = filingInfoDefaultsService;
        this.docSpecDefaultsService = new DocSpecDefaultsService();
    }

    public Map<String, Object> buildWelcomeModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.WELCOME,
                validationService.validateDraft(draft));
        model.put("canStartSummary", workflowService.canAccessStep(draft, GlobeWorkflowStep.SUMMARY));
        model.put("canExport", workflowService.canAccessStep(draft, GlobeWorkflowStep.EXPORT));
        return model;
    }

    public Map<String, Object> buildMessageSpecModel(GlobeReturn draft) {
        MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.MESSAGE_SPEC,
                validationService.validateMessageSpec(messageSpec));
        model.put("messageSpec", messageSpec);
        model.put("messageTypeIndicOptions", referenceDataService.getMessageTypeIndicOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        model.put("suggestedMessageRefId", messageSpecDefaultsService.buildSuggestedFrenchMessageRefId(
                messageSpec,
                draft != null ? draft.getFilingInfo() : null));
        model.put("canSuggestMessageRefId", messageSpecDefaultsService.canSuggestFrenchMessageRefId(
                messageSpec,
                draft != null ? draft.getFilingInfo() : null));
        model.put("messageRefIdExplanation", messageSpecDefaultsService.explainFrenchMessageRefId(
                messageSpec,
                draft != null ? draft.getFilingInfo() : null));
        model.put("messageRefIdFormat", MESSAGE_REF_ID_FORMAT);
        model.put("messageRefIdExample", MESSAGE_REF_ID_EXAMPLE);
        model.put("isFrenchFiling", messageSpecDefaultsService.isFrenchFiling(messageSpec));
        model.put("messageSpecHelp", buildMessageSpecHelp());
        return model;
    }

    public Map<String, Object> buildFilingInfoModel(GlobeReturn draft) {
        FilingInfo filingInfo = draft != null ? draft.getFilingInfo() : null;
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        AccountingInfo accountingInfo = filingInfo != null ? filingInfo.getAccountingInfo() : null;
        ReportingPeriod filingPeriod = filingInfo != null ? filingInfo.getPeriod() : null;
        DocSpec filingDocSpec = filingInfo != null ? filingInfo.getDocSpec() : null;
        MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
        List<ReferenceOption> docTypeIndicOptions = referenceDataService.getDocTypeIndicOptions();

        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.FILING_INFO,
                validationService.validateFilingInfo(filingInfo, messageSpec));
        model.put("filingInfo", filingInfo);
        model.put("filingEntity", filingEntity);
        model.put("accountingInfo", accountingInfo);
        model.put("filingPeriod", filingPeriod);
        model.put("filingDocSpec", filingDocSpec);
        model.put("docTypeIndicOptions", docTypeIndicOptions);
        model.put("filingDocSpecForm", docSpecDefaultsService.buildFormModel(
                DocSpecDefaultsService.FILING_INFO,
                "FilingInfo",
                "filingInfo.docSpec",
                "filingInfo.docSpec",
                filingDocSpec,
                docTypeIndicOptions,
                messageSpec,
                filingInfo));
        model.put("filingEntityRoleOptions", referenceDataService.getFilingEntityRoleOptions());
        model.put("cfsOfUpeOptions", referenceDataService.getCfsOfUpeOptions());
        model.put("tinTypeOptions", referenceDataService.getTinTypeOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        model.put("commonCurrencyCodes", referenceDataService.getCommonCurrencyCodes());
        model.put("suggestedFilingDocRefId", filingInfoDefaultsService.buildSuggestedFilingDocRefId(
                messageSpec,
                filingInfo));
        model.put("canSuggestFilingDocRefId", filingInfoDefaultsService.canSuggestFilingDocRefId(
                messageSpec,
                filingInfo));
        model.put("filingDocRefIdExplanation", filingInfoDefaultsService.explainFilingDocRefIdSuggestion(
                messageSpec,
                filingInfo));
        model.put("filingInfoHelp", buildFilingInfoHelp());
        return model;
    }

    public Map<String, Object> buildGeneralSectionModel(GlobeReturn draft) {
        GeneralSection generalSection = draft != null ? draft.getGeneralSection() : null;
        MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
        FilingInfo filingInfo = draft != null ? draft.getFilingInfo() : null;
        List<ReferenceOption> docTypeIndicOptions = referenceDataService.getDocTypeIndicOptions();
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.GENERAL_SECTION,
                validationService.validateGeneralSection(generalSection, messageSpec, filingInfo));
        model.put("generalSection", generalSection);
        model.put("docTypeIndicOptions", docTypeIndicOptions);
        model.put("generalDocSpecForm", docSpecDefaultsService.buildFormModel(
                DocSpecDefaultsService.GENERAL_SECTION,
                "GeneralSection",
                "generalSection.docSpec",
                "generalSection.docSpec",
                generalSection != null ? generalSection.getDocSpec() : null,
                docTypeIndicOptions,
                messageSpec,
                filingInfo));
        model.put("rulesOptions", referenceDataService.getRulesOptions());
        model.put("globeStatusOptions", referenceDataService.getGlobeStatusOptions());
        model.put("ownershipTypeOptions", referenceDataService.getOwnershipTypeOptions());
        model.put("excludedUpeStatusOptions", referenceDataService.getExcludedUpeStatusOptions());
        model.put("excludedEntityTypeOptions", referenceDataService.getExcludedEntityTypeOptions());
        model.put("popeIpeOptions", referenceDataService.getPopeIpeOptions());
        model.put("preGlobeStatusOptions", referenceDataService.getPreGlobeStatusOptions());
        model.put("tinTypeOptions", referenceDataService.getTinTypeOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        return model;
    }

    public Map<String, Object> buildSummaryModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.SUMMARY,
                validateSummaries(draft));
        model.put("summaries", draft != null ? draft.getSummaries() : null);
        model.put("docTypeIndicOptions", referenceDataService.getDocTypeIndicOptions());
        model.put("summaryDocSpecForms", buildSummaryDocSpecForms(draft));
        model.put("safeHarbourOptions", referenceDataService.getSafeHarbourOptions());
        model.put("etrRangeOptions", referenceDataService.getEtrRangeOptions());
        model.put("topUpTaxRangeOptions", referenceDataService.getTopUpTaxRangeOptions());
        model.put("qdmttTopUpTaxRangeOptions", referenceDataService.getTopUpTaxRangeOptions());
        model.put("globeTopUpTaxRangeOptions", referenceDataService.getGlobeTopUpTaxRangeOptions());
        model.put("typeOfSubGroupOptions", referenceDataService.getTypeOfSubGroupOptions());
        model.put("tinTypeOptions", referenceDataService.getTinTypeOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        return model;
    }

    public Map<String, Object> buildJurisdictionSectionModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.JURISDICTION_SECTION,
                validateJurisdictionSections(draft));
        model.put("jurisdictionSections", draft != null ? draft.getJurisdictionSections() : null);
        model.put("docTypeIndicOptions", referenceDataService.getDocTypeIndicOptions());
        model.put("jurisdictionDocSpecForms", buildJurisdictionDocSpecForms(draft));
        model.put("safeHarbourOptions", referenceDataService.getSafeHarbourOptions());
        model.put("etrRangeOptions", referenceDataService.getEtrRangeOptions());
        model.put("topUpTaxRangeOptions", referenceDataService.getTopUpTaxRangeOptions());
        model.put("typeOfSubGroupOptions", referenceDataService.getTypeOfSubGroupOptions());
        model.put("etrTypeOfSubGroupOptions", referenceDataService.getEtrTypeOfSubGroupOptions());
        model.put("deMinimisSimpleBasisOptions", referenceDataService.getDeMinimisSimpleBasisOptions());
        model.put("adjustmentItemOptions", referenceDataService.getAdjustmentItemOptions());
        model.put("currentAdjustedTaxOptions", referenceDataService.getCurrentAdjustedTaxOptions());
        model.put("deferredAdjustedTaxOptions", referenceDataService.getDeferredAdjustedTaxOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        model.put("commonCurrencyCodes", referenceDataService.getCommonCurrencyCodes());
        model.put("tinTypeOptions", referenceDataService.getTinTypeOptions());
        return model;
    }

    public Map<String, Object> buildUtprAttributionModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.UTPR_ATTRIBUTION,
                validateUtprAttributions(draft));
        model.put("utprAttributions", draft != null ? draft.getUtprAttributions() : null);
        model.put("docTypeIndicOptions", referenceDataService.getDocTypeIndicOptions());
        model.put("utprDocSpecForms", buildUtprDocSpecForms(draft));
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        model.put("utprAttributionHelp", buildUtprAttributionHelp());
        return model;
    }

    public Map<String, Object> buildReviewModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.REVIEW,
                validationService.validateDraft(draft));
        model.put("canExport", workflowService.canAccessStep(draft, GlobeWorkflowStep.EXPORT));
        model.put("messageSpec", draft != null ? draft.getMessageSpec() : null);
        model.put("filingInfo", draft != null ? draft.getFilingInfo() : null);
        model.put("generalSection", draft != null ? draft.getGeneralSection() : null);
        model.put("summaries", draft != null ? draft.getSummaries() : null);
        model.put("jurisdictionSections", draft != null ? draft.getJurisdictionSections() : null);
        model.put("utprAttributions", draft != null ? draft.getUtprAttributions() : null);
        return model;
    }

    private Map<String, Object> buildBaseModel(
            GlobeReturn draft,
            GlobeWorkflowStep currentStep,
            ValidationResult validationResult) {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("draft", draft);
        model.put("workflowSteps", workflowService.getSteps());
        model.put("currentStep", currentStep);
        model.put("completionPercentage", workflowService.getCompletionPercentage(draft));
        model.put("validationResult", validationResult);
        model.put("currentJspPath", currentStep.getJspPath());
        return model;
    }

    private Map<String, String> buildMessageSpecHelp() {
        Map<String, String> help = new LinkedHashMap<>();
        help.put("TransmittingCountry", "Pour un depot en France, la valeur attendue est FR.");
        help.put("ReceivingCountry", "Pour un depot en France, la valeur attendue est FR.");
        help.put("MessageType", "La seule valeur attendue pour une declaration GIR est GIR.");
        help.put("MessageTypeIndic",
                "GIR101 pour de nouvelles donnees, GIR102 pour correction/suppression, GIR103 pour absence de donnees.");
        help.put("MessageRefId", "Identifiant unique du message. Pour la France : FRYYYYFRSIRENX, avec un SIREN ou IDSP declarant.");
        help.put("ReportingPeriod", "Dernier jour de l'exercice declare.");
        help.put("Timestamp", "Date et heure de constitution du message.");
        help.put("Contact", "Contact utile pour l'administration ou le suivi du depot.");
        help.put("Warning", "Instructions ou precautions particulieres.");
        return help;
    }

    private Map<String, String> buildFilingInfoHelp() {
        Map<String, String> help = new LinkedHashMap<>();
        help.put("NameMNE", "Nom du groupe d\u2019entreprises multinationales ou du groupe national d\u2019envergure.");
        help.put("FilingCE Name", "D\u00E9nomination de l\u2019entit\u00E9 d\u00E9clarante.");
        help.put("TIN", "Champ applicatif SIREN / IDSP declarant : il alimente la balise XML TIN, sans creer de balise SIREN autonome.");
        help.put("TIN issuedBy", "Pour une entit\u00E9 fran\u00E7aise, valeur attendue : FR.");
        help.put("TypeOfTIN", "Pour un SIREN ou IDSP fran\u00E7ais, valeur attendue : GIR3001.");
        help.put("ResCountryCode", "Pour une entit\u00E9 d\u00E9clarante fran\u00E7aise, valeur attendue : FR.");
        help.put("Role", "R\u00F4le de l\u2019entit\u00E9 dans la d\u00E9claration GIR.");
        help.put("Period Start/End", "Exercice fiscal couvert par la d\u00E9claration.");
        help.put("CFSofUPE",
                "S\u00E9lectionner le cas applicable de la d\u00E9finition des \u00E9tats financiers consolid\u00E9s de l\u2019UPE au sens de l\u2019article 10.1 des r\u00E8gles GloBE.");
        help.put("FAS",
                "Indiquer le r\u00E9f\u00E9rentiel comptable utilis\u00E9 pour les \u00E9tats financiers consolid\u00E9s de l\u2019UPE, par exemple IFRS, US GAAP, French GAAP, Local GAAP ou un autre r\u00E9f\u00E9rentiel autoris\u00E9.");
        help.put("Accounting Currency", "Devise de pr\u00E9sentation des montants.");
        help.put("DocRefId", "Identifiant unique du bloc documentaire. Pour la France : FRYYYYSIRENFILyyyyMMddHHmmss.");
        return help;
    }

    private List<DocSpecFormModel> buildSummaryDocSpecForms(GlobeReturn draft) {
        List<DocSpecFormModel> models = new ArrayList<>();
        if (draft == null || draft.getSummaries() == null) {
            return models;
        }
        List<ReferenceOption> docTypeIndicOptions = referenceDataService.getDocTypeIndicOptions();
        for (int i = 0; i < draft.getSummaries().size(); i++) {
            Summary summary = draft.getSummaries().get(i);
            String prefix = "summaries[" + i + "].docSpec";
            models.add(docSpecDefaultsService.buildFormModel(
                    DocSpecDefaultsService.SUMMARY,
                    "Summary " + (i + 1),
                    prefix,
                    prefix,
                    summary != null ? summary.getDocSpec() : null,
                    docTypeIndicOptions,
                    draft.getMessageSpec(),
                    draft.getFilingInfo()));
        }
        return models;
    }

    private List<DocSpecFormModel> buildJurisdictionDocSpecForms(GlobeReturn draft) {
        List<DocSpecFormModel> models = new ArrayList<>();
        if (draft == null || draft.getJurisdictionSections() == null) {
            return models;
        }
        List<ReferenceOption> docTypeIndicOptions = referenceDataService.getDocTypeIndicOptions();
        for (int i = 0; i < draft.getJurisdictionSections().size(); i++) {
            JurisdictionSection section = draft.getJurisdictionSections().get(i);
            String prefix = "jurisdictionSections[" + i + "].docSpec";
            models.add(docSpecDefaultsService.buildFormModel(
                    DocSpecDefaultsService.JURISDICTION_SECTION,
                    "JurisdictionSection " + (i + 1),
                    prefix,
                    prefix,
                    section != null ? section.getDocSpec() : null,
                    docTypeIndicOptions,
                    draft.getMessageSpec(),
                    draft.getFilingInfo()));
        }
        return models;
    }

    private List<DocSpecFormModel> buildUtprDocSpecForms(GlobeReturn draft) {
        List<DocSpecFormModel> models = new ArrayList<>();
        if (draft == null || draft.getUtprAttributions() == null) {
            return models;
        }
        List<ReferenceOption> docTypeIndicOptions = referenceDataService.getDocTypeIndicOptions();
        for (int i = 0; i < draft.getUtprAttributions().size(); i++) {
            UTPRAttribution attribution = draft.getUtprAttributions().get(i);
            String prefix = "utprAttributions[" + i + "].docSpec";
            models.add(docSpecDefaultsService.buildFormModel(
                    DocSpecDefaultsService.UTPR_ATTRIBUTION,
                    "UTPRAttribution " + (i + 1),
                    prefix,
                    prefix,
                    attribution != null ? attribution.getDocSpec() : null,
                    docTypeIndicOptions,
                    draft.getMessageSpec(),
                    draft.getFilingInfo()));
        }
        return models;
    }

    private Map<String, String> buildUtprAttributionHelp() {
        Map<String, String> help = new LinkedHashMap<>();
        help.put("RecJurCode", "Juridictions destinataires du bloc 3.4.3.");
        help.put("ResCountryCode", "Juridiction a laquelle la ligne d'attribution se rapporte.");
        help.put("UTPRTopUpTaxCarryForward", "Report entrant.");
        help.put("Employees", "Nombre de salaries, optionnel selon le schema.");
        help.put("TangibleAssetValue", "Valeur des actifs corporels, optionnelle selon le schema.");
        help.put("UTPRPercentage", "Pourcentage d'attribution UTPR.");
        help.put("UTPRTopUpTaxAttributed", "Montant attribue.");
        help.put("AddCashTaxExpense", "Charge d'impot additionnelle.");
        help.put("UTPRTopUpTaxCarriedForward", "Report sortant.");
        return help;
    }

    private ValidationResult validateSummaries(GlobeReturn draft) {
        ValidationResult result = new ValidationResult();
        if (draft == null) {
            result.addBlocking("draft", "draft.missing", "Aucun brouillon de declaration n'est disponible.");
            return result;
        }
        if (draft.getSummaries() == null || draft.getSummaries().isEmpty()) {
            result.addInfo("summaries", "summary.empty", "Aucune synthese n'est encore creee.");
            return result;
        }
        return validationService.validateSummaries(
                draft.getSummaries(),
                draft.getMessageSpec(),
                draft.getFilingInfo());
    }

    private ValidationResult validateJurisdictionSections(GlobeReturn draft) {
        ValidationResult result = new ValidationResult();
        if (draft == null) {
            result.addBlocking("draft", "draft.missing", "Aucun brouillon de declaration n'est disponible.");
            return result;
        }
        return validationService.validateJurisdictionSections(
                draft.getJurisdictionSections(),
                draft.getMessageSpec(),
                draft.getFilingInfo());
    }

    private ValidationResult validateUtprAttributions(GlobeReturn draft) {
        ValidationResult result = new ValidationResult();
        if (draft == null) {
            result.addBlocking("draft", "draft.missing", "Aucun brouillon de declaration n'est disponible.");
            return result;
        }
        return validationService.validateUtprAttributions(
                draft.getUtprAttributions(),
                draft.getMessageSpec(),
                draft.getFilingInfo());
    }
}
