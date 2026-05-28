package fr.openglobexml.model;

/**
 * Regimes de protection et exclusions applicables dans une juridiction.
 */
public class SafeHarbourAndExclusion {

    private String selectedSafeHarbour;
    private Boolean deMinimisElection;
    private Boolean transitionalCbcrSafeHarbour;
    private Boolean transitionalUtprSafeHarbour;
    private Boolean qdmttSafeHarbour;
    private Boolean initialPhaseOfInternationalActivity;

    public SafeHarbourAndExclusion() {
    }

    public boolean isComplete() {
        return deMinimisElection != null
                && transitionalCbcrSafeHarbour != null
                && transitionalUtprSafeHarbour != null
                && qdmttSafeHarbour != null
                && initialPhaseOfInternationalActivity != null;
    }

    public String getSelectedSafeHarbour() {
        return selectedSafeHarbour;
    }

    public void setSelectedSafeHarbour(String selectedSafeHarbour) {
        this.selectedSafeHarbour = selectedSafeHarbour;
    }

    public Boolean getDeMinimisElection() {
        return deMinimisElection;
    }

    public void setDeMinimisElection(Boolean deMinimisElection) {
        this.deMinimisElection = deMinimisElection;
    }

    public Boolean getTransitionalCbcrSafeHarbour() {
        return transitionalCbcrSafeHarbour;
    }

    public void setTransitionalCbcrSafeHarbour(Boolean transitionalCbcrSafeHarbour) {
        this.transitionalCbcrSafeHarbour = transitionalCbcrSafeHarbour;
    }

    public Boolean getTransitionalUtprSafeHarbour() {
        return transitionalUtprSafeHarbour;
    }

    public void setTransitionalUtprSafeHarbour(Boolean transitionalUtprSafeHarbour) {
        this.transitionalUtprSafeHarbour = transitionalUtprSafeHarbour;
    }

    public Boolean getQdmttSafeHarbour() {
        return qdmttSafeHarbour;
    }

    public void setQdmttSafeHarbour(Boolean qdmttSafeHarbour) {
        this.qdmttSafeHarbour = qdmttSafeHarbour;
    }

    public Boolean getInitialPhaseOfInternationalActivity() {
        return initialPhaseOfInternationalActivity;
    }

    public void setInitialPhaseOfInternationalActivity(Boolean initialPhaseOfInternationalActivity) {
        this.initialPhaseOfInternationalActivity = initialPhaseOfInternationalActivity;
    }
}
