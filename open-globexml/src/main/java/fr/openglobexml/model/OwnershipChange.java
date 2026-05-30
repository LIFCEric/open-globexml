package fr.openglobexml.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Changement de structure ou de detention pendant la periode.
 */
public class OwnershipChange {

    private LocalDate changeDate;
    private List<String> preGlobeStatuses;
    private List<PreOwnership> preOwnerships;

    public OwnershipChange() {
        this.preGlobeStatuses = new ArrayList<>();
        this.preOwnerships = new ArrayList<>();
    }

    public boolean isComplete() {
        return changeDate != null
                && hasValues(preGlobeStatuses)
                && preOwnerships.stream().allMatch(ownership -> ownership != null && ownership.isComplete());
    }

    public LocalDate getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(LocalDate changeDate) {
        this.changeDate = changeDate;
    }

    public List<String> getPreGlobeStatuses() {
        return preGlobeStatuses;
    }

    public void setPreGlobeStatuses(List<String> preGlobeStatuses) {
        this.preGlobeStatuses = preGlobeStatuses != null ? preGlobeStatuses : new ArrayList<>();
    }

    public List<PreOwnership> getPreOwnerships() {
        return preOwnerships;
    }

    public void setPreOwnerships(List<PreOwnership> preOwnerships) {
        this.preOwnerships = preOwnerships != null ? preOwnerships : new ArrayList<>();
    }

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }
}
