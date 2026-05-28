package fr.openglobexml.web.controller;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.GlobeApplicationService;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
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

    private final GlobeApplicationService applicationService;
    private final GlobeReturnDraftService draftService;
    private final GlobeWorkflowService workflowService;
    private final GlobeReturnValidationService validationService;
    private final DraftSessionManager sessionManager;

    public ApplicationController() {
        this.applicationService = new GlobeApplicationService();
        this.draftService = new GlobeReturnDraftService();
        this.workflowService = new GlobeWorkflowService(draftService);
        this.validationService = new GlobeReturnValidationService();
        this.sessionManager = new DraftSessionManager();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GlobeReturn draft = sessionManager.getOrCreateDraft(request, draftService);
        GlobeWorkflowStep currentStep = resolveRequestedStep(request, draft);

        Map<String, Object> model = applicationService.buildFormModel(draft, currentStep);
        applyFlashValidationResult(request, model);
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

    private void clearFlashValidationResult(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(VALIDATION_RESULT_SESSION_KEY);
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
