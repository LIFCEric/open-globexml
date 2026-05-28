package fr.openglobexml.service.form;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.service.reference.ReferenceDataService;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Prepare les modeles de donnees transmis aux futures JSP.
 */
public class FormModelService {

    private final GlobeWorkflowService workflowService;
    private final GlobeReturnValidationService validationService;
    private final ReferenceDataService referenceDataService;

    public FormModelService() {
        this(new GlobeWorkflowService(), new GlobeReturnValidationService(), new ReferenceDataService());
    }

    public FormModelService(
            GlobeWorkflowService workflowService,
            GlobeReturnValidationService validationService,
            ReferenceDataService referenceDataService) {
        this.workflowService = workflowService;
        this.validationService = validationService;
        this.referenceDataService = referenceDataService;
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
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.MESSAGE_SPEC,
                validationService.validateMessageSpec(draft != null ? draft.getMessageSpec() : null));
        model.put("messageSpec", draft != null ? draft.getMessageSpec() : null);
        model.put("messageTypeIndicOptions", referenceDataService.getMessageTypeIndicOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        return model;
    }

    public Map<String, Object> buildFilingInfoModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.FILING_INFO,
                validationService.validateFilingInfo(draft != null ? draft.getFilingInfo() : null));
        model.put("filingInfo", draft != null ? draft.getFilingInfo() : null);
        model.put("docTypeIndicOptions", referenceDataService.getDocTypeIndicOptions());
        model.put("filingEntityRoleOptions", referenceDataService.getFilingEntityRoleOptions());
        model.put("tinTypeOptions", referenceDataService.getTinTypeOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        model.put("commonCurrencyCodes", referenceDataService.getCommonCurrencyCodes());
        return model;
    }

    public Map<String, Object> buildGeneralSectionModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.GENERAL_SECTION,
                validationService.validateGeneralSection(draft != null ? draft.getGeneralSection() : null));
        model.put("generalSection", draft != null ? draft.getGeneralSection() : null);
        model.put("docTypeIndicOptions", referenceDataService.getDocTypeIndicOptions());
        model.put("rulesOptions", referenceDataService.getRulesOptions());
        model.put("globeStatusOptions", referenceDataService.getGlobeStatusOptions());
        model.put("ownershipTypeOptions", referenceDataService.getOwnershipTypeOptions());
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
        model.put("safeHarbourOptions", referenceDataService.getSafeHarbourOptions());
        model.put("etrRangeOptions", referenceDataService.getEtrRangeOptions());
        model.put("topUpTaxRangeOptions", referenceDataService.getTopUpTaxRangeOptions());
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
        model.put("safeHarbourOptions", referenceDataService.getSafeHarbourOptions());
        model.put("etrRangeOptions", referenceDataService.getEtrRangeOptions());
        model.put("topUpTaxRangeOptions", referenceDataService.getTopUpTaxRangeOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
        model.put("commonCurrencyCodes", referenceDataService.getCommonCurrencyCodes());
        return model;
    }

    public Map<String, Object> buildUtprAttributionModel(GlobeReturn draft) {
        Map<String, Object> model = buildBaseModel(
                draft,
                GlobeWorkflowStep.UTPR_ATTRIBUTION,
                validateUtprAttributions(draft));
        model.put("utprAttributions", draft != null ? draft.getUtprAttributions() : null);
        model.put("docTypeIndicOptions", referenceDataService.getDocTypeIndicOptions());
        model.put("commonCountryCodes", referenceDataService.getCommonCountryCodes());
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
        for (Summary summary : draft.getSummaries()) {
            result.addAll(validationService.validateSummary(summary));
        }
        return result;
    }

    private ValidationResult validateJurisdictionSections(GlobeReturn draft) {
        ValidationResult result = new ValidationResult();
        if (draft == null) {
            result.addBlocking("draft", "draft.missing", "Aucun brouillon de declaration n'est disponible.");
            return result;
        }
        if (draft.getJurisdictionSections() == null || draft.getJurisdictionSections().isEmpty()) {
            result.addInfo("jurisdictionSections", "jurisdictionSection.empty",
                    "Aucune section juridiction n'est encore creee.");
            return result;
        }
        for (JurisdictionSection section : draft.getJurisdictionSections()) {
            result.addAll(validationService.validateJurisdictionSection(section));
        }
        return result;
    }

    private ValidationResult validateUtprAttributions(GlobeReturn draft) {
        ValidationResult result = new ValidationResult();
        if (draft == null) {
            result.addBlocking("draft", "draft.missing", "Aucun brouillon de declaration n'est disponible.");
            return result;
        }
        if (draft.getUtprAttributions() == null || draft.getUtprAttributions().isEmpty()) {
            result.addInfo("utprAttributions", "utprAttribution.empty",
                    "Aucun bloc UTPR n'est encore cree.");
            return result;
        }
        for (UTPRAttribution attribution : draft.getUtprAttributions()) {
            result.addAll(validationService.validateUtprAttribution(attribution));
        }
        return result;
    }
}
