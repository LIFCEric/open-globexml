package fr.openglobexml.web.controller;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.service.GlobeApplicationService;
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
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Controleur central de l'espace applicatif Open GloBeXML.
 */
@WebServlet("/app")
public class ApplicationController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VALIDATION_RESULT_SESSION_KEY = "currentGlobeValidationResult";
    private static final String FLASH_MESSAGE_SESSION_KEY = "currentGlobeFlashMessage";

    private final GlobeApplicationService applicationService;
    private final GlobeReturnDraftService draftService;
    private final GlobeWorkflowService workflowService;
    private final GlobeReturnValidationService validationService;
    private final FormBindingService formBindingService;
    private final MessageSpecDefaultsService messageSpecDefaultsService;
    private final FilingInfoDefaultsService filingInfoDefaultsService;
    private final DraftSessionManager sessionManager;

    public ApplicationController() {
        this.applicationService = new GlobeApplicationService();
        this.draftService = new GlobeReturnDraftService();
        this.workflowService = new GlobeWorkflowService(draftService);
        this.validationService = new GlobeReturnValidationService();
        this.formBindingService = new FormBindingService();
        this.messageSpecDefaultsService = new MessageSpecDefaultsService();
        this.filingInfoDefaultsService = new FilingInfoDefaultsService();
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
            request.getSession(true).setAttribute(VALIDATION_RESULT_SESSION_KEY, validationResult);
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
                        "Impossible de g\u00E9n\u00E9rer MessageRefId : renseignez d\u2019abord ReportingPeriod et le SIREN de l\u2019entit\u00E9 d\u00E9clarante.");
            }
            targetStep = GlobeWorkflowStep.MESSAGE_SPEC;
        } else if (RequestParamUtils.isAction(request, "apply-filing-france-defaults")) {
            FilingInfo filingInfo = ensureFilingInfo(draft);
            filingInfoDefaultsService.applyFrenchFilingDefaults(filingInfo);
            sessionManager.setDraft(request, draft);
            setFlashMessage(request, "Les valeurs France du bloc FilingInfo ont \u00E9t\u00E9 appliqu\u00E9es.");
            targetStep = GlobeWorkflowStep.FILING_INFO;
        } else if (RequestParamUtils.isAction(request, "apply-filing-doc-ref-suggestion")) {
            FilingInfo filingInfo = ensureFilingInfo(draft);
            String suggestion = filingInfoDefaultsService.buildSuggestedFilingDocRefId(
                    draft != null ? draft.getMessageSpec() : null,
                    filingInfo);
            if (suggestion != null) {
                filingInfo.getDocSpec().setDocRefId(suggestion);
                sessionManager.setDraft(request, draft);
                setFlashMessage(request, "La r\u00E9f\u00E9rence DocRefId sugg\u00E9r\u00E9e a \u00E9t\u00E9 appliqu\u00E9e.");
            } else {
                setFlashMessage(request,
                        "Impossible de g\u00E9n\u00E9rer DocRefId : renseignez d\u2019abord la p\u00E9riode et le SIREN de l\u2019entit\u00E9 d\u00E9clarante.");
            }
            targetStep = GlobeWorkflowStep.FILING_INFO;
        } else if (isGeneralSectionListAction(action)) {
            BindingResult bindingResult = formBindingService.applyGeneralSectionListAction(request, draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validationService.validateGeneralSection(
                    draft != null ? draft.getGeneralSection() : null);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(VALIDATION_RESULT_SESSION_KEY, validationResult);
            setFlashMessage(request, "La structure du bloc GeneralSection a ete mise a jour.");

            targetStep = GlobeWorkflowStep.GENERAL_SECTION;
        } else if (isJurisdictionSectionListAction(action)) {
            BindingResult bindingResult =
                    formBindingService.applyJurisdictionSectionListAction(request, draft, action);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validationService.validateJurisdictionSections(
                    draft != null ? draft.getJurisdictionSections() : null);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(VALIDATION_RESULT_SESSION_KEY, validationResult);
            setFlashMessage(request, "La structure du bloc JurisdictionSection a ete mise a jour.");

            targetStep = GlobeWorkflowStep.JURISDICTION_SECTION;
        } else if (RequestParamUtils.isAction(request, "save-step")) {
            BindingResult bindingResult = formBindingService.bindStep(request, draft, currentStep);
            sessionManager.setDraft(request, draft);

            ValidationResult validationResult = validateCurrentStep(draft, currentStep);
            addBindingMessages(validationResult, bindingResult);
            request.getSession(true).setAttribute(VALIDATION_RESULT_SESSION_KEY, validationResult);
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
                    draft != null ? draft.getGeneralSection() : null);
            case JURISDICTION_SECTION -> validationService.validateJurisdictionSections(
                    draft != null ? draft.getJurisdictionSections() : null);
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
        Object validationResult = session.getAttribute(VALIDATION_RESULT_SESSION_KEY);
        if (validationResult instanceof ValidationResult) {
            model.put("validationResult", validationResult);
            session.removeAttribute(VALIDATION_RESULT_SESSION_KEY);
        }
    }

    private void applyFlashMessage(HttpServletRequest request, Map<String, Object> model) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object flashMessage = session.getAttribute(FLASH_MESSAGE_SESSION_KEY);
        if (flashMessage instanceof String message && !message.isBlank()) {
            model.put("flashMessage", message);
        }
        session.removeAttribute(FLASH_MESSAGE_SESSION_KEY);
    }

    private void setFlashMessage(HttpServletRequest request, String message) {
        if (message != null && !message.isBlank()) {
            request.getSession(true).setAttribute(FLASH_MESSAGE_SESSION_KEY, message);
        }
    }

    private void clearFlashValidationResult(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(VALIDATION_RESULT_SESSION_KEY);
        }
    }

    private void clearFlashMessage(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(FLASH_MESSAGE_SESSION_KEY);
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
