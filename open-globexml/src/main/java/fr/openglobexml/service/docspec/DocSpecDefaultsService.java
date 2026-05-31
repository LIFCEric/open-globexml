package fr.openglobexml.service.docspec;

import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.service.reference.ReferenceOption;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Centralise les valeurs par defaut et les suggestions DocSpec.
 */
public class DocSpecDefaultsService {

    public static final String FILING_INFO = "FILING_INFO";
    public static final String GENERAL_SECTION = "GENERAL_SECTION";
    public static final String SUMMARY = "SUMMARY";
    public static final String JURISDICTION_SECTION = "JURISDICTION_SECTION";
    public static final String UTPR_ATTRIBUTION = "UTPR_ATTRIBUTION";

    public static final String RESEND_DATA = "OECD0";
    public static final String NEW_DATA = "OECD1";
    public static final String CORRECTED_DATA = "OECD2";
    public static final String DELETION_DATA = "OECD3";
    public static final String RESEND_TEST_DATA = "OECD10";
    public static final String NEW_TEST_DATA = "OECD11";
    public static final String CORRECTED_TEST_DATA = "OECD12";
    public static final String DELETION_TEST_DATA = "OECD13";

    private static final String FRANCE_COUNTRY_CODE = "FR";
    private static final int DOC_REF_ID_MAX_LENGTH = 200;
    private static final DateTimeFormatter DOC_REF_TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Map<String, String> BLOCK_SUFFIXES = Map.of(
            FILING_INFO, "FIL",
            GENERAL_SECTION, "GEN",
            SUMMARY, "SUM",
            JURISDICTION_SECTION, "JUR",
            UTPR_ATTRIBUTION, "UTP"
    );

    public DocSpecFormModel buildFormModel(
            String blockCode,
            String blockLabel,
            String fieldPrefix,
            String validationPath,
            DocSpec docSpec,
            List<ReferenceOption> docTypeIndicOptions,
            MessageSpec messageSpec,
            FilingInfo filingInfo) {
        DocSpec effectiveDocSpec = docSpec != null ? docSpec : new DocSpec();
        applyDefaultDocTypeIndic(effectiveDocSpec);

        DocSpecFormModel model = new DocSpecFormModel();
        model.setBlockCode(blockCode);
        model.setBlockLabel(blockLabel);
        model.setFieldPrefix(fieldPrefix);
        model.setValidationPath(validationPath);
        model.setDocSpec(effectiveDocSpec);
        model.setDocTypeIndicOptions(docTypeIndicOptions);
        model.setSuggestedDocRefId(buildSuggestedDocRefId(messageSpec, filingInfo, blockCode));
        model.setCanSuggestDocRefId(canSuggestDocRefId(messageSpec, filingInfo, blockCode));
        model.setDocRefIdExplanation(explainDocRefIdSuggestion(messageSpec, filingInfo, blockCode));
        model.setDocRefIdFormat(buildDocRefIdFormat(blockCode));
        model.setDocRefIdExample(buildDocRefIdExample(blockCode));
        model.setCorrectionMode(isCorrectionMode(effectiveDocSpec.getDocTypeIndic())
                || isDeletionMode(effectiveDocSpec.getDocTypeIndic()));
        model.setNewDataMode(isNewDataMode(effectiveDocSpec.getDocTypeIndic()));
        model.setTestMode(isTestMode(effectiveDocSpec.getDocTypeIndic()));
        model.setSuggestionAction(buildSuggestionAction(blockCode, fieldPrefix));
        return model;
    }

    public void applyDefaultDocTypeIndic(DocSpec docSpec) {
        if (docSpec != null && !hasText(docSpec.getDocTypeIndic())) {
            docSpec.setDocTypeIndic(NEW_DATA);
        }
    }

    public String buildSuggestedDocRefId(MessageSpec messageSpec, FilingInfo filingInfo, String blockCode) {
        Integer reportingYear = resolveReportingYear(messageSpec, filingInfo);
        String declarantId = resolveNormalizedDeclarantIdentifier(filingInfo);
        String suffix = resolveSuffix(blockCode);
        if (reportingYear == null || !hasText(declarantId) || !hasText(suffix)) {
            return null;
        }

        String timestamp = DOC_REF_TIMESTAMP_FORMATTER.format(LocalDateTime.now());
        String fittedDeclarantId = fitDeclarantIdForMaxLength(declarantId, suffix, timestamp);
        if (!hasText(fittedDeclarantId)) {
            return null;
        }
        return FRANCE_COUNTRY_CODE + reportingYear + fittedDeclarantId + suffix + timestamp;
    }

    public boolean canSuggestDocRefId(MessageSpec messageSpec, FilingInfo filingInfo, String blockCode) {
        return resolveReportingYear(messageSpec, filingInfo) != null
                && hasText(resolveNormalizedDeclarantIdentifier(filingInfo))
                && hasText(resolveSuffix(blockCode));
    }

    public String explainDocRefIdSuggestion(MessageSpec messageSpec, FilingInfo filingInfo, String blockCode) {
        Integer reportingYear = resolveReportingYear(messageSpec, filingInfo);
        String declarantId = resolveNormalizedDeclarantIdentifier(filingInfo);
        String suffix = resolveSuffix(blockCode);
        boolean hasYear = reportingYear != null;
        boolean hasDeclarantId = hasText(declarantId);

        if (hasYear && hasDeclarantId && hasText(suffix)) {
            return "Suggestion construite avec l'annee " + reportingYear
                    + ", l'identifiant declarant " + declarantId
                    + " et le suffixe " + suffix + ".";
        }
        if (!hasYear && !hasDeclarantId) {
            return "Renseignez une periode declarative et le SIREN de l'entite declarante.";
        }
        if (!hasYear) {
            return "Renseignez ReportingPeriod ou la date de fin de periode.";
        }
        if (!hasDeclarantId) {
            return "Renseignez le SIREN de l'entite declarante dans FilingInfo.";
        }
        return "Le bloc documentaire n'a pas de suffixe de suggestion connu.";
    }

    public void applySuggestedDocRefId(
            DocSpec docSpec,
            MessageSpec messageSpec,
            FilingInfo filingInfo,
            String blockCode) {
        String suggestion = buildSuggestedDocRefId(messageSpec, filingInfo, blockCode);
        if (docSpec != null && suggestion != null) {
            docSpec.setDocRefId(suggestion);
        }
    }

    public boolean isKnownDocTypeIndic(String docTypeIndic) {
        return isOneOf(clean(docTypeIndic),
                RESEND_DATA,
                NEW_DATA,
                CORRECTED_DATA,
                DELETION_DATA,
                RESEND_TEST_DATA,
                NEW_TEST_DATA,
                CORRECTED_TEST_DATA,
                DELETION_TEST_DATA);
    }

    public boolean isNewDataMode(String docTypeIndic) {
        return isOneOf(clean(docTypeIndic), NEW_DATA, NEW_TEST_DATA);
    }

    public boolean isCorrectionMode(String docTypeIndic) {
        return isOneOf(clean(docTypeIndic), CORRECTED_DATA, CORRECTED_TEST_DATA);
    }

    public boolean isDeletionMode(String docTypeIndic) {
        return isOneOf(clean(docTypeIndic), DELETION_DATA, DELETION_TEST_DATA);
    }

    public boolean expectsCorrDocRefId(String docTypeIndic) {
        return isCorrectionMode(docTypeIndic) || isDeletionMode(docTypeIndic);
    }

    public boolean isTestMode(String docTypeIndic) {
        return isOneOf(clean(docTypeIndic),
                RESEND_TEST_DATA,
                NEW_TEST_DATA,
                CORRECTED_TEST_DATA,
                DELETION_TEST_DATA);
    }

    public boolean isFrenchFiling(MessageSpec messageSpec, FilingInfo filingInfo) {
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        return isFrance(messageSpec != null ? messageSpec.getTransmittingCountry() : null)
                || isFrance(messageSpec != null ? messageSpec.getReceivingCountry() : null)
                || isFrance(filingEntity != null ? filingEntity.getResidenceCountryCode() : null)
                || isFrance(filingEntity != null ? filingEntity.getTinIssuedBy() : null);
    }

    public Integer resolveReportingYear(MessageSpec messageSpec, FilingInfo filingInfo) {
        if (messageSpec != null && messageSpec.getReportingPeriod() != null) {
            return messageSpec.getReportingPeriod().getYear();
        }

        ReportingPeriod period = filingInfo != null ? filingInfo.getPeriod() : null;
        LocalDate endDate = period != null ? period.getEndDate() : null;
        return endDate != null ? endDate.getYear() : null;
    }

    public String resolveNormalizedDeclarantIdentifier(FilingInfo filingInfo) {
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        String tin = normalizeAlphanumeric(filingEntity != null ? filingEntity.getTin() : null);
        if (!hasText(tin)) {
            return null;
        }
        if (tin.startsWith(FRANCE_COUNTRY_CODE)) {
            return tin;
        }

        String countryCode = normalizeCountryCode(filingEntity != null ? filingEntity.getTinIssuedBy() : null);
        if (!hasText(countryCode)) {
            countryCode = normalizeCountryCode(filingEntity != null ? filingEntity.getResidenceCountryCode() : null);
        }
        if (!hasText(countryCode)) {
            countryCode = FRANCE_COUNTRY_CODE;
        }
        return countryCode + tin;
    }

    public String resolveSuffix(String blockCode) {
        return BLOCK_SUFFIXES.get(clean(blockCode));
    }

    private String buildDocRefIdFormat(String blockCode) {
        String suffix = resolveSuffix(blockCode);
        if (!hasText(suffix)) {
            suffix = "XXX";
        }
        return "FRYYYYFRSIREN" + suffix + "yyyyMMddHHmmss";
    }

    private String buildDocRefIdExample(String blockCode) {
        String suffix = resolveSuffix(blockCode);
        if (!hasText(suffix)) {
            suffix = "XXX";
        }
        return "FR2025FR123456789" + suffix + "20260531143015";
    }

    private String buildSuggestionAction(String blockCode, String fieldPrefix) {
        int index = extractFirstIndex(fieldPrefix);
        String cleanBlockCode = clean(blockCode);
        return switch (cleanBlockCode != null ? cleanBlockCode : "") {
            case FILING_INFO -> "apply-doc-ref-suggestion:filing-info";
            case GENERAL_SECTION -> "apply-doc-ref-suggestion:general-section";
            case SUMMARY -> "apply-doc-ref-suggestion:summary:" + index;
            case JURISDICTION_SECTION -> "apply-doc-ref-suggestion:jurisdiction-section:" + index;
            case UTPR_ATTRIBUTION -> "apply-doc-ref-suggestion:utpr-attribution:" + index;
            default -> null;
        };
    }

    private int extractFirstIndex(String fieldPrefix) {
        if (fieldPrefix == null) {
            return -1;
        }
        int openIndex = fieldPrefix.indexOf('[');
        int closeIndex = fieldPrefix.indexOf(']', openIndex + 1);
        if (openIndex < 0 || closeIndex < 0) {
            return -1;
        }
        try {
            return Integer.parseInt(fieldPrefix.substring(openIndex + 1, closeIndex));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private String fitDeclarantIdForMaxLength(String declarantId, String suffix, String timestamp) {
        int fixedLength = FRANCE_COUNTRY_CODE.length() + 4 + suffix.length() + timestamp.length();
        int maxDeclarantIdLength = DOC_REF_ID_MAX_LENGTH - fixedLength;
        if (maxDeclarantIdLength <= 0) {
            return null;
        }
        return declarantId.length() <= maxDeclarantIdLength
                ? declarantId
                : declarantId.substring(0, maxDeclarantIdLength);
    }

    private String normalizeCountryCode(String value) {
        String cleanValue = normalizeAlphanumeric(value);
        if (!hasText(cleanValue)) {
            return null;
        }
        return cleanValue.length() >= 2 ? cleanValue.substring(0, 2) : cleanValue;
    }

    private String normalizeAlphanumeric(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < cleanValue.length(); i++) {
            char character = cleanValue.charAt(i);
            if (Character.isLetterOrDigit(character)) {
                builder.append(character);
            }
        }

        String normalizedValue = builder.toString().toUpperCase(Locale.ROOT);
        return normalizedValue.isBlank() ? null : normalizedValue;
    }

    private boolean isFrance(String value) {
        return FRANCE_COUNTRY_CODE.equalsIgnoreCase(clean(value));
    }

    private boolean isOneOf(String value, String... expectedValues) {
        for (String expectedValue : expectedValues) {
            if (expectedValue.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue.toUpperCase(Locale.ROOT);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
