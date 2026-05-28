package fr.openglobexml.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * En-tete technique du fichier XML GIR.
 */
public class MessageSpec {

    // Valeurs attendues GIR : messageType = GIR, messageTypeIndic = GIR101, GIR102 ou GIR103.
    // Pour un depot France : transmittingCountry = FR et receivingCountry = FR.
    private String transmittingCountry;
    private String receivingCountry;
    private String messageType;
    private String messageRefId;
    private String messageTypeIndic;
    private LocalDate reportingPeriod;
    private LocalDateTime timestamp;
    private String contact;
    private String warning;

    public MessageSpec() {
    }

    public boolean isComplete() {
        return hasText(transmittingCountry)
                && hasText(receivingCountry)
                && hasText(messageType)
                && hasText(messageRefId)
                && hasText(messageTypeIndic)
                && reportingPeriod != null
                && timestamp != null;
    }

    public String getTransmittingCountry() {
        return transmittingCountry;
    }

    public void setTransmittingCountry(String transmittingCountry) {
        this.transmittingCountry = transmittingCountry;
    }

    public String getReceivingCountry() {
        return receivingCountry;
    }

    public void setReceivingCountry(String receivingCountry) {
        this.receivingCountry = receivingCountry;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getMessageRefId() {
        return messageRefId;
    }

    public void setMessageRefId(String messageRefId) {
        this.messageRefId = messageRefId;
    }

    public String getMessageTypeIndic() {
        return messageTypeIndic;
    }

    public void setMessageTypeIndic(String messageTypeIndic) {
        this.messageTypeIndic = messageTypeIndic;
    }

    public LocalDate getReportingPeriod() {
        return reportingPeriod;
    }

    public void setReportingPeriod(LocalDate reportingPeriod) {
        this.reportingPeriod = reportingPeriod;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getWarning() {
        return warning;
    }

    public void setWarning(String warning) {
        this.warning = warning;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
