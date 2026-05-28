package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

/**
 * Document-level technical identifiers from the OECD STF schema.
 */
@XsdTypeMapping(typeName = "DocSpec_Type", schemaFile = "oecdglobetypes_v5.0.xsd")
public class DocSpec {

    @XsdElementMapping(
            name = "DocTypeIndic",
            namespace = "urn:oecd:ties:globestf:v5",
            required = true
    )
    private String docTypeIndic;

    @XsdElementMapping(
            name = "DocRefId",
            namespace = "urn:oecd:ties:globestf:v5",
            required = true
    )
    private String docRefId;

    @XsdElementMapping(
            name = "CorrDocRefId",
            namespace = "urn:oecd:ties:globestf:v5"
    )
    private String corrDocRefId;

    public DocSpec() {
    }

    public boolean isComplete() {
        return hasText(docTypeIndic) && hasText(docRefId);
    }

    public String getDocTypeIndic() {
        return docTypeIndic;
    }

    public void setDocTypeIndic(String docTypeIndic) {
        this.docTypeIndic = docTypeIndic;
    }

    public String getDocRefId() {
        return docRefId;
    }

    public void setDocRefId(String docRefId) {
        this.docRefId = docRefId;
    }

    public String getCorrDocRefId() {
        return corrDocRefId;
    }

    public void setCorrDocRefId(String corrDocRefId) {
        this.corrDocRefId = corrDocRefId;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
