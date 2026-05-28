package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Entite constitutive ou membre de JV Group.
 */
@XsdElementMapping(
        name = "CE",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE",
        repeatable = true
)
public class ConstituentEntity {

    @XsdElementMapping(name = "ID", namespace = "urn:oecd:ties:globe:v2", required = true)
    private EntityIdentification identification;

    @XsdElementMapping(name = "Ownership", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<Ownership> ownerships;

    // TODO verify exact XSD mapping for QIIR before modelling its nested Exception choice.
    private String qiirStatus;

    // TODO verify exact XSD mapping for QUTPR Art9.3/AggOwnership/UPEOwnership.
    private String qutprStatus;

    // TODO verify exact XSD mapping: CE has no direct AdditionalInfo element.
    private String additionalInfo;

    public ConstituentEntity() {
        this.ownerships = new ArrayList<>();
    }

    public boolean isComplete() {
        return identification != null && identification.isComplete()
                && ownerships != null && !ownerships.isEmpty()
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
