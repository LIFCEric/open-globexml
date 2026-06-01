package fr.openglobexml.service.filing;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.docspec.DocSpecDefaultsService;
import fr.openglobexml.service.identifier.FrenchIdentifierService;

/**
 * Prepare les valeurs de saisie assistee du bloc FilingInfo.
 */
public class FilingInfoDefaultsService {

    private static final String EURO_CURRENCY_CODE = "EUR";
    private final DocSpecDefaultsService docSpecDefaultsService;
    private final FrenchIdentifierService frenchIdentifierService;

    public FilingInfoDefaultsService() {
        this(new DocSpecDefaultsService(), new FrenchIdentifierService());
    }

    public FilingInfoDefaultsService(DocSpecDefaultsService docSpecDefaultsService) {
        this(docSpecDefaultsService, new FrenchIdentifierService());
    }

    public FilingInfoDefaultsService(
            DocSpecDefaultsService docSpecDefaultsService,
            FrenchIdentifierService frenchIdentifierService) {
        this.docSpecDefaultsService = docSpecDefaultsService;
        this.frenchIdentifierService = frenchIdentifierService;
    }

    public void applyFrenchFilingDefaults(FilingInfo filingInfo) {
        if (filingInfo == null) {
            return;
        }

        FilingEntity filingEntity = ensureFilingEntity(filingInfo);
        AccountingInfo accountingInfo = ensureAccountingInfo(filingInfo);
        DocSpec docSpec = ensureDocSpec(filingInfo);

        if (!hasText(filingEntity.getResidenceCountryCode())) {
            filingEntity.setResidenceCountryCode(FrenchIdentifierService.FRANCE_COUNTRY_CODE);
        }
        if (hasText(filingEntity.getTin())
                && frenchIdentifierService.looksLikeFrenchIdentifier(filingEntity.getTin())) {
            filingEntity.setTin(frenchIdentifierService.normalizeSirenOrIdsp(filingEntity.getTin()));
            if (filingEntity.getTinDetail() != null && filingEntity.getTinDetail().getUnknown() == null) {
                filingEntity.getTinDetail().setUnknown(Boolean.FALSE);
            }
        }
        if (!hasText(filingEntity.getTinIssuedBy())) {
            filingEntity.setTinIssuedBy(FrenchIdentifierService.FRANCE_COUNTRY_CODE);
        }
        if (!hasText(filingEntity.getTinType())) {
            filingEntity.setTinType(FrenchIdentifierService.FRENCH_TIN_TYPE);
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
        return frenchIdentifierService.isFrance(filingEntity.getResidenceCountryCode())
                || frenchIdentifierService.isFrance(filingEntity.getTinIssuedBy());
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
        return frenchIdentifierService.normalizeSirenOrIdsp(value);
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
