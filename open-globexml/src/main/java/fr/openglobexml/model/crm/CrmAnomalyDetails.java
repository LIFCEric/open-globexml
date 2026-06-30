package fr.openglobexml.model.crm;

import java.util.ArrayList;
import java.util.List;

public class CrmAnomalyDetails {

    private int anomalyCount;
    private List<CrmAnomaly> anomalies = new ArrayList<>();

    public CrmAnomalyDetails() {
    }

    public int getAnomalyCount() {
        return anomalyCount;
    }

    public void setAnomalyCount(int anomalyCount) {
        this.anomalyCount = Math.max(0, anomalyCount);
    }

    public List<CrmAnomaly> getAnomalies() {
        return anomalies;
    }

    public void setAnomalies(List<CrmAnomaly> anomalies) {
        this.anomalies = anomalies != null ? anomalies : new ArrayList<>();
    }

    public boolean hasAnomalies() {
        return getEffectiveAnomalyCount() > 0;
    }

    public int getEffectiveAnomalyCount() {
        if (anomalyCount > 0) {
            return anomalyCount;
        }
        return anomalies != null ? anomalies.size() : 0;
    }
}
