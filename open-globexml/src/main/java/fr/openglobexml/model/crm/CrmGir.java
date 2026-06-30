package fr.openglobexml.model.crm;

public class CrmGir {

    private CrmInfo information;
    private CrmDepositIdentification depositIdentification;
    private CrmDepositQuality depositQuality;

    public CrmGir() {
    }

    public CrmInfo getInformation() {
        return information;
    }

    public void setInformation(CrmInfo information) {
        this.information = information;
    }

    public CrmDepositIdentification getDepositIdentification() {
        return depositIdentification;
    }

    public void setDepositIdentification(CrmDepositIdentification depositIdentification) {
        this.depositIdentification = depositIdentification;
    }

    public CrmDepositQuality getDepositQuality() {
        return depositQuality;
    }

    public void setDepositQuality(CrmDepositQuality depositQuality) {
        this.depositQuality = depositQuality;
    }

    public boolean isAccepted() {
        return depositQuality != null && depositQuality.isAccepted();
    }

    public boolean isRejected() {
        return depositQuality != null && depositQuality.isRejected();
    }

    public boolean hasAnomalies() {
        return depositQuality != null && depositQuality.hasAnomalies();
    }

    public int getEffectiveAnomalyCount() {
        return depositQuality != null ? depositQuality.getEffectiveAnomalyCount() : 0;
    }
}
