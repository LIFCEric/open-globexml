package fr.openglobexml.model;

/**
 * Entite declarante de la declaration GIR.
 */
public class FilingEntity {

    // Roles utiles : GIR401 Ultimate Parent Entity, GIR402 Designated Filing Entity,
    // GIR403 Designated Local Entity, GIR404 Constituent Entity, GIR405 Other.
    private String name;
    private String tin;
    private String tinIssuedBy;
    private String tinType;
    private String residenceCountryCode;
    private String role;

    public FilingEntity() {
    }

    public boolean isComplete() {
        return hasText(name)
                && hasText(tin)
                && hasText(residenceCountryCode)
                && hasText(role);
    }

    public String getDisplayName() {
        if (hasText(name) && hasText(tin)) {
            return name + " (" + tin + ")";
        }
        if (hasText(name)) {
            return name;
        }
        if (hasText(tin)) {
            return tin;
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
        return tin;
    }

    public void setTin(String tin) {
        this.tin = tin;
    }

    public String getTinIssuedBy() {
        return tinIssuedBy;
    }

    public void setTinIssuedBy(String tinIssuedBy) {
        this.tinIssuedBy = tinIssuedBy;
    }

    public String getTinType() {
        return tinType;
    }

    public void setTinType(String tinType) {
        this.tinType = tinType;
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
}
