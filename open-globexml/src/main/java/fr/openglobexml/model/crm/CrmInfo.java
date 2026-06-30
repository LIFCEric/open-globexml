package fr.openglobexml.model.crm;

import java.time.LocalDateTime;

public class CrmInfo {

    private LocalDateTime crmDate;
    private String crmName;

    public CrmInfo() {
    }

    public LocalDateTime getCrmDate() {
        return crmDate;
    }

    public void setCrmDate(LocalDateTime crmDate) {
        this.crmDate = crmDate;
    }

    public String getCrmName() {
        return crmName;
    }

    public void setCrmName(String crmName) {
        this.crmName = crmName;
    }
}
