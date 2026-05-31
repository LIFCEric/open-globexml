package fr.openglobexml.model;

/**
 * One ETR entry under GLoBETax.
 */
public class Etr {

    private JurisdictionSubgroup subgroup;
    private EtrStatus etrStatus;
    private EtrElection election;

    public boolean hasAnyValue() {
        return subgroup != null && subgroup.hasAnyValue()
                || etrStatus != null && etrStatus.hasAnyValue()
                || election != null && election.hasAnyValue();
    }

    public JurisdictionSubgroup getSubgroup() {
        return subgroup;
    }

    public void setSubgroup(JurisdictionSubgroup subgroup) {
        this.subgroup = subgroup;
    }

    public EtrStatus getEtrStatus() {
        return etrStatus;
    }

    public void setEtrStatus(EtrStatus etrStatus) {
        this.etrStatus = etrStatus;
    }

    public EtrElection getElection() {
        return election;
    }

    public void setElection(EtrElection election) {
        this.election = election;
    }
}
