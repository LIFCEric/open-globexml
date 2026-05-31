package fr.openglobexml.service.filing;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.docspec.DocSpecDefaultsService;

import java.util.Locale;

/**
 * Prepare les valeurs de saisie assistee du bloc FilingInfo.
 */
public class FilingInfoDefaultsService {

    private static final String FRANCE_COUNTRY_CODE = "FR";
    private static final String FRENCH_TIN_TYPE = "GIR3001";
    private static final String EURO_CURRENCY_CODE = "EUR";
    private final DocSpecDefaultsService docSpecDefaultsService;

    public FilingInfoDefaultsService() {
        this(new DocSpecDefaultsService());
    }

    public FilingInfoDefaultsService(DocSpecDefaultsService docSpecDefaultsService) {
        this.docSpecDefaultsService = docSpecDefaultsService;
    }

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
        docSpecDefaultsService.applyDefaultDocTypeIndic(docSpec);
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
        return docSpecDefaultsService.buildSuggestedDocRefId(
                messageSpec,
                filingInfo,
                DocSpecDefaultsService.FILING_INFO);
    }

    public boolean canSuggestFilingDocRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        return docSpecDefaultsService.canSuggestDocRefId(
                messageSpec,
                filingInfo,
                DocSpecDefaultsService.FILING_INFO);
    }

    public String explainFilingDocRefIdSuggestion(MessageSpec messageSpec, FilingInfo filingInfo) {
        return docSpecDefaultsService.explainDocRefIdSuggestion(
                messageSpec,
                filingInfo,
                DocSpecDefaultsService.FILING_INFO);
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
