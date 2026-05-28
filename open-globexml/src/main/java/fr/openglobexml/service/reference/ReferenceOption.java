package fr.openglobexml.service.reference;

/**
 * Option de referentiel utilisable dans une liste de formulaire.
 */
public class ReferenceOption {

    private String code;
    private String label;
    private String description;

    public ReferenceOption() {
    }

    public ReferenceOption(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public ReferenceOption(String code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
