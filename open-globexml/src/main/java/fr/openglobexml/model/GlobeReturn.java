package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Declaration complete GloBE Information Return.
 */
public class GlobeReturn {

    private MessageSpec messageSpec;
    private FilingInfo filingInfo;
    private GeneralSection generalSection;
    private List<Summary> summaries;
    private List<JurisdictionSection> jurisdictionSections;
    private UTPRAttribution utprAttribution;

    public GlobeReturn() {
        this.summaries = new ArrayList<>();
        this.jurisdictionSections = new ArrayList<>();
    }

    public boolean isComplete() {
        return messageSpec != null && messageSpec.isComplete()
                && filingInfo != null && filingInfo.isComplete()
                && generalSection != null && generalSection.isComplete()
                && summaries != null && !summaries.isEmpty()
                && summaries.stream().allMatch(summary -> summary != null && summary.isComplete())
                && hasJurisdictionSections()
                && jurisdictionSections.stream().allMatch(section -> section != null && section.isComplete())
                && (utprAttribution == null || utprAttribution.isComplete());
    }

    public boolean hasJurisdictionSections() {
        return jurisdictionSections != null && !jurisdictionSections.isEmpty();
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

    public UTPRAttribution getUtprAttribution() {
        return utprAttribution;
    }

    public void setUtprAttribution(UTPRAttribution utprAttribution) {
        this.utprAttribution = utprAttribution;
    }
}
