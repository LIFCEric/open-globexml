package fr.openglobexml.web.controller;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
import fr.openglobexml.service.importing.GlobeXmlImportApplicationService;
import fr.openglobexml.service.importing.GlobeXmlImportResult;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import fr.openglobexml.web.util.DraftSessionManager;
import fr.openglobexml.web.util.WebNavigationUtils;
import fr.openglobexml.web.util.WebSessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

/**
 * Imports an existing GIR XML file into the current HTTP session draft.
 */
@WebServlet("/import/xml")
@MultipartConfig(maxFileSize = XmlImportController.MAX_FILE_SIZE_BYTES,
        maxRequestSize = XmlImportController.MAX_FILE_SIZE_BYTES + 1024L * 1024L)
public class XmlImportController extends HttpServlet {

    static final long MAX_FILE_SIZE_BYTES = 20L * 1024L * 1024L;
    private static final long serialVersionUID = 1L;
    private static final String XML_FILE_PART = "xmlFile";

    private final DraftSessionManager sessionManager;
    private final GlobeReturnDraftService draftService;
    private final GlobeWorkflowService workflowService;
    private final GlobeXmlImportApplicationService importApplicationService;

    public XmlImportController() {
        this.draftService = new GlobeReturnDraftService();
        this.sessionManager = new DraftSessionManager();
        this.workflowService = new GlobeWorkflowService(draftService);
        this.importApplicationService = new GlobeXmlImportApplicationService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GlobeXmlImportResult importResult;
        try {
            Part xmlPart = request.getPart(XML_FILE_PART);
            ValidationResult uploadValidation = validateUploadedPart(xmlPart);
            if (uploadValidation.hasErrors()) {
                storeValidationResult(request, uploadValidation);
                setFlashMessage(request, "Import XML refuse : choisissez un fichier XML valide non vide.");
                redirectToStep(request, response, GlobeWorkflowStep.WELCOME);
                return;
            }

            String fileName = submittedFileName(xmlPart);
            String xml = readXml(xmlPart, isGzip(fileName));
            if (xml == null || xml.isBlank()) {
                ValidationResult emptyValidation = new ValidationResult();
                emptyValidation.addBlocking("xml", "xml.empty", "Le fichier XML importe est vide.");
                storeValidationResult(request, emptyValidation);
                setFlashMessage(request, "Import XML refuse : le fichier est vide.");
                redirectToStep(request, response, GlobeWorkflowStep.WELCOME);
                return;
            }

            importResult = importApplicationService.importXml(xml);
        } catch (IllegalStateException exception) {
            ValidationResult validationResult = new ValidationResult();
            validationResult.addBlocking("xmlFile", "xml.upload.tooLarge",
                    "Le fichier XML depasse la limite de 20 Mo.");
            storeValidationResult(request, validationResult);
            setFlashMessage(request, "Import XML refuse : le fichier depasse la limite autorisee.");
            redirectToStep(request, response, GlobeWorkflowStep.WELCOME);
            return;
        } catch (IllegalArgumentException exception) {
            ValidationResult validationResult = new ValidationResult();
            validationResult.addBlocking("xmlFile", "xml.upload.invalid", exception.getMessage());
            storeValidationResult(request, validationResult);
            setFlashMessage(request, "Import XML refuse : le fichier ne peut pas etre lu.");
            redirectToStep(request, response, GlobeWorkflowStep.WELCOME);
            return;
        }

        if (!importResult.isImported()) {
            storeValidationResult(request, importResult.getXsdValidationResult());
            setFlashMessage(request, "Import XML refuse : corrigez les erreurs XSD puis reessayez.");
            redirectToStep(request, response, GlobeWorkflowStep.WELCOME);
            return;
        }

        GlobeReturn importedDraft = importResult.getDraft();
        sessionManager.setDraft(request, importedDraft);
        ValidationResult displayValidation = buildDisplayValidation(importResult);
        if (displayValidation.hasMessages()) {
            storeValidationResult(request, displayValidation);
        }

        boolean hasBlockingApplicationErrors =
                importResult.getApplicationValidationResult() != null
                        && importResult.getApplicationValidationResult().hasBlockingErrors();
        GlobeWorkflowStep targetStep = hasBlockingApplicationErrors
                ? firstAccessibleStep(importedDraft, GlobeWorkflowStep.MESSAGE_SPEC)
                : firstAccessibleStep(importedDraft, GlobeWorkflowStep.REVIEW);
        sessionManager.setCurrentStep(request, targetStep);
        setFlashMessage(request,
                "Le fichier XML a ete importe dans la session. Vous pouvez controler et modifier la declaration.");
        redirectToStep(request, response, targetStep);
    }

    private ValidationResult validateUploadedPart(Part part) {
        ValidationResult validationResult = new ValidationResult();
        if (part == null) {
            validationResult.addBlocking("xmlFile", "xml.upload.missing", "Aucun fichier XML n'a ete transmis.");
            return validationResult;
        }
        if (part.getSize() <= 0) {
            validationResult.addBlocking("xmlFile", "xml.upload.empty", "Le fichier XML transmis est vide.");
            return validationResult;
        }
        if (part.getSize() > MAX_FILE_SIZE_BYTES) {
            validationResult.addBlocking("xmlFile", "xml.upload.tooLarge",
                    "Le fichier XML depasse la limite de 20 Mo.");
            return validationResult;
        }
        String fileName = submittedFileName(part);
        if (!isXml(fileName) && !isGzip(fileName)) {
            validationResult.addBlocking("xmlFile", "xml.upload.extension",
                    "Le fichier importe doit porter l'extension .xml ou .gz.");
        }
        return validationResult;
    }

    private String readXml(Part part, boolean gzip) throws IOException {
        try (InputStream rawInput = part.getInputStream();
                InputStream xmlInput = gzip ? new GZIPInputStream(rawInput) : rawInput) {
            byte[] bytes = readLimited(xmlInput);
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private byte[] readLimited(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        long totalBytes = 0L;
        int readBytes;
        while ((readBytes = input.read(buffer)) >= 0) {
            totalBytes += readBytes;
            if (totalBytes > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("Le contenu XML depasse la limite de 20 Mo.");
            }
            output.write(buffer, 0, readBytes);
        }
        return output.toByteArray();
    }

    private ValidationResult buildDisplayValidation(GlobeXmlImportResult importResult) {
        ValidationResult validationResult = new ValidationResult();
        validationResult.addAll(importResult.getXsdValidationResult());
        validationResult.addAll(importResult.getApplicationValidationResult());
        for (String warning : importResult.getWarnings()) {
            validationResult.addWarning("xml", "xml.import.warning", warning);
        }
        return validationResult;
    }

    private GlobeWorkflowStep firstAccessibleStep(GlobeReturn draft, GlobeWorkflowStep preferredStep) {
        if (workflowService.canAccessStep(draft, preferredStep)) {
            return preferredStep;
        }
        for (GlobeWorkflowStep step : workflowService.getSteps()) {
            if (workflowService.canAccessStep(draft, step)) {
                return step;
            }
        }
        return workflowService.getFirstStep();
    }

    private void storeValidationResult(HttpServletRequest request, ValidationResult validationResult) {
        request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
    }

    private void setFlashMessage(HttpServletRequest request, String message) {
        if (message != null && !message.isBlank()) {
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_FLASH_MESSAGE, message);
        }
    }

    private void redirectToStep(HttpServletRequest request, HttpServletResponse response, GlobeWorkflowStep step)
            throws IOException {
        sessionManager.setCurrentStep(request, step);
        response.sendRedirect(response.encodeRedirectURL(WebNavigationUtils.redirectToStep(request, step)));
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

    private boolean isGzip(String fileName) {
        return fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".gz");
    }
}
