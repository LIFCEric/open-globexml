package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

import java.time.LocalDate;

/**
 * Periode fiscale couverte par la declaration.
 */
@XsdElementMapping(
        name = "Period",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/FilingInfo/Period",
        required = true
)
public class ReportingPeriod {

    @XsdElementMapping(name = "Start", namespace = "urn:oecd:ties:globe:v2", required = true)
    private LocalDate startDate;

    @XsdElementMapping(name = "End", namespace = "urn:oecd:ties:globe:v2", required = true)
    private LocalDate endDate;

    public ReportingPeriod() {
    }

    public boolean isComplete() {
        return startDate != null && endDate != null && isChronologicallyValid();
    }

    public boolean isChronologicallyValid() {
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
