package fr.openglobexml.service.filing;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Prepare les valeurs de saisie assistee du bloc FilingInfo.
 */
public class FilingInfoDefaultsService {

    private static final String FRANCE_COUNTRY_CODE = "FR";
    private static final String FRENCH_TIN_TYPE = "GIR3001";
    private static final String EURO_CURRENCY_CODE = "EUR";
    private static final String NEW_DATA_DOC_TYPE_INDIC = "OECD1";
    private static final int DOC_REF_ID_MAX_LENGTH = 200;
    private static final DateTimeFormatter DOC_REF_SUFFIX_FORMATTER =
            DateTimeFormatter.ofPattern("'FIL'yyyyMMddHHmmss");

    public void applyFrenchFilingDefaults(FilingInfo filingInfo) {
        if (filingInfo == null) {
            return;
        }

        FilingEntity filingEntity = ensureFilingEntity(filingInfo);
        AccountingInfo accountingInfo = ensureAccountingInfo(filingInfo);
        DocSpec docSpec = ensureDocSpec(filingInfo);

        if (!hasText(filingEntity.getResidenceCountryCode())) {
            filingEntity.setResidenceCountryCode(FRANCE_COUNTRY_CODE);
        }
        if (!hasText(filingEntity.getTinIssuedBy())) {
            filingEntity.setTinIssuedBy(FRANCE_COUNTRY_CODE);
        }
        if (!hasText(filingEntity.getTinType())) {
            filingEntity.setTinType(FRENCH_TIN_TYPE);
        }
        if (!hasText(accountingInfo.getCurrencyCode())) {
            accountingInfo.setCurrencyCode(EURO_CURRENCY_CODE);
        }
        if (!hasText(docSpec.getDocTypeIndic())) {
            docSpec.setDocTypeIndic(NEW_DATA_DOC_TYPE_INDIC);
        }
    }

    public boolean isFrenchFilingEntity(FilingInfo filingInfo) {
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        if (filingEntity == null) {
            return false;
        }
        return FRANCE_COUNTRY_CODE.equalsIgnoreCase(clean(filingEntity.getResidenceCountryCode()))
                || FRANCE_COUNTRY_CODE.equalsIgnoreCase(clean(filingEntity.getTinIssuedBy()));
    }

    public String buildSuggestedFilingDocRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        Integer year = resolveReportingYear(messageSpec, filingInfo);
        String siren = resolveSiren(filingInfo);
        if (year == null || !hasText(siren)) {
            return null;
        }

        String suffix = DOC_REF_SUFFIX_FORMATTER.format(LocalDateTime.now());
        String fittedSiren = fitSirenForMaxLength(siren, suffix);
        if (!hasText(fittedSiren)) {
            return null;
        }
        return FRANCE_COUNTRY_CODE + year + fittedSiren + suffix;
    }

    public boolean canSuggestFilingDocRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        return resolveReportingYear(messageSpec, filingInfo) != null && hasText(resolveSiren(filingInfo));
    }

    public String explainFilingDocRefIdSuggestion(MessageSpec messageSpec, FilingInfo filingInfo) {
        Integer year = resolveReportingYear(messageSpec, filingInfo);
        String siren = resolveSiren(filingInfo);
        boolean hasYear = year != null;
        boolean hasSiren = hasText(siren);

        if (hasYear && hasSiren) {
            return "Suggestion construite avec l\u2019ann\u00E9e " + year
                    + " et le SIREN " + siren + ".";
        }
        if (!hasYear && !hasSiren) {
            return "Renseignez une p\u00E9riode d\u00E9clarative et le SIREN de l\u2019entit\u00E9 d\u00E9clarante.";
        }
        if (!hasYear) {
            return "Renseignez ReportingPeriod ou la date de fin de p\u00E9riode.";
        }
        return "Renseignez le SIREN de l\u2019entit\u00E9 d\u00E9clarante.";
    }

    public String normalizeSiren(String value) {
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

    private Integer resolveReportingYear(MessageSpec messageSpec, FilingInfo filingInfo) {
        if (messageSpec != null && messageSpec.getReportingPeriod() != null) {
            return messageSpec.getReportingPeriod().getYear();
        }

        ReportingPeriod period = filingInfo != null ? filingInfo.getPeriod() : null;
        LocalDate endDate = period != null ? period.getEndDate() : null;
        return endDate != null ? endDate.getYear() : null;
    }

    private String resolveSiren(FilingInfo filingInfo) {
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        return normalizeSiren(filingEntity != null ? filingEntity.getTin() : null);
    }

    private String fitSirenForMaxLength(String siren, String suffix) {
        int fixedLength = FRANCE_COUNTRY_CODE.length() + 4 + suffix.length();
        int maxSirenLength = DOC_REF_ID_MAX_LENGTH - fixedLength;
        if (maxSirenLength <= 0) {
            return null;
        }
        return siren.length() <= maxSirenLength ? siren : siren.substring(0, maxSirenLength);
    }

    private FilingEntity ensureFilingEntity(FilingInfo filingInfo) {
        if (filingInfo.getFilingEntity() == null) {
            filingInfo.setFilingEntity(new FilingEntity());
        }
        return filingInfo.getFilingEntity();
    }

    private AccountingInfo ensureAccountingInfo(FilingInfo filingInfo) {
        if (filingInfo.getAccountingInfo() == null) {
            filingInfo.setAccountingInfo(new AccountingInfo());
        }
        return filingInfo.getAccountingInfo();
    }

    private DocSpec ensureDocSpec(FilingInfo filingInfo) {
        if (filingInfo.getDocSpec() == null) {
            filingInfo.setDocSpec(new DocSpec());
        }
        return filingInfo.getDocSpec();
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    private boolean hasText(String value) {
        return clean(value) != null;
    }
}
