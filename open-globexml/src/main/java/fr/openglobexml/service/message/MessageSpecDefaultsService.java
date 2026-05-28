package fr.openglobexml.service.message;

import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Prepare les valeurs de saisie assistee du bloc MessageSpec.
 */
public class MessageSpecDefaultsService {

    private static final String FRANCE_COUNTRY_CODE = "FR";
    private static final String GIR_MESSAGE_TYPE = "GIR";
    private static final String NEW_DATA_MESSAGE_TYPE_INDIC = "GIR101";
    private static final int MESSAGE_REF_ID_MAX_LENGTH = 200;
    private static final DateTimeFormatter MESSAGE_REF_SUFFIX_FORMATTER =
            DateTimeFormatter.ofPattern("'D'yyyyMMddHHmmss");

    public void applyFrenchFilingDefaults(MessageSpec messageSpec) {
        if (messageSpec == null) {
            return;
        }
        if (!hasText(messageSpec.getTransmittingCountry())) {
            messageSpec.setTransmittingCountry(FRANCE_COUNTRY_CODE);
        }
        if (!hasText(messageSpec.getReceivingCountry())) {
            messageSpec.setReceivingCountry(FRANCE_COUNTRY_CODE);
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
        String siren = fitSirenForMaxLength(resolveSiren(filingInfo), suffix);
        return FRANCE_COUNTRY_CODE + reportingYear + FRANCE_COUNTRY_CODE + siren + suffix;
    }

    public boolean canSuggestFrenchMessageRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        return messageSpec != null
                && messageSpec.getReportingPeriod() != null
                && hasText(resolveSiren(filingInfo));
    }

    public String explainFrenchMessageRefId(MessageSpec messageSpec, FilingInfo filingInfo) {
        boolean hasReportingPeriod = messageSpec != null && messageSpec.getReportingPeriod() != null;
        String siren = resolveSiren(filingInfo);
        boolean hasSiren = hasText(siren);

        if (hasReportingPeriod && hasSiren) {
            return "Suggestion construite avec l'annee "
                    + messageSpec.getReportingPeriod().getYear()
                    + " issue de ReportingPeriod et le SIREN "
                    + siren
                    + " de l'entite declarante.";
        }
        if (!hasReportingPeriod && !hasSiren) {
            return "Renseignez ReportingPeriod et le SIREN de l'entite declarante.";
        }
        if (!hasReportingPeriod) {
            return "Renseignez d'abord ReportingPeriod.";
        }
        return "Renseignez le SIREN de l'entite declarante dans FilingInfo.";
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
        return FRANCE_COUNTRY_CODE.equalsIgnoreCase(clean(messageSpec.getTransmittingCountry()))
                || FRANCE_COUNTRY_CODE.equalsIgnoreCase(clean(messageSpec.getReceivingCountry()));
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

    private String resolveSiren(FilingInfo filingInfo) {
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        return normalizeSiren(filingEntity != null ? filingEntity.getTin() : null);
    }

    private String normalizeSiren(String tin) {
        String cleanTin = clean(tin);
        if (cleanTin == null) {
            return null;
        }

        String compactTin = cleanTin.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        return compactTin.isBlank() ? null : compactTin;
    }

    private String fitSirenForMaxLength(String siren, String suffix) {
        int fixedLength = FRANCE_COUNTRY_CODE.length()
                + 4
                + FRANCE_COUNTRY_CODE.length()
                + suffix.length();
        int maxSirenLength = MESSAGE_REF_ID_MAX_LENGTH - fixedLength;
        return siren.length() <= maxSirenLength ? siren : siren.substring(0, maxSirenLength);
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
