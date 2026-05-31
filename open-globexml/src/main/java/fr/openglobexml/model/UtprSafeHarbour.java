package fr.openglobexml.model;

import java.math.BigDecimal;

/**
 * UTPR Safe Harbour percentage.
 */
public class UtprSafeHarbour {

    private BigDecimal citRate;

    public boolean hasAnyValue() {
        return citRate != null;
    }

    public BigDecimal getCitRate() {
        return citRate;
    }

    public void setCitRate(BigDecimal citRate) {
        this.citRate = citRate;
    }
}
