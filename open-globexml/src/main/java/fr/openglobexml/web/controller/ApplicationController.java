package fr.openglobexml.web.controller;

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
import fr.openglobexml.service.GlobeApplicationService;
import fr.openglobexml.service.docspec.DocSpecDefaultsService;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
import fr.openglobexml.service.filing.FilingInfoDefaultsService;
import fr.openglobexml.service.form.BindingResult;
import fr.openglobexml.service.form.FormBindingService;
import fr.openglobexml.service.message.MessageSpecDefaultsService;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import fr.openglobexml.web.util.DraftSessionManager;
import fr.openglobexml.web.util.RequestParamUtils;
import fr.openglobexml.web.util.WebNavigationUtils;
import fr.openglobexml.web.util.WebSessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Controleur central de l'espace applicatif Open GloBeXML.
 */
@WebServlet("/app")
public class ApplicationController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final GlobeApplicationService applicationService;
    private final GlobeReturnDraftService draftService;
    private final GlobeWorkflowService workflowService;
    private final GlobeReturnValidationService validationService;
    private final FormBindingService formBindingService;
    private final MessageSpecDefaultsService messageSpecDefaultsService;
    private final FilingInfoDefaultsService filingInfoDefaultsService;
    private final DocSpecDefaultsService docSpecDefaultsService;
    private final DraftSessionManager sessionManager;

    public ApplicationController() {
        this.applicationService = new GlobeApplicationService();
        this.draftService = new GlobeReturnDraftService();
        this.workflowService = new GlobeWorkflowService(draftService);
        this.validationService = new GlobeReturnValidationService();
        this.formBindingService = new FormBindingService();
        this.messageSpecDefaultsService = new MessageSpecDefaultsService();
        this.filingInfoDefaultsService = new FilingInfoDefaultsService();
        this.docSpecDefaultsService = new DocSpecDefaultsService();
        this.sessionManager = new DraftSessionManager();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GlobeReturn draft = sessionManager.getOrCreateDraft(request, draftService);
        GlobeWorkflowStep currentStep = resolveRequestedStep(request, draft);

        Map<String, Object> model = applicationService.buildFormModel(draft, currentStep);
        if (currentStep == GlobeWorkflowStep.MESSAGE_SPEC || currentStep == GlobeWorkflowStep.FILING_INFO) {
            sessionManager.setDraft(request, draft);
        }
        applyFlashValidationResult(request, model);
        applyFlashMessage(request, model);
        setRequestAttributes(request, model);
        addNavigationAttributes(request, draft, currentStep);

        request.getRequestDispatcher(WebNavigationUtils.APP_JSP_PATH).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        GlobeReturn draft = sessionManager.getOrCreateDraft(request, draftService);
        GlobeWorkflowStep currentStep = resolveStepFromRequest(request);
        GlobeWorkflowStep targetStep = currentStep;
        String action = RequestParamUtils.getAction(request);
        clearFlashValidationResult(request);
        clearFlashMessage(request);

        if (RequestParamUtils.isAction(request, "new-draft")) {
            draft = applicationService.createNewDraft();
            sessionManager.setDraft(request, draft);
            targetStep = workflowService.getFirstStep();
        } else if (RequestParamUtils.isAction(request, "reset-draft")) {
            draftService.resetDraft(draft);
            sessionManager.setDraft(request, draft);
            targetStep = workflowService.getFirstStep();
        } else if (RequestParamUtils.isAction(request, "go-step")) {
            targetStep = ensureAccessibleStep(draft, currentStep);
        } else if (RequestParamUtils.isAction(request, "validate")) {
            ValidationResult validationResult = validationService.validateDraft(draft);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
            targetStep = ensureAccessibleStep(draft, currentStep);
        } else if (RequestParamUtils.isAction(request, "apply-message-ref-suggestion")) {
            MessageSpec messageSpec = ensureMessageSpec(draft);
            boolean canSuggest = messageSpecDefaultsService.canSuggestFrenchMessageRefId(
                    messageSpec,
                    draft != null ? draft.getFilingInfo() : null);
            if (canSuggest) {
                messageSpecDefaultsService.applySuggestedFrenchMessageRefId(
                        messageSpec,
                        draft != null ? draft.getFilingInfo() : null);
                sessionManager.setDraft(request, draft);
                setFlashMessage(request, "La r\u00E9f\u00E9rence MessageRefId sugg\u00E9r\u00E9e a \u00E9t\u00E9 appliqu\u00E9e.");
            } else {
                setFlashMessage(request,
                        "Impossible de g\u00E9n\u00E9rer MessageRefId : renseignez d\u2019abord ReportingPeriod et le SIREN / IDSP de l\u2019entit\u00E9 d\u00E9clarante.");
            }
            targetStep = GlobeWorkflowStep.MESSAGE_SPEC;
        } else if (RequestParamUtils.isAction(request, "apply-filing-france-defaults")) {
            FilingInfo filingInfo = ensureFilingInfo(draft);
            filingInfoDefaultsService.applyFrenchFilingDefaults(filingInfo);
            sessionManager.setDraft(request, draft);
            setFlashMessage(request, "Les valeurs France du bloc FilingInfo ont \u00E9t\u00E9 appliqu\u00E9es.");
            targetStep = GlobeWorkflowStep.FILING_INFO;
        } else if (isDocRefSuggestionAction(action)) {
            BindingResult bindingResult = formBindingService.bindStep(request, draft, currentStep);
            boolean applied = applyDocRefSuggestion(draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validateCurrentStep(draft, currentStep);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);

            if (applied) {
                setFlashMessage(request, "La r\u00E9f\u00E9rence DocRefId sugg\u00E9r\u00E9e a \u00E9t\u00E9 appliqu\u00E9e.");
            } else {
                setFlashMessage(request,
                        "Impossible de g\u00E9n\u00E9rer DocRefId : renseignez d\u2019abord la p\u00E9riode et le SIREN / IDSP de l\u2019entit\u00E9 d\u00E9clarante.");
            }
            targetStep = resolveDocRefSuggestionStep(action, currentStep);
        } else if (isGeneralSectionListAction(action)) {
            BindingResult bindingResult = formBindingService.applyGeneralSectionListAction(request, draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validationService.validateGeneralSection(
                    draft != null ? draft.getGeneralSection() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
            setFlashMessage(request, "La structure du bloc GeneralSection a ete mise a jour.");

            targetStep = GlobeWorkflowStep.GENERAL_SECTION;
        } else if (isSummaryListAction(action)) {
            BindingResult bindingResult =
                    formBindingService.applySummaryListAction(request, draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validationService.validateSummaries(
                    draft != null ? draft.getSummaries() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
            setFlashMessage(request, "La structure du bloc Summary a ete mise a jour.");

            targetStep = GlobeWorkflowStep.SUMMARY;
        } else if (isJurisdictionSectionListAction(action)) {
            BindingResult bindingResult =
                    formBindingService.applyJurisdictionSectionListAction(request, draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validationService.validateJurisdictionSections(
                    draft != null ? draft.getJurisdictionSections() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
            setFlashMessage(request, "La structure du bloc JurisdictionSection a ete mise a jour.");

            targetStep = GlobeWorkflowStep.JURISDICTION_SECTION;
        } else if (isUtprAttributionListAction(action)) {
            BindingResult bindingResult =
                    formBindingService.applyUtprAttributionListAction(request, draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validationService.validateUtprAttributions(
                    draft != null ? draft.getUtprAttributions() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
            setFlashMessage(request, "La structure du bloc UTPRAttribution a ete mise a jour.");

            targetStep = GlobeWorkflowStep.UTPR_ATTRIBUTION;
        } else if (RequestParamUtils.isAction(request, "save-step")) {
            BindingResult bindingResult = formBindingService.bindStep(request, draft, currentStep);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validateCurrentStep(draft, currentStep);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
            setFlashMessage(request, "Les donn\u00E9es du bloc ont \u00E9t\u00E9 enregistr\u00E9es dans le brouillon.");

            targetStep = ensureAccessibleStep(draft, currentStep);
        } else if (RequestParamUtils.isAction(request, "next")) {
            GlobeWorkflowStep nextStep = workflowService.getNextStep(currentStep);
            targetStep = workflowService.canAccessStep(draft, nextStep) ? nextStep : currentStep;
        } else if (RequestParamUtils.isAction(request, "previous")) {
            GlobeWorkflowStep previousStep = workflowService.getPreviousStep(currentStep);
            targetStep = workflowService.canAccessStep(draft, previousStep) ? previousStep : findFirstAccessibleStep(draft);
        } else if (action == null) {
            targetStep = ensureAccessibleStep(draft, currentStep);
        }

        targetStep = ensureAccessibleStep(draft, targetStep);
        sessionManager.setCurrentStep(request, targetStep);
        response.sendRedirect(response.encodeRedirectURL(WebNavigationUtils.redirectToStep(request, targetStep)));
    }

    private GlobeWorkflowStep resolveRequestedStep(HttpServletRequest request, GlobeReturn draft) {
        String rawStepCode = RequestParamUtils.getString(request, WebNavigationUtils.STEP_PARAMETER);
        GlobeWorkflowStep requestedStep = rawStepCode != null
                ? applicationService.resolveStep(WebNavigationUtils.safeStepCode(rawStepCode))
                : sessionManager.getCurrentStep(request);

        GlobeWorkflowStep currentStep = ensureAccessibleStep(draft, requestedStep);
        sessionManager.setCurrentStep(request, currentStep);
        return currentStep;
    }

    private GlobeWorkflowStep resolveStepFromRequest(HttpServletRequest request) {
        String stepCode = RequestParamUtils.getStringOrDefault(
                request,
                WebNavigationUtils.STEP_PARAMETER,
                WebNavigationUtils.defaultStepCode());
        return applicationService.resolveStep(WebNavigationUtils.safeStepCode(stepCode));
    }

    private GlobeWorkflowStep ensureAccessibleStep(GlobeReturn draft, GlobeWorkflowStep requestedStep) {
        GlobeWorkflowStep step = requestedStep != null ? requestedStep : workflowService.getFirstStep();
        if (workflowService.canAccessStep(draft, step)) {
            return step;
        }
        return findFirstAccessibleStep(draft);
    }

    private GlobeWorkflowStep findFirstAccessibleStep(GlobeReturn draft) {
        for (GlobeWorkflowStep step : workflowService.getSteps()) {
            if (workflowService.canAccessStep(draft, step)) {
                return step;
            }
        }
        return workflowService.getFirstStep();
    }

    private ValidationResult validateCurrentStep(GlobeReturn draft, GlobeWorkflowStep step) {
        if (step == null) {
            return validationService.validateDraft(draft);
        }

        return switch (step) {
            case MESSAGE_SPEC -> validationService.validateMessageSpec(draft != null ? draft.getMessageSpec() : null);
            case FILING_INFO -> validationService.validateFilingInfo(
                    draft != null ? draft.getFilingInfo() : null,
                    draft != null ? draft.getMessageSpec() : null);
            case GENERAL_SECTION -> validationService.validateGeneralSection(
                    draft != null ? draft.getGeneralSection() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            case SUMMARY -> validationService.validateSummaries(
                    draft != null ? draft.getSummaries() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            case JURISDICTION_SECTION -> validationService.validateJurisdictionSections(
                    draft != null ? draft.getJurisdictionSections() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            case UTPR_ATTRIBUTION -> validationService.validateUtprAttributions(
                    draft != null ? draft.getUtprAttributions() : null,
                    draft != null ? draft.getMessageSpec() : null,
                    draft != null ? draft.getFilingInfo() : null);
            case REVIEW, EXPORT -> validationService.validateDraft(draft);
            default -> validationService.validateDraft(draft);
        };
    }

    private MessageSpec ensureMessageSpec(GlobeReturn draft) {
        if (draft.getMessageSpec() == null) {
            draft.setMessageSpec(new MessageSpec());
        }
        return draft.getMessageSpec();
    }

    private FilingInfo ensureFilingInfo(GlobeReturn draft) {
        if (draft.getFilingInfo() == null) {
            draft.setFilingInfo(new FilingInfo());
        }
        FilingInfo filingInfo = draft.getFilingInfo();
        if (filingInfo.getFilingEntity() == null) {
            filingInfo.setFilingEntity(new FilingEntity());
        }
        if (filingInfo.getAccountingInfo() == null) {
            filingInfo.setAccountingInfo(new AccountingInfo());
        }
        if (filingInfo.getPeriod() == null) {
            filingInfo.setPeriod(new ReportingPeriod());
        }
        if (filingInfo.getDocSpec() == null) {
            filingInfo.setDocSpec(new DocSpec());
        }
        return filingInfo;
    }

    private GeneralSection ensureGeneralSection(GlobeReturn draft) {
        if (draft.getGeneralSection() == null) {
            draft.setGeneralSection(new GeneralSection());
        }
        GeneralSection generalSection = draft.getGeneralSection();
        if (generalSection.getDocSpec() == null) {
            generalSection.setDocSpec(new DocSpec());
        }
        return generalSection;
    }

    private boolean isDocRefSuggestionAction(String action) {
        return "apply-filing-doc-ref-suggestion".equals(action)
                || (action != null && action.startsWith("apply-doc-ref-suggestion:"));
    }

    private boolean applyDocRefSuggestion(GlobeReturn draft, String action) {
        if (draft == null) {
            return false;
        }
        String blockCode = resolveDocRefSuggestionBlockCode(action);
        DocSpec docSpec = resolveDocSpecForSuggestion(draft, action);
        if (blockCode == null || docSpec == null) {
            return false;
        }

        String suggestion = docSpecDefaultsService.buildSuggestedDocRefId(
                draft.getMessageSpec(),
                draft.getFilingInfo(),
                blockCode);
        if (suggestion == null) {
            return false;
        }
        docSpecDefaultsService.applyDefaultDocTypeIndic(docSpec);
        docSpec.setDocRefId(suggestion);
        return true;
    }

    private DocSpec resolveDocSpecForSuggestion(GlobeReturn draft, String action) {
        String block = getDocRefSuggestionBlock(action);
        int index = getDocRefSuggestionIndex(action);
        return switch (block != null ? block : "") {
            case "filing-info" -> ensureFilingInfo(draft).getDocSpec();
            case "general-section" -> ensureGeneralSection(draft).getDocSpec();
            case "summary" -> ensureSummaryDocSpec(draft, index);
            case "jurisdiction-section" -> ensureJurisdictionDocSpec(draft, index);
            case "utpr-attribution" -> ensureUtprDocSpec(draft, index);
            default -> null;
        };
    }

    private String resolveDocRefSuggestionBlockCode(String action) {
        String block = getDocRefSuggestionBlock(action);
        return switch (block != null ? block : "") {
            case "filing-info" -> DocSpecDefaultsService.FILING_INFO;
            case "general-section" -> DocSpecDefaultsService.GENERAL_SECTION;
            case "summary" -> DocSpecDefaultsService.SUMMARY;
            case "jurisdiction-section" -> DocSpecDefaultsService.JURISDICTION_SECTION;
            case "utpr-attribution" -> DocSpecDefaultsService.UTPR_ATTRIBUTION;
            default -> null;
        };
    }

    private GlobeWorkflowStep resolveDocRefSuggestionStep(String action, GlobeWorkflowStep fallbackStep) {
        String block = getDocRefSuggestionBlock(action);
        return switch (block != null ? block : "") {
            case "filing-info" -> GlobeWorkflowStep.FILING_INFO;
            case "general-section" -> GlobeWorkflowStep.GENERAL_SECTION;
            case "summary" -> GlobeWorkflowStep.SUMMARY;
            case "jurisdiction-section" -> GlobeWorkflowStep.JURISDICTION_SECTION;
            case "utpr-attribution" -> GlobeWorkflowStep.UTPR_ATTRIBUTION;
            default -> fallbackStep;
        };
    }

    private String getDocRefSuggestionBlock(String action) {
        if ("apply-filing-doc-ref-suggestion".equals(action)) {
            return "filing-info";
        }
        if (action == null || !action.startsWith("apply-doc-ref-suggestion:")) {
            return null;
        }
        String[] parts = action.split(":");
        return parts.length >= 2 ? parts[1] : null;
    }

    private int getDocRefSuggestionIndex(String action) {
        if (action == null || !action.startsWith("apply-doc-ref-suggestion:")) {
            return -1;
        }
        String[] parts = action.split(":");
        if (parts.length < 3) {
            return -1;
        }
        try {
            return Integer.parseInt(parts[2]);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private DocSpec ensureSummaryDocSpec(GlobeReturn draft, int index) {
        Summary summary = getAt(draft.getSummaries(), index);
        if (summary == null) {
            return null;
        }
        if (summary.getDocSpec() == null) {
            summary.setDocSpec(new DocSpec());
        }
        return summary.getDocSpec();
    }

    private DocSpec ensureJurisdictionDocSpec(GlobeReturn draft, int index) {
        JurisdictionSection section = getAt(draft.getJurisdictionSections(), index);
        if (section == null) {
            return null;
        }
        if (section.getDocSpec() == null) {
            section.setDocSpec(new DocSpec());
        }
        return section.getDocSpec();
    }

    private DocSpec ensureUtprDocSpec(GlobeReturn draft, int index) {
        UTPRAttribution attribution = getAt(draft.getUtprAttributions(), index);
        if (attribution == null) {
            return null;
        }
        if (attribution.getDocSpec() == null) {
            attribution.setDocSpec(new DocSpec());
        }
        return attribution.getDocSpec();
    }

    private <T> T getAt(List<T> values, int index) {
        if (values == null || index < 0 || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    private boolean isGeneralSectionListAction(String action) {
        if (action == null || action.isBlank()) {
            return false;
        }
        String actionName = action;
        int separatorIndex = action.indexOf(':');
        if (separatorIndex >= 0) {
            actionName = action.substring(0, separatorIndex);
        }
        return switch (actionName) {
            case "add-upe",
                    "remove-upe",
                    "add-ce",
                    "remove-ce",
                    "add-ownership",
                    "remove-ownership",
                    "add-ownership-change",
                    "remove-ownership-change",
                    "add-pre-ownership",
                    "remove-pre-ownership",
                    "add-excluded-entity",
                    "remove-excluded-entity" -> true;
            default -> false;
        };
    }

    private boolean isJurisdictionSectionListAction(String action) {
        if (action == null || action.isBlank()) {
            return false;
        }
        String actionName = action;
        int separatorIndex = action.indexOf(':');
        if (separatorIndex >= 0) {
            actionName = action.substring(0, separatorIndex);
        }
        return switch (actionName) {
            case "add-jurisdiction-section",
                    "remove-jurisdiction-section",
                    "add-jurisdiction-taxing-right",
                    "remove-jurisdiction-taxing-right",
                    "add-jurisdiction-subgroup",
                    "remove-jurisdiction-subgroup",
                    "add-etr",
                    "remove-etr",
                    "add-low-tax-ce",
                    "remove-low-tax-ce",
                    "add-iir-allocation",
                    "remove-iir-allocation",
                    "add-parent-entity-allocation",
                    "remove-parent-entity-allocation" -> true;
            default -> false;
        };
    }

    private boolean isSummaryListAction(String action) {
        if (action == null || action.isBlank()) {
            return false;
        }
        String actionName = action;
        int separatorIndex = action.indexOf(':');
        if (separatorIndex >= 0) {
            actionName = action.substring(0, separatorIndex);
        }
        return switch (actionName) {
            case "add-summary",
                    "remove-summary",
                    "add-summary-taxing-right",
                    "remove-summary-taxing-right",
                    "add-summary-additional-data-point",
                    "remove-summary-additional-data-point" -> true;
            default -> false;
        };
    }

    private boolean isUtprAttributionListAction(String action) {
        if (action == null || action.isBlank()) {
            return false;
        }
        String actionName = action;
        int separatorIndex = action.indexOf(':');
        if (separatorIndex >= 0) {
            actionName = action.substring(0, separatorIndex);
        }
        return switch (actionName) {
            case "add-utpr-attribution",
                    "remove-utpr-attribution",
                    "add-utpr-attribution-line",
                    "remove-utpr-attribution-line",
                    "add-utpr-additional-data-point",
                    "remove-utpr-additional-data-point" -> true;
            default -> false;
        };
    }

    private void addBindingMessages(ValidationResult validationResult, BindingResult bindingResult) {
        if (validationResult == null || bindingResult == null || !bindingResult.hasMessages()) {
            return;
        }
        for (String message : bindingResult.getMessages()) {
            validationResult.addInfo("binding", "binding.message", message);
        }
    }

    private void applyFlashValidationResult(HttpServletRequest request, Map<String, Object> model) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object validationResult = session.getAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT);
        if (validationResult instanceof ValidationResult) {
            model.put("validationResult", validationResult);
            session.removeAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT);
        }
    }

    private void applyFlashMessage(HttpServletRequest request, Map<String, Object> model) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object flashMessage = session.getAttribute(WebSessionKeys.CURRENT_GLOBE_FLASH_MESSAGE);
        if (flashMessage instanceof String message && !message.isBlank()) {
            model.put("flashMessage", message);
        }
        session.removeAttribute(WebSessionKeys.CURRENT_GLOBE_FLASH_MESSAGE);
    }

    private void setFlashMessage(HttpServletRequest request, String message) {
        if (message != null && !message.isBlank()) {
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_FLASH_MESSAGE, message);
        }
    }

    private void clearFlashValidationResult(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT);
        }
    }

    private void clearFlashMessage(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(WebSessionKeys.CURRENT_GLOBE_FLASH_MESSAGE);
        }
    }

    private void setRequestAttributes(HttpServletRequest request, Map<String, Object> model) {
        for (Map.Entry<String, Object> entry : model.entrySet()) {
            request.setAttribute(entry.getKey(), entry.getValue());
        }
    }

    private void addNavigationAttributes(
            HttpServletRequest request,
            GlobeReturn draft,
            GlobeWorkflowStep currentStep) {
        Map<GlobeWorkflowStep, Boolean> accessibleSteps = new EnumMap<>(GlobeWorkflowStep.class);
        for (GlobeWorkflowStep step : workflowService.getSteps()) {
            accessibleSteps.put(step, workflowService.canAccessStep(draft, step));
        }

        GlobeWorkflowStep previousStep = workflowService.getPreviousStep(currentStep);
        GlobeWorkflowStep nextStep = workflowService.getNextStep(currentStep);

        request.setAttribute("accessibleSteps", accessibleSteps);
        request.setAttribute("previousStep", previousStep);
        request.setAttribute("nextStep", nextStep);
        request.setAttribute("canGoPrevious",
                previousStep != currentStep && workflowService.canAccessStep(draft, previousStep));
        request.setAttribute("canGoNext",
                nextStep != currentStep && workflowService.canAccessStep(draft, nextStep));
    }
}
