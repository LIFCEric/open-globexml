package fr.openglobexml.web.util;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.draft.DraftSessionKeys;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Centralise l'acces au brouillon applicatif conserve en session HTTP.
 */
public class DraftSessionManager {

    private static final String CURRENT_DRAFT_KEY = DraftSessionKeys.CURRENT_DRAFT;
    private static final String CURRENT_STEP_KEY = DraftSessionKeys.CURRENT_STEP;

    public GlobeReturn getDraft(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(CURRENT_DRAFT_KEY);
        return value instanceof GlobeReturn ? (GlobeReturn) value : null;
    }

    public GlobeReturn getOrCreateDraft(HttpServletRequest request, GlobeReturnDraftService draftService) {
        GlobeReturn draft = getDraft(request);
        if (draft == null) {
            draft = draftService.createNewDraft();
            setDraft(request, draft);
            return draft;
        }

        draft = draftService.ensureDraft(draft);
        setDraft(request, draft);
        return draft;
    }

    public void setDraft(HttpServletRequest request, GlobeReturn draft) {
        request.getSession(true).setAttribute(CURRENT_DRAFT_KEY, draft);
    }

    public void clearDraft(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(CURRENT_DRAFT_KEY);
            session.removeAttribute(CURRENT_STEP_KEY);
        }
    }

    public GlobeWorkflowStep getCurrentStep(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(CURRENT_STEP_KEY);
        return value instanceof GlobeWorkflowStep ? (GlobeWorkflowStep) value : null;
    }

    public void setCurrentStep(HttpServletRequest request, GlobeWorkflowStep step) {
        request.getSession(true).setAttribute(CURRENT_STEP_KEY, step);
    }
}
