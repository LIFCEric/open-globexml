package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * XSD-aligned holder for GLoBETax.
 */
public class GlobeTax {

    private List<Etr> etrs;
    private InitialInternationalActivity initialInternationalActivity;

    public GlobeTax() {
        this.etrs = new ArrayList<>();
    }

    public boolean hasAnyValue() {
        return etrs != null && !etrs.isEmpty()
                || initialInternationalActivity != null && initialInternationalActivity.hasAnyValue();
    }

    public List<Etr> getEtrs() {
        return etrs;
    }

    public void setEtrs(List<Etr> etrs) {
        this.etrs = etrs != null ? etrs : new ArrayList<>();
    }

    public InitialInternationalActivity getInitialInternationalActivity() {
        return initialInternationalActivity;
    }

    public void setInitialInternationalActivity(InitialInternationalActivity initialInternationalActivity) {
        this.initialInternationalActivity = initialInternationalActivity;
    }
}
