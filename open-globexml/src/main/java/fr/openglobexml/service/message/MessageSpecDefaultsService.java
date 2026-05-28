package fr.openglobexml.service.message;

import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.MessageSpec;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Prepare les valeurs de saisie assistee du bloc MessageSpec.
 */
public class MessageSpecDefaultsService {

    private static final String FRANCE_COUNTRY_CODE = "FR";
    private static final String GIR_MESSAGE_TYPE = "GIR";
    private static final String NEW_DATA_MESSAGE_TYPE_INDIC = "GIR101";
    private static final String DRAFT_SUFFIX = "DRAFT";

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
        if (messageSpec == null || messageSpec.getReportingPeriod() == null) {
            return null;
        }
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        String siren = normalizeSiren(filingEntity != null ? filingEntity.getTin() : null);
        if (!hasText(siren)) {
            return null;
        }
        int reportingYear = messageSpec.getReportingPeriod().getYear();
        return FRANCE_COUNTRY_CODE + reportingYear + FRANCE_COUNTRY_CODE + siren + DRAFT_SUFFIX;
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

    private String normalizeSiren(String tin) {
        String cleanTin = clean(tin);
        if (cleanTin == null) {
            return null;
        }

        String digitsOnly = cleanTin.replaceAll("[^0-9]", "");
        if (digitsOnly.length() >= 9) {
            return digitsOnly.substring(0, 9);
        }

        String compactTin = cleanTin.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        return compactTin.isBlank() ? null : compactTin;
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
