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

    @XsdElementMapping(name = "OwnershipChange", namespace = "urn:oecd:ties:globe:v2", repeatable = true)
    private List<OwnershipChange> ownershipChanges;

    @XsdElementMapping(name = "Ownership", namespace = "urn:oecd:ties:globe:v2", required = true, repeatable = true)
    private List<Ownership> ownerships;

    @XsdElementMapping(name = "QIIR", namespace = "urn:oecd:ties:globe:v2")
    private Qiir qiir;

    @XsdElementMapping(name = "QUTPR", namespace = "urn:oecd:ties:globe:v2")
    private Qutpr qutpr;

    // TODO verify exact XSD mapping: CE has no direct AdditionalInfo element.
    private String additionalInfo;

    public ConstituentEntity() {
        this.ownershipChanges = new ArrayList<>();
        this.ownerships = new ArrayList<>();
    }

    public boolean isComplete() {
        return identification != null && identification.isComplete()
                && ownershipChanges.stream().allMatch(change -> change != null && change.isComplete())
                && ownerships != null && !ownerships.isEmpty()
                && ownerships.stream().allMatch(ownership -> ownership != null && ownership.isComplete())
                && (qiir == null || qiir.isComplete())
                && (qutpr == null || qutpr.isComplete());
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

    public List<OwnershipChange> getOwnershipChanges() {
        return ownershipChanges;
    }

    public void setOwnershipChanges(List<OwnershipChange> ownershipChanges) {
        this.ownershipChanges = ownershipChanges != null ? ownershipChanges : new ArrayList<>();
    }

    public List<Ownership> getOwnerships() {
        return ownerships;
    }

    public void setOwnerships(List<Ownership> ownerships) {
        this.ownerships = ownerships != null ? ownerships : new ArrayList<>();
    }

    public Qiir getQiir() {
        return qiir;
    }

    public void setQiir(Qiir qiir) {
        this.qiir = qiir;
    }

    public Qutpr getQutpr() {
        return qutpr;
    }

    public void setQutpr(Qutpr qutpr) {
        this.qutpr = qutpr;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }
}
