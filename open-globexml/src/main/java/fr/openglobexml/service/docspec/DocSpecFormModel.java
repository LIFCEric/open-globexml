package fr.openglobexml.service.docspec;

import fr.openglobexml.model.DocSpec;
import fr.openglobexml.service.reference.ReferenceOption;

import java.util.Collections;
import java.util.List;

/**
 * Modele technique commun pour le rendu des champs DocSpec.
 */
public class DocSpecFormModel {

    private String blockCode;
    private String blockLabel;
    private String fieldPrefix;
    private String validationPath;
    private DocSpec docSpec;
    private List<ReferenceOption> docTypeIndicOptions = Collections.emptyList();
    private String suggestedDocRefId;
    private boolean canSuggestDocRefId;
    private String docRefIdExplanation;
    private String docRefIdFormat;
    private String docRefIdExample;
    private boolean correctionMode;
    private boolean newDataMode;
    private boolean testMode;
    private String suggestionAction;

    public String getBlockCode() {
        return blockCode;
    }

    public void setBlockCode(String blockCode) {
        this.blockCode = blockCode;
    }

    public String getBlockLabel() {
        return blockLabel;
    }

    public void setBlockLabel(String blockLabel) {
        this.blockLabel = blockLabel;
    }

    public String getFieldPrefix() {
        return fieldPrefix;
    }

    public void setFieldPrefix(String fieldPrefix) {
        this.fieldPrefix = fieldPrefix;
    }

    public String getValidationPath() {
        return validationPath;
    }

    public void setValidationPath(String validationPath) {
        this.validationPath = validationPath;
    }

    public DocSpec getDocSpec() {
        return docSpec;
    }

    public void setDocSpec(DocSpec docSpec) {
        this.docSpec = docSpec;
    }

    public List<ReferenceOption> getDocTypeIndicOptions() {
        return docTypeIndicOptions;
    }

    public void setDocTypeIndicOptions(List<ReferenceOption> docTypeIndicOptions) {
        this.docTypeIndicOptions = docTypeIndicOptions != null ? docTypeIndicOptions : Collections.emptyList();
    }

    public String getSuggestedDocRefId() {
        return suggestedDocRefId;
    }

    public void setSuggestedDocRefId(String suggestedDocRefId) {
        this.suggestedDocRefId = suggestedDocRefId;
    }

    public boolean isCanSuggestDocRefId() {
        return canSuggestDocRefId;
    }

    public void setCanSuggestDocRefId(boolean canSuggestDocRefId) {
        this.canSuggestDocRefId = canSuggestDocRefId;
    }

    public String getDocRefIdExplanation() {
        return docRefIdExplanation;
    }

    public void setDocRefIdExplanation(String docRefIdExplanation) {
        this.docRefIdExplanation = docRefIdExplanation;
    }

    public String getDocRefIdFormat() {
        return docRefIdFormat;
    }

    public void setDocRefIdFormat(String docRefIdFormat) {
        this.docRefIdFormat = docRefIdFormat;
    }

    public String getDocRefIdExample() {
        return docRefIdExample;
    }

    public void setDocRefIdExample(String docRefIdExample) {
        this.docRefIdExample = docRefIdExample;
    }

    public boolean isCorrectionMode() {
        return correctionMode;
    }

    public void setCorrectionMode(boolean correctionMode) {
        this.correctionMode = correctionMode;
    }

    public boolean isNewDataMode() {
        return newDataMode;
    }

    public void setNewDataMode(boolean newDataMode) {
        this.newDataMode = newDataMode;
    }

    public boolean isTestMode() {
        return testMode;
    }

    public void setTestMode(boolean testMode) {
        this.testMode = testMode;
    }

    public String getSuggestionAction() {
        return suggestionAction;
    }

    public void setSuggestionAction(String suggestionAction) {
        this.suggestionAction = suggestionAction;
    }
}
