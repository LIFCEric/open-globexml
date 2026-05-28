package fr.openglobexml.model;

/**
 * Identification du declarant, du groupe et de la periode declaree.
 */
public class FilingInfo {

    private FilingEntity filingEntity;
    private AccountingInfo accountingInfo;
    private ReportingPeriod period;
    private String mneGroupName;
    private String additionalInfo;

    public FilingInfo() {
    }

    public boolean isComplete() {
        return filingEntity != null && filingEntity.isComplete()
                && accountingInfo != null && accountingInfo.isComplete()
                && period != null && period.isComplete()
                && hasText(mneGroupName);
    }

    public FilingEntity getFilingEntity() {
        return filingEntity;
    }

    public void setFilingEntity(FilingEntity filingEntity) {
        this.filingEntity = filingEntity;
    }

    public AccountingInfo getAccountingInfo() {
        return accountingInfo;
    }

    public void setAccountingInfo(AccountingInfo accountingInfo) {
        this.accountingInfo = accountingInfo;
    }

    public ReportingPeriod getPeriod() {
        return period;
    }

    public void setPeriod(ReportingPeriod period) {
        this.period = period;
    }

    public String getMneGroupName() {
        return mneGroupName;
    }

    public void setMneGroupName(String mneGroupName) {
        this.mneGroupName = mneGroupName;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
