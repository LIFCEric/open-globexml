package fr.openglobexml.model;

/**
 * Synthetic first-version election holder. TODO map each XSD election branch.
 */
public class EtrElection {

    private Boolean simplifiedReporting;
    private String electionDetails;

    public boolean hasAnyValue() {
        return simplifiedReporting != null || hasText(electionDetails);
    }

    public Boolean getSimplifiedReporting() {
        return simplifiedReporting;
    }

    public void setSimplifiedReporting(Boolean simplifiedReporting) {
        this.simplifiedReporting = simplifiedReporting;
    }

    public String getElectionDetails() {
        return electionDetails;
    }

    public void setElectionDetails(String electionDetails) {
        this.electionDetails = electionDetails;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
