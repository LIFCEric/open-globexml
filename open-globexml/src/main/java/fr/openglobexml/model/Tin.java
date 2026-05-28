package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdAttributeMapping;
import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

/**
 * Tax identification number with the XML attributes defined by TIN_Type.
 */
@XsdTypeMapping(typeName = "TIN_Type", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(name = "TIN", namespace = "urn:oecd:ties:globe:v2")
public class Tin {

    @XsdElementMapping(
            name = "TIN",
            namespace = "urn:oecd:ties:globe:v2",
            path = "text()",
            required = true
    )
    private String value;

    @XsdAttributeMapping(name = "issuedBy")
    private String issuedBy;

    @XsdAttributeMapping(name = "unknown")
    private Boolean unknown;

    @XsdAttributeMapping(name = "TypeOfTIN")
    private String typeOfTin;

    public Tin() {
    }

    public Tin(String value) {
        this.value = value;
    }

    public boolean isComplete() {
        return hasText(value);
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(String issuedBy) {
        this.issuedBy = issuedBy;
    }

    public Boolean getUnknown() {
        return unknown;
    }

    public void setUnknown(Boolean unknown) {
        this.unknown = unknown;
    }

    public String getTypeOfTin() {
        return typeOfTin;
    }

    public void setTypeOfTin(String typeOfTin) {
        this.typeOfTin = typeOfTin;
    }

    private boolean hasText(String text) {
        return text != null && !text.isBlank();
    }
}
