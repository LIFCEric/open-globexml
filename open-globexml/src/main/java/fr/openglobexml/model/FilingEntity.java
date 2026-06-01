package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Entite declarante de la declaration GIR.
 */
@XsdElementMapping(
        name = "FilingCE",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/FilingInfo/FilingCE",
        required = true
)
public class FilingEntity {

    // Roles utiles : GIR401 Ultimate Parent Entity, GIR402 Designated Filing Entity,
    // GIR403 Designated Local Entity, GIR404 Constituent Entity, GIR405 Other.
    @XsdElementMapping(name = "Name", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String name;

    @XsdElementMapping(name = "TIN", namespace = "urn:oecd:ties:globe:v2", required = true)
    private Tin tin;

    @XsdElementMapping(name = "ResCountryCode", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String residenceCountryCode;

    @XsdElementMapping(name = "Role", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String role;

    public FilingEntity() {
    }

    public boolean isComplete() {
        return hasText(name)
                && tin != null && tin.isComplete()
                && hasText(residenceCountryCode)
                && hasText(role);
    }

    public String getDisplayName() {
        if (hasText(name) && hasText(getTin())) {
            return name + " (" + getTin() + ")";
        }
        if (hasText(name)) {
            return name;
        }
        if (hasText(getTin())) {
            return getTin();
        }
        return "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTin() {
        return tin != null ? tin.getValue() : null;
    }

    public void setTin(String tin) {
        ensureTin().setValue(tin);
    }

    public String getSirenOrIdsp() {
        return getTin();
    }

    public void setSirenOrIdsp(String sirenOrIdsp) {
        setTin(sirenOrIdsp);
    }

    public Tin getTinDetail() {
        return tin;
    }

    public void setTinDetail(Tin tin) {
        this.tin = tin;
    }

    public String getTinIssuedBy() {
        return tin != null ? tin.getIssuedBy() : null;
    }

    public void setTinIssuedBy(String tinIssuedBy) {
        ensureTin().setIssuedBy(tinIssuedBy);
    }

    public String getTinType() {
        return tin != null ? tin.getTypeOfTin() : null;
    }

    public void setTinType(String tinType) {
        ensureTin().setTypeOfTin(tinType);
    }

    public String getResidenceCountryCode() {
        return residenceCountryCode;
    }

    public void setResidenceCountryCode(String residenceCountryCode) {
        this.residenceCountryCode = residenceCountryCode;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private Tin ensureTin() {
        if (tin == null) {
            tin = new Tin();
        }
        return tin;
    }
}
