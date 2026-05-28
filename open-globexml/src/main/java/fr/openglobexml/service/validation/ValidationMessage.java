package fr.openglobexml.service.validation;

/**
 * Message de validation affiche par les futurs formulaires.
 */
public class ValidationMessage {

    private String fieldPath;
    private String code;
    private String message;
    private ValidationSeverity severity;

    public ValidationMessage() {
    }

    public ValidationMessage(String fieldPath, String code, String message, ValidationSeverity severity) {
        this.fieldPath = fieldPath;
        this.code = code;
        this.message = message;
        this.severity = severity;
    }

    public String getFieldPath() {
        return fieldPath;
    }

    public void setFieldPath(String fieldPath) {
        this.fieldPath = fieldPath;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ValidationSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(ValidationSeverity severity) {
        this.severity = severity;
    }
}
