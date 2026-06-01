package fr.openglobexml.model;

import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

/**
 * Identification du declarant, du groupe et de la periode declaree.
 */
@XsdTypeMapping(typeName = "FilingInfo", schemaFile = "GLOBEXML_v1.0.xsd")
@XsdElementMapping(
        name = "FilingInfo",
        namespace = "urn:oecd:ties:globe:v2",
        path = "/GLOBE_OECD/GLOBEBody/FilingInfo",
        required = true
)
public class FilingInfo {

    @XsdElementMapping(
            name = "DocSpec",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo/DocSpec",
            required = true
    )
    private DocSpec docSpec;

    @XsdElementMapping(
            name = "FilingCE",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo/FilingCE",
            required = true
    )
    private FilingEntity filingEntity;

    @XsdElementMapping(
            name = "AccountingInfo",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo/AccountingInfo",
            required = true
    )
    private AccountingInfo accountingInfo;

    @XsdElementMapping(
            name = "Period",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo/Period",
            required = true
    )
    private ReportingPeriod period;

    @XsdElementMapping(
            name = "NameMNE",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo/NameMNE",
            required = true
    )
    private String mneGroupName;

    @XsdElementMapping(
            name = "AdditionalInfo",
            namespace = "urn:oecd:ties:globe:v2",
            path = "/GLOBE_OECD/GLOBEBody/FilingInfo/AdditionalInfo"
    )
    private String additionalInfo;

    public FilingInfo() {
    }

    public boolean isComplete() {
        return docSpec != null && docSpec.isComplete()
                && filingEntity != null && filingEntity.isComplete()
                && accountingInfo != null && accountingInfo.isComplete()
                && period != null && period.isComplete()
                && hasText(mneGroupName);
    }

    public DocSpec getDocSpec() {
        return docSpec;
    }

    public void setDocSpec(DocSpec docSpec) {
        this.docSpec = docSpec;
    }

    public FilingEntity getFilingEntity() {
        return filingEntity;
    }

    public void setFilingEntity(FilingEntity filingEntity) {
        this.filingEntity = filingEntity;
    }

    public String getFilingEntitySirenOrIdsp() {
        FilingEntity entity = getFilingEntity();
        return entity != null ? entity.getSirenOrIdsp() : null;
    }

    public void setFilingEntitySirenOrIdsp(String sirenOrIdsp) {
        ensureFilingEntity().setSirenOrIdsp(sirenOrIdsp);
    }

    public AccountingInfo getAccountingInfo() {
        return accountingInfo;
    }

    public void setAccountingInfo(AccountingInfo accountingInfo) {
        this.accountingInfo = accountingInfo;
    }

    public ReportingPeriod getPeriod() {
        return period;
    }

    public void setPeriod(ReportingPeriod period) {
        this.period = period;
    }

    public String getMneGroupName() {
        return mneGroupName;
    }

    public void setMneGroupName(String mneGroupName) {
        this.mneGroupName = mneGroupName;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private FilingEntity ensureFilingEntity() {
        if (filingEntity == null) {
            filingEntity = new FilingEntity();
        }
        return filingEntity;
    }
}
