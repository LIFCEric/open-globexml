package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;

/**
 * Qualification QIIR applicable a une entite constitutive.
 */
public class Qiir {

    @XsdElementMapping(name = "POPE-IPE", namespace = "urn:oecd:ties:globe:v2", required = true)
    private String popeIpe;

    @XsdElementMapping(name = "Exception", namespace = "urn:oecd:ties:globe:v2")
    private QiirException exception;

    public Qiir() {
    }

    public boolean isComplete() {
        return hasText(popeIpe) && (exception == null || exception.isComplete());
    }

    public boolean hasAnyValue() {
        return hasText(popeIpe) || exception != null && exception.hasAnyValue();
    }

    public String getPopeIpe() {
        return popeIpe;
    }

    public void setPopeIpe(String popeIpe) {
        this.popeIpe = popeIpe;
    }

    public QiirException getException() {
        return exception;
    }

    public void setException(QiirException exception) {
        this.exception = exception;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
