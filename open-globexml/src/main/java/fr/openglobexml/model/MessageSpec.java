package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * En-tete technique du fichier XML GIR.
 */
@XsdTypeMapping(typeName = "MessageSpec_Type", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(
        name = "MessageSpec",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/MessageSpec",
        required = true
)
public class MessageSpec {

    // Valeurs attendues GIR : messageType = GIR, messageTypeIndic = GIR101, GIR102 ou GIR103.
    // Pour un depot France : transmittingCountry = FR et receivingCountry = FR.
    @XsdElementMapping(name = "SendingEntityIN", namespace = "urn:oecd:ties:globe:v2")
    private String sendingEntityIn;

    @XsdElementMapping(name = "TransmittingCountry", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String transmittingCountry;

    @XsdElementMapping(name = "ReceivingCountry", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String receivingCountry;

    @XsdElementMapping(name = "MessageType", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String messageType;

    @XsdElementMapping(name = "MessageRefId", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String messageRefId;

    @XsdElementMapping(name = "MessageTypeIndic", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String messageTypeIndic;

    @XsdElementMapping(name = "ReportingPeriod", namespace = "urn:oecd:ties:globe:v2", required = true)
    private LocalDate reportingPeriod;

    @XsdElementMapping(name = "Timestamp", namespace = "urn:oecd:ties:globe:v2", required = true)
    private LocalDateTime timestamp;

    @XsdElementMapping(name = "Contact", namespace = "urn:oecd:ties:globe:v2")
    private String contact;

    @XsdElementMapping(name = "Warning", namespace = "urn:oecd:ties:globe:v2")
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

    public String getSendingEntityIn() {
        return sendingEntityIn;
    }

    public void setSendingEntityIn(String sendingEntityIn) {
        this.sendingEntityIn = sendingEntityIn;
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
