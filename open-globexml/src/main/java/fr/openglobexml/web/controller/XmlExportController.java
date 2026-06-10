package fr.openglobexml.web.controller;

import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.export.GzipCompressionService;
import fr.openglobexml.service.export.GlobeXmlExportService;
import fr.openglobexml.service.export.GlobeXmlValidationService;
import fr.openglobexml.service.identifier.FrenchIdentifierService;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import fr.openglobexml.web.util.DraftSessionManager;
import fr.openglobexml.web.util.WebSessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Dedicated download endpoint for the current session draft XML export.
 */
@WebServlet("/export/xml")
public class XmlExportController extends HttpServlet {

    static final long MAX_UNCOMPRESSED_FILE_SIZE_BYTES = 20L * 1024L * 1024L;
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FILE_TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH-mm-ss-SSS'Z'");

    private final DraftSessionManager sessionManager;
    private final GlobeReturnValidationService draftValidationService;
    private final GlobeXmlExportService exportService;
    private final GlobeXmlValidationService xmlValidationService;
    private final FrenchIdentifierService frenchIdentifierService;
    private final GzipCompressionService gzipCompressionService;

    public XmlExportController() {
        this.sessionManager = new DraftSessionManager();
        this.draftValidationService = new GlobeReturnValidationService();
        this.exportService = new GlobeXmlExportService();
        this.xmlValidationService = new GlobeXmlValidationService();
        this.frenchIdentifierService = new FrenchIdentifierService();
        this.gzipCompressionService = new GzipCompressionService();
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

        byte[] xmlBytes = xml.getBytes(StandardCharsets.UTF_8);
        if (xmlBytes.length > MAX_UNCOMPRESSED_FILE_SIZE_BYTES) {
            ValidationResult sizeValidationResult = new ValidationResult();
            sizeValidationResult.addBlocking("xml", "xml.export.tooLarge",
                    "Le fichier XML depasse la limite de 20 Mo avant compression. Scindez la declaration avant depot.");
            storeValidationResult(request, sizeValidationResult);
            setFlashMessage(request, "Export XML refuse : le fichier depasse la limite de 20 Mo avant compression.");
            redirectToExportStep(request, response);
            return;
        }

        byte[] gzipBytes = gzipCompressionService.compress(xmlBytes);
        response.setContentType("application/gzip");
        response.setHeader("Content-Encoding", "gzip");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + buildFileName(draft) + "\"");
        response.setContentLengthLong(gzipBytes.length);
        response.getOutputStream().write(gzipBytes);
    }

    private void storeValidationResult(HttpServletRequest request, ValidationResult validationResult) {
        request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_VALIDATION_RESULT, validationResult);
    }

    private void setFlashMessage(HttpServletRequest request, String message) {
        if (message != null && !message.isBlank()) {
            request.getSession(true).setAttribute(WebSessionKeys.CURRENT_GLOBE_FLASH_MESSAGE, message);
        }
    }

    private void redirectToExportStep(HttpServletRequest request, HttpServletResponse response) throws IOException {
        sessionManager.setCurrentStep(request, GlobeWorkflowStep.EXPORT);
        String target = request.getContextPath() + "/app?step=" + GlobeWorkflowStep.EXPORT.getCode();
        response.sendRedirect(response.encodeRedirectURL(target));
    }

    private String buildFileName(GlobeReturn draft) {
        String declarantIdentifier = frenchIdentifierService.normalizeSirenOrIdsp(resolveDeclarantIdentifier(draft));
        if (declarantIdentifier == null || declarantIdentifier.isBlank()) {
            declarantIdentifier = "SANSID";
        }

        int filingYear = resolveFilingYear(draft);
        String timestamp = FILE_TIMESTAMP_FORMATTER.format(OffsetDateTime.now(ZoneOffset.UTC));
        return "P2_" + filingYear + "_" + declarantIdentifier + "_" + timestamp + ".xml.gz";
    }

    private String resolveDeclarantIdentifier(GlobeReturn draft) {
        FilingInfo filingInfo = draft != null ? draft.getFilingInfo() : null;
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        return filingEntity != null ? filingEntity.getTin() : null;
    }

    private int resolveFilingYear(GlobeReturn draft) {
        FilingInfo filingInfo = draft != null ? draft.getFilingInfo() : null;
        if (filingInfo != null && filingInfo.getPeriod() != null && filingInfo.getPeriod().getStartDate() != null) {
            return filingInfo.getPeriod().getStartDate().getYear();
        }
        MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
        if (messageSpec != null && messageSpec.getReportingPeriod() != null) {
            return messageSpec.getReportingPeriod().getYear();
        }
        return LocalDate.now().getYear();
    }

}
