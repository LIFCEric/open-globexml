package fr.openglobexml.model;

import java.time.LocalDate;

/**
 * Periode fiscale couverte par la declaration.
 */
public class ReportingPeriod {

    private LocalDate startDate;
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
