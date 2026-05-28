package fr.openglobexml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Entite constitutive ou membre de JV Group.
 */
public class ConstituentEntity {

    private EntityIdentification identification;
    private List<Ownership> ownerships;
    private String qiirStatus;
    private String qutprStatus;
    private String additionalInfo;

    public ConstituentEntity() {
        this.ownerships = new ArrayList<>();
    }

    public boolean isComplete() {
        return identification != null && identification.isComplete()
                && ownerships.stream().allMatch(ownership -> ownership != null && ownership.isComplete());
    }

    public String getDisplayName() {
        return identification != null ? identification.getDisplayName() : "";
    }

    public EntityIdentification getIdentification() {
        return identification;
    }

    public void setIdentification(EntityIdentification identification) {
        this.identification = identification;
    }

    public List<Ownership> getOwnerships() {
        return ownerships;
    }

    public void setOwnerships(List<Ownership> ownerships) {
        this.ownerships = ownerships != null ? ownerships : new ArrayList<>();
    }

    public String getQiirStatus() {
        return qiirStatus;
    }

    public void setQiirStatus(String qiirStatus) {
        this.qiirStatus = qiirStatus;
    }

    public String getQutprStatus() {
        return qutprStatus;
    }

    public void setQutprStatus(String qutprStatus) {
        this.qutprStatus = qutprStatus;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }
}
