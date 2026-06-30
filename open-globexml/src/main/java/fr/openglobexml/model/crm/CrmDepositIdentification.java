package fr.openglobexml.model.crm;

import java.time.LocalDate;

public class CrmDepositIdentification {

    private String declarantSiren;
    private String originalSubmittedFileName;
    private LocalDate fiscalYearStartDate;
    private LocalDate fiscalYearEndDate;
    private String messageRefId;

    public CrmDepositIdentification() {
    }

    public String getDeclarantSiren() {
        return declarantSiren;
    }

    public void setDeclarantSiren(String declarantSiren) {
        this.declarantSiren = declarantSiren;
    }

    public String getOriginalSubmittedFileName() {
        return originalSubmittedFileName;
    }

    public void setOriginalSubmittedFileName(String originalSubmittedFileName) {
        this.originalSubmittedFileName = originalSubmittedFileName;
    }

    public LocalDate getFiscalYearStartDate() {
        return fiscalYearStartDate;
    }

    public void setFiscalYearStartDate(LocalDate fiscalYearStartDate) {
        this.fiscalYearStartDate = fiscalYearStartDate;
    }

    public LocalDate getFiscalYearEndDate() {
        return fiscalYearEndDate;
    }

    public void setFiscalYearEndDate(LocalDate fiscalYearEndDate) {
        this.fiscalYearEndDate = fiscalYearEndDate;
    }

    public String getMessageRefId() {
        return messageRefId;
    }

    public void setMessageRefId(String messageRefId) {
        this.messageRefId = messageRefId;
    }
}
