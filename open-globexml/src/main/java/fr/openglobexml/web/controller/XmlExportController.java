package fr.openglobexml.web.controller;

import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.export.GlobeXmlExportService;
import fr.openglobexml.service.export.GlobeXmlValidationService;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import fr.openglobexml.web.util.DraftSessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Dedicated download endpoint for the current session draft XML export.
 */
@WebServlet("/export/xml")
public class XmlExportController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VALIDATION_RESULT_SESSION_KEY = "currentGlobeValidationResult";
    private static final String FLASH_MESSAGE_SESSION_KEY = "currentGlobeFlashMessage";

    private final DraftSessionManager sessionManager;
    private final GlobeReturnValidationService draftValidationService;
    private final GlobeXmlExportService exportService;
    private final GlobeXmlValidationService xmlValidationService;

    public XmlExportController() {
        this.sessionManager = new DraftSessionManager();
        this.draftValidationService = new GlobeReturnValidationService();
        this.exportService = new GlobeXmlExportService();
        this.xmlValidationService = new GlobeXmlValidationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GlobeReturn draft = sessionManager.getDraft(request);
        if (draft == null) {
            setFlashMessage(request, "Aucun brouillon n'est disponible pour l'export XML.");
            redirectToExportStep(request, response);
            return;
        }

        ValidationResult draftValidationResult = draftValidationService.validateDraft(draft);
        if (draftValidationResult.hasErrors()) {
            storeValidationResult(request, draftValidationResult);
            setFlashMessage(request, "Le brouillon contient encore des erreurs bloquantes pour l'export XML.");
            redirectToExportStep(request, response);
            return;
        }

        String xml = exportService.exportToXml(draft);
        ValidationResult xmlValidationResult = xmlValidationService.validateXmlAgainstXsd(xml);
        if (xmlValidationResult.hasErrors()) {
            storeValidationResult(request, xmlValidationResult);
            setFlashMessage(request, "Le XML genere ne passe pas encore la validation XSD.");
            redirectToExportStep(request, response);
            return;
        }

        byte[] xmlBytes = exportService.exportToUtf8Bytes(draft);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/xml; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + buildFileName(draft) + "\"");
        response.setContentLengthLong(xmlBytes.length);
        response.getOutputStream().write(xmlBytes);
    }

    private void storeValidationResult(HttpServletRequest request, ValidationResult validationResult) {
        request.getSession(true).setAttribute(VALIDATION_RESULT_SESSION_KEY, validationResult);
    }

    private void setFlashMessage(HttpServletRequest request, String message) {
        if (message != null && !message.isBlank()) {
            request.getSession(true).setAttribute(FLASH_MESSAGE_SESSION_KEY, message);
        }
    }

    private void redirectToExportStep(HttpServletRequest request, HttpServletResponse response) throws IOException {
        sessionManager.setCurrentStep(request, GlobeWorkflowStep.EXPORT);
        String target = request.getContextPath() + "/app?step=" + GlobeWorkflowStep.EXPORT.getCode();
        response.sendRedirect(response.encodeRedirectURL(target));
    }

    private String buildFileName(GlobeReturn draft) {
        String siren = cleanFilePart(resolveSiren(draft));
        if (siren == null || siren.isBlank()) {
            siren = "SANS_SIREN";
        }

        int year = resolveReportingYear(draft);
        return "GIR_" + siren + "_" + year + ".xml";
    }

    private String resolveSiren(GlobeReturn draft) {
        FilingInfo filingInfo = draft != null ? draft.getFilingInfo() : null;
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        return filingEntity != null ? filingEntity.getTin() : null;
    }

    private int resolveReportingYear(GlobeReturn draft) {
        MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
        if (messageSpec != null && messageSpec.getReportingPeriod() != null) {
            return messageSpec.getReportingPeriod().getYear();
        }
        FilingInfo filingInfo = draft != null ? draft.getFilingInfo() : null;
        if (filingInfo != null && filingInfo.getPeriod() != null && filingInfo.getPeriod().getEndDate() != null) {
            return filingInfo.getPeriod().getEndDate().getYear();
        }
        return LocalDate.now().getYear();
    }

    private String cleanFilePart(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        String normalizedValue = value.trim().toUpperCase(Locale.ROOT);
        for (int i = 0; i < normalizedValue.length(); i++) {
            char character = normalizedValue.charAt(i);
            if (Character.isLetterOrDigit(character)) {
                builder.append(character);
            }
        }
        return builder.toString();
    }
}
