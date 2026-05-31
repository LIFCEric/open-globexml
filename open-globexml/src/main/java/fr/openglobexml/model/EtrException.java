package fr.openglobexml.model;

/**
 * ETRException alternatives.
 */
public class EtrException {

    private DeMinimisSimplifiedNmceCalculation deMinimisSimplifiedNmceCalculation;
    private TransitionalCbcrSafeHarbour transitionalCbcrSafeHarbour;
    private UtprSafeHarbour utprSafeHarbour;

    public boolean hasAnyValue() {
        return deMinimisSimplifiedNmceCalculation != null
                && deMinimisSimplifiedNmceCalculation.hasAnyValue()
                || transitionalCbcrSafeHarbour != null && transitionalCbcrSafeHarbour.hasAnyValue()
                || utprSafeHarbour != null && utprSafeHarbour.hasAnyValue();
    }

    public DeMinimisSimplifiedNmceCalculation getDeMinimisSimplifiedNmceCalculation() {
        return deMinimisSimplifiedNmceCalculation;
    }

    public void setDeMinimisSimplifiedNmceCalculation(
            DeMinimisSimplifiedNmceCalculation deMinimisSimplifiedNmceCalculation) {
        this.deMinimisSimplifiedNmceCalculation = deMinimisSimplifiedNmceCalculation;
    }

    public TransitionalCbcrSafeHarbour getTransitionalCbcrSafeHarbour() {
        return transitionalCbcrSafeHarbour;
    }

    public void setTransitionalCbcrSafeHarbour(TransitionalCbcrSafeHarbour transitionalCbcrSafeHarbour) {
        this.transitionalCbcrSafeHarbour = transitionalCbcrSafeHarbour;
    }

    public UtprSafeHarbour getUtprSafeHarbour() {
        return utprSafeHarbour;
    }

    public void setUtprSafeHarbour(UtprSafeHarbour utprSafeHarbour) {
        this.utprSafeHarbour = utprSafeHarbour;
    }
}
