package fr.openglobexml.service.message;

import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.identifier.FrenchIdentifierService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Prepare les valeurs de saisie assistee du bloc MessageSpec.
 */
public class MessageSpecDefaultsService {

    private static final String GIR_MESSAGE_TYPE = "GIR";
    private static final String NEW_DATA_MESSAGE_TYPE_INDIC = "GIR101";
    private static final int MESSAGE_REF_ID_MAX_LENGTH = 170;
    private static final DateTimeFormatter MESSAGE_REF_SUFFIX_FORMATTER =
            DateTimeFormatter.ofPattern("'D'yyyyMMddHHmmss");

    private final FrenchIdentifierService frenchIdentifierService;

    public MessageSpecDefaultsService() {
        this(new FrenchIdentifierService());
    }

    public MessageSpecDefaultsService(FrenchIdentifierService frenchIdentifierService) {
        this.frenchIdentifierService = frenchIdentifierService;
    }

    public void applyFrenchFilingDefaults(MessageSpec messageSpec) {
        if (messageSpec == null) {
            return;
        }
        if (!hasText(messageSpec.getTransmittingCountry())) {
            messageSpec.setTransmittingCountry(FrenchIdentifierService.FRANCE_COUNTRY_CODE);
        }
        if (!hasText(messageSpec.getReceivingCountry())) {
            messageSpec.setReceivingCountry(FrenchIdentifierService.FRANCE_COUNTRY_CODE);
        }
        if (!hasText(messageSpec.getMessageType())) {
            messageSpec.setMessageType(GIR_MESSAGE_TYPE);
        }
        if (!hasText(messageSpec.getMessageTypeIndic())) {
            messageSpec.setMessageTypeIndic(NEW_DATA_MESSAGE_TYPE_INDIC);
        }
        if (messageSpec.getTimestamp() == null) {
            messageSpec.setTimestamp(LocalDateTime.now());
        }
    }

    public void applyTechnicalDefaults(MessageSpec messageSpec) {
        if (messageSpec == null) {
            return;
        }
        if (!hasText(messageSpec.getMessageType())) {
            messageSpec.setMessageType(GIR_MESSAGE_TYPE);
        }
        if (messageSpec.getTimestamp() == null) {
            messageSpec.setTimestamp(LocalDateTime.now());
        }
    }

    public String buildSuggestedFrenchMessageRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        if (!canSuggestFrenchMessageRefId(messageSpec, filingInfo)) {
            return null;
        }

        int reportingYear = messageSpec.getReportingPeriod().getYear();
        String suffix = MESSAGE_REF_SUFFIX_FORMATTER.format(LocalDateTime.now());
        String declarantId = fitDeclarantIdentifierForMaxLength(resolveDeclarantIdentifier(filingInfo), suffix);
        return FrenchIdentifierService.FRANCE_COUNTRY_CODE
                + reportingYear
                + FrenchIdentifierService.FRANCE_COUNTRY_CODE
                + declarantId
                + suffix;
    }

    public boolean canSuggestFrenchMessageRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        return messageSpec != null
                && messageSpec.getReportingPeriod() != null
                && hasText(resolveDeclarantIdentifier(filingInfo));
    }

    public String explainFrenchMessageRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        boolean hasReportingPeriod = messageSpec != null && messageSpec.getReportingPeriod() != null;
        String declarantId = resolveDeclarantIdentifier(filingInfo);
        boolean hasDeclarantId = hasText(declarantId);

        if (hasReportingPeriod && hasDeclarantId) {
            return "Suggestion construite avec l'annee "
                    + messageSpec.getReportingPeriod().getYear()
                    + " issue de ReportingPeriod et le SIREN / IDSP "
                    + declarantId
                    + " de l'entite declarante.";
        }
        if (!hasReportingPeriod && !hasDeclarantId) {
            return "Renseignez ReportingPeriod et le SIREN / IDSP de l'entite declarante.";
        }
        if (!hasReportingPeriod) {
            return "Renseignez d'abord ReportingPeriod.";
        }
        return "Renseignez le SIREN / IDSP de l'entite declarante dans FilingInfo.";
    }

    public void applySuggestedFrenchMessageRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        String suggestion = buildSuggestedFrenchMessageRefId(messageSpec, filingInfo);
        if (suggestion != null) {
            messageSpec.setMessageRefId(suggestion);
        }
    }

    public boolean isFrenchFiling(MessageSpec messageSpec) {
        if (messageSpec == null) {
            return false;
        }
        return frenchIdentifierService.isFrance(messageSpec.getTransmittingCountry())
                || frenchIdentifierService.isFrance(messageSpec.getReceivingCountry());
    }

    public boolean isEmpty(MessageSpec messageSpec) {
        return messageSpec == null
                || (!hasText(messageSpec.getSendingEntityIn())
                        && !hasText(messageSpec.getTransmittingCountry())
                        && !hasText(messageSpec.getReceivingCountry())
                        && !hasText(messageSpec.getMessageType())
                        && !hasText(messageSpec.getMessageRefId())
                        && !hasText(messageSpec.getMessageTypeIndic())
                        && messageSpec.getReportingPeriod() == null
                        && messageSpec.getTimestamp() == null
                        && !hasText(messageSpec.getContact())
                        && !hasText(messageSpec.getWarning()));
    }

    private String resolveDeclarantIdentifier(FilingInfo filingInfo) {
        return frenchIdentifierService.resolveDeclarantSirenOrIdsp(filingInfo);
    }

    private String fitDeclarantIdentifierForMaxLength(String declarantIdentifier, String suffix) {
        int fixedLength = FrenchIdentifierService.FRANCE_COUNTRY_CODE.length()
                + 4
                + FrenchIdentifierService.FRANCE_COUNTRY_CODE.length()
                + suffix.length();
        int maxDeclarantIdLength = MESSAGE_REF_ID_MAX_LENGTH - fixedLength;
        return declarantIdentifier.length() <= maxDeclarantIdLength
                ? declarantIdentifier
                : declarantIdentifier.substring(0, maxDeclarantIdLength);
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
