package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Jurisdiction holding taxing rights for a JurisdictionSection.
 */
public class JurisdictionTaxingRight {

    private String jurisdictionName;
    private List<JurisdictionSubgroup> subgroups;
    private ReportDifference reportDifference;

    public JurisdictionTaxingRight() {
        this.subgroups = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return hasText(jurisdictionName)
                || hasValues(subgroups)
                || reportDifference != null && reportDifference.hasAnyValue();
    }

    public boolean isComplete() {
        return hasText(jurisdictionName)
                && (subgroups == null || subgroups.stream().allMatch(item -> item != null && item.isComplete()));
    }

    public String getJurisdictionName() {
        return jurisdictionName;
    }

    public void setJurisdictionName(String jurisdictionName) {
        this.jurisdictionName = jurisdictionName;
    }

    public List<JurisdictionSubgroup> getSubgroups() {
        return subgroups;
    }

    public void setSubgroups(List<JurisdictionSubgroup> subgroups) {
        this.subgroups = subgroups != null ? subgroups : new ArrayList<>();
    }

    public ReportDifference getReportDifference() {
        return reportDifference;
    }

    public void setReportDifference(ReportDifference reportDifference) {
        this.reportDifference = reportDifference;
    }

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
