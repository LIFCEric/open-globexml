package fr.openglobexml.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Changement de structure ou de detention pendant la periode.
 */
public class OwnershipChange {

    private LocalDate changeDate;
    private String entityName;
    private String entityTin;
    private List<String> preGlobeStatuses;
    private List<String> postGlobeStatuses;
    private BigDecimal preOwnershipPercentage;
    private BigDecimal postOwnershipPercentage;

    public OwnershipChange() {
        this.preGlobeStatuses = new ArrayList<>();
        this.postGlobeStatuses = new ArrayList<>();
    }

    public boolean isComplete() {
        return changeDate != null && (hasText(entityName) || hasText(entityTin));
    }

    public LocalDate getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(LocalDate changeDate) {
        this.changeDate = changeDate;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getEntityTin() {
        return entityTin;
    }

    public void setEntityTin(String entityTin) {
        this.entityTin = entityTin;
    }

    public List<String> getPreGlobeStatuses() {
        return preGlobeStatuses;
    }

    public void setPreGlobeStatuses(List<String> preGlobeStatuses) {
        this.preGlobeStatuses = preGlobeStatuses != null ? preGlobeStatuses : new ArrayList<>();
    }

    public List<String> getPostGlobeStatuses() {
        return postGlobeStatuses;
    }

    public void setPostGlobeStatuses(List<String> postGlobeStatuses) {
        this.postGlobeStatuses = postGlobeStatuses != null ? postGlobeStatuses : new ArrayList<>();
    }

    public BigDecimal getPreOwnershipPercentage() {
        return preOwnershipPercentage;
    }

    public void setPreOwnershipPercentage(BigDecimal preOwnershipPercentage) {
        this.preOwnershipPercentage = preOwnershipPercentage;
    }

    public BigDecimal getPostOwnershipPercentage() {
        return postOwnershipPercentage;
    }

    public void setPostOwnershipPercentage(BigDecimal postOwnershipPercentage) {
        this.postOwnershipPercentage = postOwnershipPercentage;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
