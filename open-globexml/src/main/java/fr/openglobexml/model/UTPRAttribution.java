package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Attribution de l'impot complementaire au titre de la RBII / UTPR.
 */
public class UTPRAttribution {

    private List<String> recipientJurisdictionCodes;
    private List<UtprAttributionLine> attributionLines;
    private String additionalInfo;

    public UTPRAttribution() {
        this.recipientJurisdictionCodes = new ArrayList<>();
        this.attributionLines = new ArrayList<>();
    }

    public boolean isComplete() {
        return recipientJurisdictionCodes != null && !recipientJurisdictionCodes.isEmpty()
                && hasAttributionLines()
                && attributionLines.stream().allMatch(line -> line != null && line.isComplete());
    }

    public boolean hasAttributionLines() {
        return attributionLines != null && !attributionLines.isEmpty();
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
}
