package fr.openglobexml.service.importing;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.validation.ValidationResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Complete outcome of a GIR XML import attempt.
 */
public class GlobeXmlImportResult {

    private GlobeReturn draft;
    private ValidationResult xsdValidationResult;
    private ValidationResult applicationValidationResult;
    private List<String> warnings;
    private boolean imported;

    public GlobeXmlImportResult() {
        this.warnings = new ArrayList<>();
        this.xsdValidationResult = new ValidationResult();
        this.applicationValidationResult = new ValidationResult();
    }

    public GlobeReturn getDraft() {
        return draft;
    }

    public void setDraft(GlobeReturn draft) {
        this.draft = draft;
    }

    public ValidationResult getXsdValidationResult() {
        return xsdValidationResult;
    }

    public void setXsdValidationResult(ValidationResult xsdValidationResult) {
        this.xsdValidationResult = xsdValidationResult != null ? xsdValidationResult : new ValidationResult();
    }

    public ValidationResult getApplicationValidationResult() {
        return applicationValidationResult;
    }

    public void setApplicationValidationResult(ValidationResult applicationValidationResult) {
        this.applicationValidationResult = applicationValidationResult != null
                ? applicationValidationResult
                : new ValidationResult();
    }

    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings != null ? new ArrayList<>(warnings) : new ArrayList<>();
    }

    public boolean isImported() {
        return imported;
    }

    public void setImported(boolean imported) {
        this.imported = imported;
    }
}
