package fr.openglobexml.service.importing;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
import fr.openglobexml.service.export.GlobeXmlValidationService;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates XSD validation, DOM import and application validation.
 */
public class GlobeXmlImportApplicationService {

    private final GlobeXmlValidationService xsdValidationService;
    private final GlobeXmlImportService importService;
    private final GlobeReturnDraftService draftService;
    private final GlobeReturnValidationService applicationValidationService;

    public GlobeXmlImportApplicationService() {
        this(
                new GlobeXmlValidationService(),
                new GlobeXmlImportService(),
                new GlobeReturnDraftService(),
                new JurisdictionSectionFacadeHydrationService(),
                new GlobeReturnValidationService());
    }

    public GlobeXmlImportApplicationService(
            GlobeXmlValidationService xsdValidationService,
            GlobeXmlImportService importService,
            GlobeReturnDraftService draftService,
            GlobeReturnValidationService applicationValidationService) {
        this(
                xsdValidationService,
                importService,
                draftService,
                new JurisdictionSectionFacadeHydrationService(),
                applicationValidationService);
    }

    public GlobeXmlImportApplicationService(
            GlobeXmlValidationService xsdValidationService,
            GlobeXmlImportService importService,
            GlobeReturnDraftService draftService,
            JurisdictionSectionFacadeHydrationService facadeHydrationService,
            GlobeReturnValidationService applicationValidationService) {
        this.xsdValidationService = xsdValidationService;
        this.importService = importService;
        this.draftService = draftService;
        /*
         * Legacy migration only. Do not expose facade fields in the UI.
         * The injected hydration service is accepted for source compatibility but
         * import now leaves JurisdictionSection display data backed by canonical XML blocks.
         */
        this.applicationValidationService = applicationValidationService;
    }

    public GlobeXmlImportResult importXml(String xml) {
        GlobeXmlImportResult result = new GlobeXmlImportResult();
        ValidationResult xsdValidationResult = xsdValidationService.validateXmlAgainstXsd(xml);
        result.setXsdValidationResult(xsdValidationResult);
        if (xsdValidationResult.hasErrors()) {
            result.setImported(false);
            return result;
        }

        List<String> warnings = new ArrayList<>();
        try {
            GlobeReturn importedDraft = importService.importFromXml(xml, warnings);
            importedDraft = draftService.ensureDraft(importedDraft);
            ValidationResult applicationValidationResult =
                    applicationValidationService.validateDraft(importedDraft);
            result.setDraft(importedDraft);
            result.setWarnings(warnings);
            result.setApplicationValidationResult(applicationValidationResult);
            result.setImported(true);
            return result;
        } catch (IllegalArgumentException exception) {
            ValidationResult importValidationResult = new ValidationResult();
            importValidationResult.addBlocking("xml", "xml.import.parse", exception.getMessage());
            result.setXsdValidationResult(importValidationResult);
            result.setWarnings(warnings);
            result.setImported(false);
            return result;
        }
    }
}
