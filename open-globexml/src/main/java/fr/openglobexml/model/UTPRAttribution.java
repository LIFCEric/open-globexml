package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Attribution de l'impot complementaire au titre de la RBII / UTPR.
 */
@XsdTypeMapping(typeName = "UTPRAttributionType", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(
        name = "UTPRAttribution",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/UTPRAttribution",
        repeatable = true
)
public class UTPRAttribution {

    @XsdElementMapping(
            name = "DocSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/UTPRAttribution/DocSpec",
            required = true
    )
    private DocSpec docSpec;

    @XsdElementMapping(name = "RecJurCode", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<String> recipientJurisdictionCodes;

    @XsdElementMapping(name = "Attribution", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<UtprAttributionLine> attributionLines;

    // TODO verify exact XSD mapping: use AdditionalDataPoint for XML export.
    private String additionalInfo;

    @XsdElementMapping(name = "AdditionalDataPoint", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<AdditionalDataPoint> additionalDataPoints;

    public UTPRAttribution() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.attributionLines = new ArrayList<>();
        this.additionalDataPoints = new ArrayList<>();
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
                && hasAttributionLines()
                && attributionLines.stream().allMatch(line -> line != null && line.isComplete())
                && additionalDataPoints.stream().allMatch(point -> point != null && point.isComplete());
    }

    public boolean hasAttributionLines() {
        return attributionLines != null && !attributionLines.isEmpty();
    }

    public DocSpec getDocSpec() {
        return docSpec;
    }

    public void setDocSpec(DocSpec docSpec) {
        this.docSpec = docSpec;
    }

    public List<String> getRecipientJurisdictionCodes() {
        return recipientJurisdictionCodes;
    }

    public void setRecipientJurisdictionCodes(List<String> recipientJurisdictionCodes) {
        this.recipientJurisdictionCodes = recipientJurisdictionCodes != null ? recipientJurisdictionCodes : new ArrayList<>();
    }

    public List<UtprAttributionLine> getAttributionLines() {
        return attributionLines;
    }

    public void setAttributionLines(List<UtprAttributionLine> attributionLines) {
        this.attributionLines = attributionLines != null ? attributionLines : new ArrayList<>();
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    public List<AdditionalDataPoint> getAdditionalDataPoints() {
        return additionalDataPoints;
    }

    public void setAdditionalDataPoints(List<AdditionalDataPoint> additionalDataPoints) {
        this.additionalDataPoints = additionalDataPoints != null ? additionalDataPoints : new ArrayList<>();
    }
}
