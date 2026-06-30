package fr.openglobexml.web.controller;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.crm.CrmAnomalyCatalog;
import fr.openglobexml.service.crm.CrmImportResult;
import fr.openglobexml.service.crm.CrmImportService;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
import fr.openglobexml.service.workflow.GlobeWorkflowService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import fr.openglobexml.web.util.DraftSessionManager;
import fr.openglobexml.web.util.WebSessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Imports and displays a DGFiP CRM XML response in the HTTP session.
 */
@WebServlet("/app/crm")
@MultipartConfig(maxFileSize = CrmViewerController.MAX_FILE_SIZE_BYTES,
        maxRequestSize = CrmViewerController.MAX_FILE_SIZE_BYTES + 1024L * 1024L)
public class CrmViewerController extends HttpServlet {

    static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final long serialVersionUID = 1L;
    private static final String CRM_FILE_PART = "crmFile";
    private static final String CRM_VIEW_PATH = "/WEB-INF/views/crm.jsp";

    private final CrmImportService crmImportService;
    private final CrmAnomalyCatalog anomalyCatalog;
    private final DraftSessionManager sessionManager;
    private final GlobeReturnDraftService draftService;
    private final GlobeWorkflowService workflowService;

    public CrmViewerController() {
        this.crmImportService = new CrmImportService();
        this.anomalyCatalog = new CrmAnomalyCatalog();
        this.draftService = new GlobeReturnDraftService();
        this.sessionManager = new DraftSessionManager();
        this.workflowService = new GlobeWorkflowService(draftService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        addWorkflowNavigationAttributes(request);
        request.setAttribute("crmImportResult", getCurrentImportResult(request));
        request.setAttribute("crmAnomalyCatalog", anomalyCatalog);
        request.getRequestDispatcher(CRM_VIEW_PATH).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CrmImportResult importResult;
        try {
            Part crmPart = request.getPart(CRM_FILE_PART);
            importResult = validateUploadedPart(crmPart);
            if (importResult == null) {
                String fileName = submittedFileName(crmPart);
                try (InputStream inputStream = crmPart.getInputStream()) {
                    importResult = crmImportService.importCrm(inputStream, fileName);
                }
            }
        } catch (IllegalStateException exception) {
            importResult = failure("", "Import CRM refuse : le fichier depasse la limite de 5 Mo.");
        }

        request.getSession(true).setAttribute(WebSessionKeys.CURRENT_CRM_IMPORT_RESULT, importResult);
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/app/crm"));
    }

    private CrmImportResult validateUploadedPart(Part part) {
        if (part == null) {
            return failure("", "Aucun fichier CRM n'a ete transmis.");
        }

        String fileName = submittedFileName(part);
        if (part.getSize() <= 0) {
            return failure(fileName, "Le fichier CRM transmis est vide.");
        }
        if (part.getSize() > MAX_FILE_SIZE_BYTES) {
            return failure(fileName, "Le fichier CRM depasse la limite de 5 Mo.");
        }
        if (!isXml(fileName)) {
            return failure(fileName, "Le fichier CRM doit porter l'extension .xml.");
        }
        return null;
    }

    private CrmImportResult failure(String originalFileName, String message) {
        CrmImportResult result = new CrmImportResult();
        result.setOriginalFileName(originalFileName);
        result.setSuccess(false);
        result.addMessage(message);
        return result;
    }

    private void addWorkflowNavigationAttributes(HttpServletRequest request) {
        GlobeReturn draft = sessionManager.getOrCreateDraft(request, draftService);
        GlobeWorkflowStep currentStep = sessionManager.getCurrentStep(request);
        if (currentStep == null) {
            currentStep = workflowService.getFirstStep();
        }

        Map<GlobeWorkflowStep, Boolean> accessibleSteps = new EnumMap<>(GlobeWorkflowStep.class);
        for (GlobeWorkflowStep step : workflowService.getSteps()) {
            accessibleSteps.put(step, workflowService.canAccessStep(draft, step));
        }

        request.setAttribute("draft", draft);
        request.setAttribute("workflowSteps", workflowService.getSteps());
        request.setAttribute("currentStep", currentStep);
        request.setAttribute("completionPercentage", workflowService.getCompletionPercentage(draft));
        request.setAttribute("accessibleSteps", accessibleSteps);
        request.setAttribute("canGoPrevious", Boolean.FALSE);
        request.setAttribute("canGoNext", Boolean.FALSE);
    }

    private CrmImportResult getCurrentImportResult(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(WebSessionKeys.CURRENT_CRM_IMPORT_RESULT);
        return value instanceof CrmImportResult ? (CrmImportResult) value : null;
    }

    private String submittedFileName(Part part) {
        String fileName = part != null ? part.getSubmittedFileName() : null;
        if (fileName == null) {
            return "";
        }
        int slashIndex = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
        return slashIndex >= 0 ? fileName.substring(slashIndex + 1) : fileName;
    }

    private boolean isXml(String fileName) {
        return fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".xml");
    }
}
