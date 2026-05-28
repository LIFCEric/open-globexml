package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdAttributeMapping;
import fr.openglobexml.model.annotation.XsdElementMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Declaration complete GloBE Information Return.
 */
@XsdElementMapping(
        name = "GLOBE_OECD",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD",
        required = true
)
public class GlobeReturn {

    @XsdAttributeMapping(name = "version")
    private String version;

    @XsdElementMapping(
            name = "MessageSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/MessageSpec",
            required = true
    )
    private MessageSpec messageSpec;

    @XsdElementMapping(
            name = "FilingInfo",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo",
            required = true
    )
    private FilingInfo filingInfo;

    @XsdElementMapping(
            name = "GeneralSection",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/GeneralSection"
    )
    private GeneralSection generalSection;

    @XsdElementMapping(
            name = "Summary",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/Summary",
            repeatable = true
    )
    private List<Summary> summaries;

    @XsdElementMapping(
            name = "JurisdictionSection",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/JurisdictionSection",
            repeatable = true
    )
    private List<JurisdictionSection> jurisdictionSections;

    @XsdElementMapping(
            name = "UTPRAttribution",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/UTPRAttribution",
            repeatable = true
    )
    private List<UTPRAttribution> utprAttributions;

    public GlobeReturn() {
        this.summaries = new ArrayList<>();
        this.jurisdictionSections = new ArrayList<>();
        this.utprAttributions = new ArrayList<>();
    }

    public boolean isComplete() {
        return messageSpec != null && messageSpec.isComplete()
                && filingInfo != null && filingInfo.isComplete()
                && (generalSection == null || generalSection.isComplete())
                && summaries.stream().allMatch(summary -> summary != null && summary.isComplete())
                && jurisdictionSections.stream().allMatch(section -> section != null && section.isComplete())
                && utprAttributions.stream().allMatch(attribution -> attribution != null && attribution.isComplete());
    }

    public boolean hasJurisdictionSections() {
        return jurisdictionSections != null && !jurisdictionSections.isEmpty();
    }

    public boolean hasUtprAttributions() {
        return utprAttributions != null && !utprAttributions.isEmpty();
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public MessageSpec getMessageSpec() {
        return messageSpec;
    }

    public void setMessageSpec(MessageSpec messageSpec) {
        this.messageSpec = messageSpec;
    }

    public FilingInfo getFilingInfo() {
        return filingInfo;
    }

    public void setFilingInfo(FilingInfo filingInfo) {
        this.filingInfo = filingInfo;
    }

    public GeneralSection getGeneralSection() {
        return generalSection;
    }

    public void setGeneralSection(GeneralSection generalSection) {
        this.generalSection = generalSection;
    }

    public List<Summary> getSummaries() {
        return summaries;
    }

    public void setSummaries(List<Summary> summaries) {
        this.summaries = summaries != null ? summaries : new ArrayList<>();
    }

    public List<JurisdictionSection> getJurisdictionSections() {
        return jurisdictionSections;
    }

    public void setJurisdictionSections(List<JurisdictionSection> jurisdictionSections) {
        this.jurisdictionSections = jurisdictionSections != null ? jurisdictionSections : new ArrayList<>();
    }

    public List<UTPRAttribution> getUtprAttributions() {
        return utprAttributions;
    }

    public void setUtprAttributions(List<UTPRAttribution> utprAttributions) {
        this.utprAttributions = utprAttributions != null ? utprAttributions : new ArrayList<>();
    }

    /**
     * Legacy single-section accessor kept while the model moves to the repeatable XSD shape.
     */
    public UTPRAttribution getUtprAttribution() {
        return hasUtprAttributions() ? utprAttributions.get(0) : null;
    }

    /**
     * Legacy single-section mutator kept while the model moves to the repeatable XSD shape.
     */
    public void setUtprAttribution(UTPRAttribution utprAttribution) {
        this.utprAttributions.clear();
        if (utprAttribution != null) {
            this.utprAttributions.add(utprAttribution);
        }
    }
}
