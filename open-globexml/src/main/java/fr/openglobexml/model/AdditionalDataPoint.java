package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.math.BigDecimal;

/**
 * Optional extensibility data point available on GIR sections.
 */
@XsdTypeMapping(typeName = "AdditionalDataPointType", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(name = "AdditionalDataPoint", namespace = "urn:oecd:ties:globe:v2")
public class AdditionalDataPoint {

    @XsdElementMapping(name = "Description", namespace = "urn:oecd:ties:globe:v2")
    private String description;

    @XsdElementMapping(name = "Amount", namespace = "urn:oecd:ties:globe:v2")
    private BigDecimal amount;

    @XsdElementMapping(name = "Percentage", namespace = "urn:oecd:ties:globe:v2")
    private BigDecimal percentage;

    @XsdElementMapping(name = "Text", namespace = "urn:oecd:ties:globe:v2")
    private String text;

    @XsdElementMapping(name = "Boolean", namespace = "urn:oecd:ties:globe:v2")
    private Boolean booleanValue;

    public AdditionalDataPoint() {
    }

    public boolean isComplete() {
        return hasAnyValue();
    }

    public boolean hasAnyValue() {
        return hasText(description)
                || amount != null
                || percentage != null
                || hasText(text)
                || booleanValue != null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Boolean getBooleanValue() {
        return booleanValue;
    }

    public void setBooleanValue(Boolean booleanValue) {
        this.booleanValue = booleanValue;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
