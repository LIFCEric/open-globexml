package fr.openglobexml.service.docspec;

import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.validation.ValidationResult;

import java.util.Locale;

/**
 * Regles de validation communes aux references documentaires DocSpec.
 */
public class DocSpecValidationService {

    private static final int DOC_REF_ID_MAX_LENGTH = 200;

    private final DocSpecDefaultsService defaultsService;

    public DocSpecValidationService() {
        this(new DocSpecDefaultsService());
    }

    public DocSpecValidationService(DocSpecDefaultsService defaultsService) {
        this.defaultsService = defaultsService;
    }

    public void validateDocSpec(ValidationResult result, String path, DocSpec docSpec) {
        validateDocSpecForBlock(result, path, null, docSpec, null, null);
    }

    public void validateDocSpecForBlock(
            ValidationResult result,
            String path,
            String blockLabel,
            DocSpec docSpec,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        if (docSpec == null) {
            result.addError(path, "docSpec.required", "Les references documentaires sont obligatoires.");
            return;
        }

        validateDocTypeIndic(result, path + ".docTypeIndic", docSpec.getDocTypeIndic());
        requireText(result, path + ".docRefId", docSpec.getDocRefId(),
                "docSpec.docRefId.required", "La reference du document est obligatoire.");
        validateDocRefIdFormat(result, path + ".docRefId", docSpec.getDocRefId());
        validateDocRefIdFormat(result, path + ".corrDocRefId", docSpec.getCorrDocRefId());
        validateCorrectionConsistency(result, path, docSpec);
        addDocRefIdFranceHints(result, path + ".docRefId", blockLabel, docSpec, filingInfo, messageSpec);
        addDocRefIdFranceHints(
                result,
                path + ".corrDocRefId",
                blockLabel,
                docSpec.getCorrDocRefId(),
                filingInfo,
                messageSpec);
    }

    public void validateDocRefIdFormat(ValidationResult result, String fieldPath, String docRefId) {
        if (!hasText(docRefId)) {
            return;
        }

        String cleanValue = docRefId.trim();
        if (cleanValue.length() > DOC_REF_ID_MAX_LENGTH) {
            result.addWarning(fieldPath, "docSpec.docRefId.tooLong",
                    "La reference du document ne devrait pas depasser 200 caracteres.");
        }
        if (containsWhitespace(cleanValue)) {
            result.addWarning(fieldPath, "docSpec.docRefId.space",
                    "La reference du document doit etre concatenee sans espace.");
        }
        if (cleanValue.contains("_")) {
            result.addWarning(fieldPath, "docSpec.docRefId.underscore",
                    "La reference du document ne devrait pas contenir de underscore.");
        }
        if (cleanValue.contains("-")) {
            result.addWarning(fieldPath, "docSpec.docRefId.hyphen",
                    "La reference du document ne devrait pas contenir de tiret.");
        }
        if (!cleanValue.matches("[A-Za-z0-9]+")) {
            result.addWarning(fieldPath, "docSpec.docRefId.nonAlphanumeric",
                    "La reference du document devrait contenir uniquement des caracteres alphanumeriques.");
        }
    }

    public void validateCorrectionConsistency(ValidationResult result, String path, DocSpec docSpec) {
        if (docSpec == null || !hasText(docSpec.getDocTypeIndic())) {
            return;
        }

        String docTypeIndic = docSpec.getDocTypeIndic().trim().toUpperCase(Locale.ROOT);
        if (defaultsService.expectsCorrDocRefId(docTypeIndic) && !hasText(docSpec.getCorrDocRefId())) {
            result.addError(path + ".corrDocRefId", "docSpec.corrDocRefId.requiredForCorrection",
                    "La reference du document corrige est attendue pour une correction ou une suppression.");
        }
        if (defaultsService.isNewDataMode(docTypeIndic) && hasText(docSpec.getCorrDocRefId())) {
            result.addWarning(path + ".corrDocRefId", "docSpec.corrDocRefId.unexpectedForNewData",
                    "La reference du document corrige devrait rester vide pour une nouvelle donnee.");
        }
        if (hasText(docSpec.getDocRefId())
                && hasText(docSpec.getCorrDocRefId())
                && normalizeComparisonValue(docSpec.getDocRefId())
                        .equals(normalizeComparisonValue(docSpec.getCorrDocRefId()))) {
            result.addError(path + ".corrDocRefId", "docSpec.corrDocRefId.sameAsDocRefId",
                    "DocRefId et CorrDocRefId ne doivent pas etre identiques.");
        }
    }

    public void addDocRefIdFranceHints(
            ValidationResult result,
            String fieldPath,
            String blockLabel,
            DocSpec docSpec,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        if (!defaultsService.isFrenchFiling(messageSpec, filingInfo)
                || docSpec == null
                || !hasText(docSpec.getDocRefId())) {
            return;
        }
        addDocRefIdFranceHints(result, fieldPath, blockLabel, docSpec.getDocRefId(), filingInfo, messageSpec);
    }

    public void addDocRefIdFranceHints(
            ValidationResult result,
            String fieldPath,
            String blockLabel,
            String docRefId,
            FilingInfo filingInfo,
            MessageSpec messageSpec) {
        if (!defaultsService.isFrenchFiling(messageSpec, filingInfo)
                || !hasText(docRefId)) {
            return;
        }

        Integer reportingYear = defaultsService.resolveReportingYear(messageSpec, filingInfo);
        String declarantId = defaultsService.resolveNormalizedDeclarantIdentifier(filingInfo);
        if (reportingYear == null || !hasText(declarantId)) {
            return;
        }

        String expectedPrefix = "FR" + reportingYear + declarantId;
        String cleanDocRefId = removeWhitespace(docRefId).toUpperCase(Locale.ROOT);
        if (!cleanDocRefId.startsWith(expectedPrefix)) {
            String label = hasText(blockLabel) ? " du bloc " + blockLabel : "";
            result.addWarning(fieldPath, "docSpec.docRefId.francePrefix",
                    "Pour un depot France, la reference du document" + label
                            + " devrait commencer par " + expectedPrefix + ".");
        }
    }

    private void validateDocTypeIndic(ValidationResult result, String fieldPath, String docTypeIndic) {
        requireText(result, fieldPath, docTypeIndic,
                "docSpec.docTypeIndic.required", "Le type de document est obligatoire.");
        if (hasText(docTypeIndic) && !defaultsService.isKnownDocTypeIndic(docTypeIndic)) {
            result.addError(fieldPath, "docSpec.docTypeIndic.invalid",
                    "Le type de document doit etre une valeur OECD0, OECD1, OECD2, OECD3, OECD10, OECD11, OECD12 ou OECD13.");
        }
    }

    private void requireText(
            ValidationResult result,
            String fieldPath,
            String value,
            String code,
            String message) {
        if (!hasText(value)) {
            result.addError(fieldPath, code, message);
        }
    }

    private String normalizeComparisonValue(String value) {
        return removeWhitespace(value).toUpperCase(Locale.ROOT);
    }

    private String removeWhitespace(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (!Character.isWhitespace(character) && character != '\u00A0') {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    private boolean containsWhitespace(String value) {
        if (value == null) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i)) || value.charAt(i) == '\u00A0') {
                return true;
            }
        }
        return false;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
