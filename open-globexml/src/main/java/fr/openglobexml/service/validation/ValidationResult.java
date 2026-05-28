package fr.openglobexml.service.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultat agregeant les messages de validation d'un brouillon ou d'un bloc.
 */
public class ValidationResult {

    private final List<ValidationMessage> messages;

    public ValidationResult() {
        this.messages = new ArrayList<>();
    }

    public void addInfo(String fieldPath, String code, String message) {
        addMessage(fieldPath, code, message, ValidationSeverity.INFO);
    }

    public void addWarning(String fieldPath, String code, String message) {
        addMessage(fieldPath, code, message, ValidationSeverity.WARNING);
    }

    public void addError(String fieldPath, String code, String message) {
        addMessage(fieldPath, code, message, ValidationSeverity.ERROR);
    }

    public void addBlocking(String fieldPath, String code, String message) {
        addMessage(fieldPath, code, message, ValidationSeverity.BLOCKING);
    }

    public boolean hasMessages() {
        return !messages.isEmpty();
    }

    public boolean hasErrors() {
        return messages.stream()
                .anyMatch(message -> message.getSeverity() == ValidationSeverity.ERROR
                        || message.getSeverity() == ValidationSeverity.BLOCKING);
    }

    public boolean hasBlockingErrors() {
        return messages.stream()
                .anyMatch(message -> message.getSeverity() == ValidationSeverity.BLOCKING);
    }

    public List<ValidationMessage> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public void addAll(ValidationResult other) {
        if (other != null) {
            messages.addAll(other.getMessages());
        }
    }

    private void addMessage(String fieldPath, String code, String message, ValidationSeverity severity) {
        messages.add(new ValidationMessage(fieldPath, code, message, severity));
    }
}
