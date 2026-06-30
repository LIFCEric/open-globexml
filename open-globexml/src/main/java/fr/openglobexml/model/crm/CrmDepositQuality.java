package fr.openglobexml.model.crm;

public class CrmDepositQuality {

    private CrmControlResult result = CrmControlResult.UNKNOWN;
    private CrmAnomalyDetails anomalyDetails;

    public CrmDepositQuality() {
    }

    public CrmControlResult getResult() {
        return result;
    }

    public void setResult(CrmControlResult result) {
        this.result = result != null ? result : CrmControlResult.UNKNOWN;
    }

    public CrmAnomalyDetails getAnomalyDetails() {
        return anomalyDetails;
    }

    public void setAnomalyDetails(CrmAnomalyDetails anomalyDetails) {
        this.anomalyDetails = anomalyDetails;
    }

    public boolean isAccepted() {
        return result == CrmControlResult.ACCEPTED;
    }

    public boolean isRejected() {
        return result == CrmControlResult.REJECTED;
    }

    public boolean hasAnomalies() {
        return anomalyDetails != null && anomalyDetails.hasAnomalies();
    }

    public int getEffectiveAnomalyCount() {
        return anomalyDetails != null ? anomalyDetails.getEffectiveAnomalyCount() : 0;
    }
}
