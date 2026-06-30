package fr.openglobexml.service.crm;

import fr.openglobexml.model.crm.CrmGir;

import java.util.ArrayList;
import java.util.List;

public class CrmImportResult {

    private boolean success;
    private CrmGir crm;
    private List<String> messages = new ArrayList<>();
    private String originalFileName;

    public CrmImportResult() {
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public CrmGir getCrm() {
        return crm;
    }

    public void setCrm(CrmGir crm) {
        this.crm = crm;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messages) {
        this.messages = messages != null ? messages : new ArrayList<>();
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public void addMessage(String message) {
        if (message != null && !message.isBlank()) {
            messages.add(message);
        }
    }
}
