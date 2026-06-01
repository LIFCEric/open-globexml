package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Jurisdiction holding taxing rights in a Summary block.
 */
public class SummaryTaxingRight {

    @XsdElementMapping(
            name = "JurisdictionName",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary/JurWithTaxingRights/JurisdictionName"
    )
    private String jurisdictionName;

    @XsdElementMapping(
            name = "DiffDomesticTut",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary/JurWithTaxingRights/DiffDomesticTut"
    )
    private String diffDomesticTut;

    public SummaryTaxingRight() {
    }

    public SummaryTaxingRight(String jurisdictionName) {
        this.jurisdictionName = jurisdictionName;
    }

    public boolean hasAnyValue() {
        return hasText(jurisdictionName) || hasText(diffDomesticTut);
    }

    public boolean isComplete() {
        return hasText(jurisdictionName);
    }

    public String getJurisdictionName() {
        return jurisdictionName;
    }

    public void setJurisdictionName(String jurisdictionName) {
        this.jurisdictionName = jurisdictionName;
    }

    public String getDiffDomesticTut() {
        return diffDomesticTut;
    }

    public void setDiffDomesticTut(String diffDomesticTut) {
        this.diffDomesticTut = diffDomesticTut;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
