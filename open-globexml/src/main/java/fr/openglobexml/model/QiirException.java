package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdChoiceMapping;
import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Exception QIIR avec choix exclusif Art2.1.3 ou Art2.1.5.
 */
public class QiirException {

    public static final String RULE_ART_2_1_3 = "ART_2_1_3";
    public static final String RULE_ART_2_1_5 = "ART_2_1_5";

    @XsdChoiceMapping(description = "ExceptionRule choice: Art2.1.3 or Art2.1.5.")
    private String exceptionRule;

    @XsdElementMapping(name = "Art2.1.3", namespace = "urn:oecd:ties:globe:v2")
    private Boolean art213;

    @XsdElementMapping(name = "Art2.1.5", namespace = "urn:oecd:ties:globe:v2")
    private Boolean art215;

    @XsdElementMapping(name = "TIN", namespace = "urn:oecd:ties:globe:v2", required = true)
    private Tin tin;

    public QiirException() {
    }

    public boolean isComplete() {
        return hasExclusiveRule() && tin != null && tin.isComplete();
    }

    public boolean hasAnyValue() {
        return hasText(exceptionRule)
                || art213 != null
                || art215 != null
                || tin != null && (hasText(tin.getValue()) || hasText(tin.getIssuedBy()) || hasText(tin.getTypeOfTin()));
    }

    public boolean hasExclusiveRule() {
        boolean rule213 = Boolean.TRUE.equals(art213) || RULE_ART_2_1_3.equals(exceptionRule);
        boolean rule215 = Boolean.TRUE.equals(art215) || RULE_ART_2_1_5.equals(exceptionRule);
        return rule213 ^ rule215;
    }

    public boolean hasConflictingRules() {
        boolean rule213 = Boolean.TRUE.equals(art213) || RULE_ART_2_1_3.equals(exceptionRule);
        boolean rule215 = Boolean.TRUE.equals(art215) || RULE_ART_2_1_5.equals(exceptionRule);
        return rule213 && rule215;
    }

    public String getExceptionRule() {
        return exceptionRule;
    }

    public void setExceptionRule(String exceptionRule) {
        this.exceptionRule = exceptionRule;
    }

    public Boolean getArt213() {
        return art213;
    }

    public void setArt213(Boolean art213) {
        this.art213 = art213;
    }

    public Boolean getArt215() {
        return art215;
    }

    public void setArt215(Boolean art215) {
        this.art215 = art215;
    }

    public Tin getTin() {
        return tin;
    }

    public void setTin(Tin tin) {
        this.tin = tin;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
