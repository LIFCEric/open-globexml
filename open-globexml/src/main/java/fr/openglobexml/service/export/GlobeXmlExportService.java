package fr.openglobexml.service.export;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.AdditionalDataPoint;
import fr.openglobexml.model.AdjustedCoveredTaxDifference;
import fr.openglobexml.model.ConstituentEntity;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.DeMinimisSimplifiedNmceCalculation;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.Etr;
import fr.openglobexml.model.EtrComputation;
import fr.openglobexml.model.EtrElection;
import fr.openglobexml.model.EtrException;
import fr.openglobexml.model.EtrStatus;
import fr.openglobexml.model.ExcludedEntity;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.IirAllocation;
import fr.openglobexml.model.InitialInternationalActivity;
import fr.openglobexml.model.InitialInternationalActivityJurisdiction;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.JurisdictionSubgroup;
import fr.openglobexml.model.JurisdictionTaxingRight;
import fr.openglobexml.model.LowTaxConstituentEntity;
import fr.openglobexml.model.LowTaxJurisdiction;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.Ownership;
import fr.openglobexml.model.OwnershipChange;
import fr.openglobexml.model.ParentEntityAllocation;
import fr.openglobexml.model.PreOwnership;
import fr.openglobexml.model.Qiir;
import fr.openglobexml.model.QiirException;
import fr.openglobexml.model.Qutpr;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.ReportDifference;
import fr.openglobexml.model.SafeHarbourAndExclusion;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.SummaryTaxingRight;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.TopUpTaxComputation;
import fr.openglobexml.model.TransitionalCbcrSafeHarbour;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.model.Upe;
import fr.openglobexml.model.UtprAttributionLine;
import fr.openglobexml.model.UtprJurisdiction;
import fr.openglobexml.model.UtprSafeHarbour;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Builds an OECD GloBE/GIR XML document from the current in-memory draft.
 */
public class GlobeXmlExportService {

    private static final String GLOBE_NS = "urn:oecd:ties:globe:v2";
    private static final String STF_NS = "urn:oecd:ties:globestf:v5";
    private static final String ISO_NS = "urn:oecd:ties:isoglobetypes:v1";
    private static final String NO_TIN_VALUE = "NOTIN";
    private static final String NO_TIN_TYPE = "GIR3004";
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final JurisdictionSectionFacadeCanonicalizationService facadeCanonicalizationService;

    public GlobeXmlExportService() {
        this(new JurisdictionSectionFacadeCanonicalizationService());
    }

    public GlobeXmlExportService(JurisdictionSectionFacadeCanonicalizationService facadeCanonicalizationService) {
        this.facadeCanonicalizationService = facadeCanonicalizationService;
    }

    public String exportToXml(GlobeReturn draft) {
        if (draft == null) {
            throw new IllegalArgumentException("Le brouillon GloBE est obligatoire pour generer l'export XML.");
        }
        facadeCanonicalizationService.canonicalize(draft);

        try {
            Document document = newDocument();
            Element root = globeElement(document, "GLOBE_OECD");
            root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns", GLOBE_NS);
            root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:stf", STF_NS);
            root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:iso", ISO_NS);
            addAttribute(root, "version", draft.getVersion());
            document.appendChild(root);

            appendMessageSpec(root, draft.getMessageSpec());

            Element body = globeElement(document, "GLOBEBody");
            root.appendChild(body);
            appendFilingInfo(body, draft.getFilingInfo());
            appendGeneralSectionIfNeeded(body, draft.getGeneralSection());
            appendSummaries(body, draft.getSummaries());
            appendJurisdictionSections(body, draft.getJurisdictionSections());
            appendUtprAttributions(body, draft.getUtprAttributions());

            return toXml(document);
        } catch (ParserConfigurationException | TransformerException exception) {
            throw new IllegalStateException("Impossible de generer le document XML GIR.", exception);
        }
    }

    public byte[] exportToUtf8Bytes(GlobeReturn draft) {
        return exportToXml(draft).getBytes(StandardCharsets.UTF_8);
    }

    private Document newDocument() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        return factory.newDocumentBuilder().newDocument();
    }

    private String toXml(Document document) throws TransformerException {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        setTransformerAttribute(factory, XMLConstants.ACCESS_EXTERNAL_DTD, "");
        setTransformerAttribute(factory, XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.METHOD, "xml");
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        try {
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        } catch (IllegalArgumentException ignored) {
            // Transformer implementations may ignore this non-standard indentation hint.
        }

        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));
        return writer.toString();
    }

    private void setTransformerAttribute(TransformerFactory factory, String name, String value)
            throws TransformerConfigurationException {
        try {
            factory.setAttribute(name, value);
        } catch (IllegalArgumentException ignored) {
            // Older providers may not expose the JAXP external-access attributes.
        }
    }

    private void appendMessageSpec(Element parent, MessageSpec messageSpec) {
        if (messageSpec == null) {
            return;
        }
        Element messageSpecElement = appendChild(parent, "MessageSpec");
        appendText(messageSpecElement, "SendingEntityIN", messageSpec.getSendingEntityIn());
        appendText(messageSpecElement, "TransmittingCountry", messageSpec.getTransmittingCountry());
        appendText(messageSpecElement, "ReceivingCountry", messageSpec.getReceivingCountry());
        appendText(messageSpecElement, "MessageType", messageSpec.getMessageType());
        appendText(messageSpecElement, "Warning", messageSpec.getWarning());
        appendText(messageSpecElement, "Contact", messageSpec.getContact());
        appendText(messageSpecElement, "MessageRefId", messageSpec.getMessageRefId());
        appendText(messageSpecElement, "MessageTypeIndic", messageSpec.getMessageTypeIndic());
        appendText(messageSpecElement, "ReportingPeriod", formatDate(messageSpec.getReportingPeriod()));
        appendText(messageSpecElement, "Timestamp", formatDateTime(messageSpec.getTimestamp()));
    }

    private void appendFilingInfo(Element parent, FilingInfo filingInfo) {
        if (filingInfo == null) {
            return;
        }
        Element filingInfoElement = appendChild(parent, "FilingInfo");
        appendFilingEntity(filingInfoElement, filingInfo.getFilingEntity());
        appendAccountingInfo(filingInfoElement, filingInfo.getAccountingInfo());
        appendReportingPeriod(filingInfoElement, filingInfo.getPeriod());
        appendText(filingInfoElement, "NameMNE", filingInfo.getMneGroupName());
        appendText(filingInfoElement, "AdditionalInfo", filingInfo.getAdditionalInfo());
        appendDocSpec(filingInfoElement, filingInfo.getDocSpec());
    }

    private void appendFilingEntity(Element parent, FilingEntity filingEntity) {
        if (filingEntity == null) {
            return;
        }
        Element filingCe = appendChild(parent, "FilingCE");
        appendText(filingCe, "ResCountryCode", filingEntity.getResidenceCountryCode());
        appendText(filingCe, "Name", filingEntity.getName());
        appendTin(filingCe, "TIN", filingEntity.getTinDetail());
        appendText(filingCe, "Role", filingEntity.getRole());
    }

    private void appendAccountingInfo(Element parent, AccountingInfo accountingInfo) {
        if (accountingInfo == null) {
            return;
        }
        Element accountingInfoElement = appendChild(parent, "AccountingInfo");
        appendText(accountingInfoElement, "CFSofUPE", accountingInfo.getConsolidatedFinancialStatementType());
        appendText(accountingInfoElement, "FAS", accountingInfo.getFinancialAccountingStandard());
        appendText(accountingInfoElement, "Currency", accountingInfo.getCurrencyCode());
    }

    private void appendReportingPeriod(Element parent, ReportingPeriod period) {
        if (period == null) {
            return;
        }
        Element periodElement = appendChild(parent, "Period");
        appendText(periodElement, "Start", formatDate(period.getStartDate()));
        appendText(periodElement, "End", formatDate(period.getEndDate()));
    }

    private void appendGeneralSectionIfNeeded(Element parent, GeneralSection generalSection) {
        if (!hasGeneralSectionData(generalSection)) {
            return;
        }
        Element section = appendChild(parent, "GeneralSection");
        appendTextValues(section, "RecJurCode", generalSection.getRecipientJurisdictionCodes());
        appendCorporateStructure(section, generalSection);
        appendAdditionalDataPoints(section, generalSection.getAdditionalDataPoints(), generalSection.getAdditionalInfo());
        appendDocSpec(section, generalSection.getDocSpec());
    }

    private void appendCorporateStructure(Element parent, GeneralSection generalSection) {
        Element corporateStructure = appendChild(parent, "CorporateStructure");
        if (generalSection == null) {
            return;
        }
        appendUpeList(corporateStructure, generalSection.getUltimateParentEntities());
        appendConstituentEntities(corporateStructure, generalSection.getConstituentEntities());
        appendExcludedEntities(corporateStructure, generalSection.getExcludedEntities());
        appendText(corporateStructure, "UnreportChangeCorpStr",
                formatBoolean(generalSection.getUnreportedChangesInCorporateStructure()));
    }

    private void appendUpeList(Element parent, List<Upe> entities) {
        if (entities == null) {
            return;
        }
        for (Upe entity : entities) {
            if (entity == null || !hasUpeData(entity)) {
                continue;
            }
            Element upe = appendChild(parent, "UPE");
            if (Boolean.TRUE.equals(entity.getExcludedEntity())) {
                Element excludedUpe = appendChild(upe, "ExcludedUPE");
                appendText(excludedUpe, "ExcludedUPEStatus", entity.getExcludedUpeStatus());
                appendText(excludedUpe, "Art10.3.5", entity.getArticle1035JurisdictionCode());
                appendEntityIdentification(excludedUpe, entity.getIdentification());
            } else {
                Element otherUpe = appendChild(upe, "OtherUPE");
                appendEntityIdentification(otherUpe, entity.getIdentification());
                appendText(otherUpe, "Art10.3.5", entity.getArticle1035JurisdictionCode());
            }
        }
    }

    private void appendEntityIdentification(Element parent, EntityIdentification identification) {
        if (identification == null) {
            return;
        }
        Element id = appendChild(parent, "ID");
        appendText(id, "Name", identification.getName());
        appendTextValues(id, "ResCountryCode", identification.getResidenceCountryCodes());
        appendTinValues(id, "TIN", identification.getTins());
        appendTextValues(id, "Rules", identification.getRules());
        appendTextValues(id, "GlobeStatus", identification.getGlobeStatuses());
    }

    private void appendConstituentEntities(Element parent, List<ConstituentEntity> entities) {
        if (entities == null) {
            return;
        }
        for (ConstituentEntity entity : entities) {
            if (entity == null || !hasConstituentEntityData(entity)) {
                continue;
            }
            Element ce = appendChild(parent, "CE");
            appendEntityIdentification(ce, entity.getIdentification());
            appendOwnershipChanges(ce, entity.getOwnershipChanges());
            appendOwnerships(ce, entity.getOwnerships());
            appendQiir(ce, entity.getQiir());
            appendQutpr(ce, entity.getQutpr());
        }
    }

    private void appendOwnershipChanges(Element parent, List<OwnershipChange> changes) {
        if (changes == null) {
            return;
        }
        for (OwnershipChange change : changes) {
            if (change == null || !hasOwnershipChangeData(change)) {
                continue;
            }
            Element changeElement = appendChild(parent, "OwnershipChange");
            appendText(changeElement, "ChangeDate", formatDate(change.getChangeDate()));
            appendTextValues(changeElement, "PreGlobeStatus", change.getPreGlobeStatuses());
            appendPreOwnerships(changeElement, change.getPreOwnerships());
        }
    }

    private void appendPreOwnerships(Element parent, List<PreOwnership> ownerships) {
        if (ownerships == null) {
            return;
        }
        for (PreOwnership ownership : ownerships) {
            if (ownership == null || !hasPreOwnershipData(ownership)) {
                continue;
            }
            Element ownershipElement = appendChild(parent, "PreOwnership");
            appendText(ownershipElement, "OwnershipType", ownership.getOwnershipType());
            appendTin(ownershipElement, "TIN", ownership.getTin());
            appendText(ownershipElement, "PreOwnershipPercentage",
                    formatPercentage(ownership.getPreOwnershipPercentage()));
        }
    }

    private void appendOwnerships(Element parent, List<Ownership> ownerships) {
        if (ownerships == null) {
            return;
        }
        for (Ownership ownership : ownerships) {
            if (ownership == null || !hasOwnershipData(ownership)) {
                continue;
            }
            Element ownershipElement = appendChild(parent, "Ownership");
            appendText(ownershipElement, "OwnershipType", ownership.getOwnershipType());
            appendTin(ownershipElement, "TIN", ownership.getOwnerTinDetail());
            appendText(ownershipElement, "OwnershipPercentage", formatPercentage(ownership.getOwnershipPercentage()));
        }
    }

    private void appendQiir(Element parent, Qiir qiir) {
        if (qiir == null || !qiir.hasAnyValue()) {
            return;
        }
        Element qiirElement = appendChild(parent, "QIIR");
        appendText(qiirElement, "POPE-IPE", qiir.getPopeIpe());
        appendQiirException(qiirElement, qiir.getException());
    }

    private void appendQiirException(Element parent, QiirException exception) {
        if (exception == null || !exception.hasAnyValue()) {
            return;
        }
        Element exceptionElement = appendChild(parent, "Exception");
        Element exceptionRule = appendChild(exceptionElement, "ExceptionRule");
        if (Boolean.TRUE.equals(exception.getArt213())
                || QiirException.RULE_ART_2_1_3.equals(exception.getExceptionRule())) {
            appendText(exceptionRule, "Art2.1.3", "true");
        } else if (Boolean.TRUE.equals(exception.getArt215())
                || QiirException.RULE_ART_2_1_5.equals(exception.getExceptionRule())) {
            appendText(exceptionRule, "Art2.1.5", "true");
        }
        appendTin(exceptionElement, "TIN", exception.getTin());
    }

    private void appendQutpr(Element parent, Qutpr qutpr) {
        if (qutpr == null || !qutpr.hasAnyValue()) {
            return;
        }
        Element qutprElement = appendChild(parent, "QUTPR");
        appendText(qutprElement, "Art9.3", formatBoolean(qutpr.getArt93()));
        appendText(qutprElement, "AggOwnership", formatPercentage(qutpr.getAggregateOwnership()));
        appendText(qutprElement, "UPEOwnership", formatBoolean(qutpr.getUpeOwnership()));
    }

    private void appendExcludedEntities(Element parent, List<ExcludedEntity> entities) {
        if (entities == null) {
            return;
        }
        for (ExcludedEntity entity : entities) {
            if (entity == null || !hasExcludedEntityData(entity)) {
                continue;
            }
            Element excludedEntity = appendChild(parent, "ExcludedEntity");
            appendText(excludedEntity, "Name", entity.getName());
            appendText(excludedEntity, "Type", entity.getType());
            appendText(excludedEntity, "Change", formatBoolean(entity.getChangedSincePreviousYear()));
        }
    }

    private void appendSummaries(Element parent, List<Summary> summaries) {
        if (summaries == null) {
            return;
        }
        for (Summary summary : summaries) {
            if (summary == null || !hasSummaryData(summary)) {
                continue;
            }
            Element summaryElement = appendChild(parent, "Summary");
            appendTextValues(summaryElement, "RecJurCode", summary.getRecipientJurisdictionCodes());
            appendSummaryJurisdiction(summaryElement, summary);
            appendSummaryTaxingRights(summaryElement, summary);
            appendTextValues(summaryElement, "SafeHarbour", summary.getSafeHarbours());
            appendText(summaryElement, "ETRRange", summary.getEtrRange());
            appendSummarySbie(summaryElement, summary);
            appendText(summaryElement, "QDMTTut", summary.getQdmttTopUpTaxRange());
            appendText(summaryElement, "GLoBETut", summary.getGlobeTopUpTaxRange());
            appendAdditionalDataPoints(summaryElement, summary.getAdditionalDataPoints(), summary.getAdditionalInfo());
            appendDocSpec(summaryElement, summary.getDocSpec());
        }
    }

    private void appendSummaryJurisdiction(Element parent, Summary summary) {
        JurisdictionSubgroup currentSubgroup = summary.getSubgroup();
        if (!hasText(summary.getJurisdictionCode())
                && (currentSubgroup == null || !currentSubgroup.hasAnyValue())) {
            return;
        }
        Element jurisdiction = appendChild(parent, "Jurisdiction");
        appendText(jurisdiction, "JurisdictionName", summary.getJurisdictionCode());
        if (currentSubgroup != null && currentSubgroup.hasAnyValue()) {
            Element subgroup = appendChild(jurisdiction, "Subgroup");
            appendTin(subgroup, "TIN", currentSubgroup.getTin());
            appendTextValues(subgroup, "TypeofSubGroup", currentSubgroup.getTypeOfSubGroups());
        }
    }

    private void appendSummaryTaxingRights(Element parent, Summary summary) {
        List<SummaryTaxingRight> taxingRights = summary.getTaxingRights();
        if (taxingRights == null) {
            return;
        }
        for (SummaryTaxingRight taxingRight : taxingRights) {
            if (taxingRight == null || !taxingRight.hasAnyValue()) {
                continue;
            }
            Element taxingRightElement = appendChild(parent, "JurWithTaxingRights");
            appendText(taxingRightElement, "JurisdictionName", taxingRight.getJurisdictionName());
            appendText(taxingRightElement, "DiffDomesticTut", taxingRight.getDiffDomesticTut());
        }
    }

    private void appendSummarySbie(Element parent, Summary summary) {
        if (summary.getSbieNotApplicable() == null || summary.getSbieNoTopUpTax() == null) {
            return;
        }
        Element sbie = appendChild(parent, "SBIE");
        appendText(sbie, "NotApplicable", formatBoolean(summary.getSbieNotApplicable()));
        appendText(sbie, "NoTut", formatBoolean(summary.getSbieNoTopUpTax()));
    }

    private void appendJurisdictionSections(Element parent, List<JurisdictionSection> sections) {
        if (sections == null) {
            return;
        }
        for (JurisdictionSection section : sections) {
            if (section == null || !hasJurisdictionSectionData(section) || !canAppendJurisdictionSection(section)) {
                continue;
            }
            Element sectionElement = appendChild(parent, "JurisdictionSection");
            appendTextValues(sectionElement, "RecJurCode", section.getRecipientJurisdictionCodes());
            appendText(sectionElement, "Jurisdiction", section.getJurisdictionCode());
            appendJurisdictionTaxingRights(sectionElement, section.getTaxingRights());
            appendText(sectionElement, "LocalCurrency", section.getLocalCurrencyCode());
            appendGlobeTax(sectionElement, section.getGlobeTax());
            appendLowTaxJurisdiction(sectionElement, section.getLowTaxJurisdiction());
            appendAdditionalDataPoints(sectionElement, section.getAdditionalDataPoints(), section.getAdditionalInfo());
            appendDocSpec(sectionElement, section.getDocSpec());
        }
    }

    private void appendJurisdictionTaxingRights(Element parent, List<JurisdictionTaxingRight> taxingRights) {
        if (taxingRights == null) {
            return;
        }
        for (JurisdictionTaxingRight taxingRight : taxingRights) {
            if (taxingRight == null || !taxingRight.hasAnyValue()) {
                continue;
            }
            Element taxingRightElement = appendChild(parent, "JurWithTaxingRights");
            appendText(taxingRightElement, "JurisdictionName", taxingRight.getJurisdictionName());
            appendJurisdictionSubgroups(taxingRightElement, "Subgroup", taxingRight.getSubgroups());
            appendReportDifference(taxingRightElement, taxingRight.getReportDifference());
        }
    }

    private void appendJurisdictionSubgroups(Element parent, String elementName, List<JurisdictionSubgroup> subgroups) {
        if (subgroups == null) {
            return;
        }
        for (JurisdictionSubgroup subgroup : subgroups) {
            appendJurisdictionSubgroup(parent, elementName, subgroup);
        }
    }

    private void appendJurisdictionSubgroup(Element parent, String elementName, JurisdictionSubgroup subgroup) {
        if (subgroup == null || !subgroup.hasAnyValue()) {
            return;
        }
        Element subgroupElement = appendChild(parent, elementName);
        appendTin(subgroupElement, "TIN", subgroup.getTin());
        appendTextValues(subgroupElement, "TypeofSubGroup", subgroup.getTypeOfSubGroups());
    }

    private void appendReportDifference(Element parent, ReportDifference difference) {
        if (difference == null || !difference.hasAnyValue()) {
            return;
        }
        Element differenceElement = appendChild(parent, "ReportDifference");
        appendText(differenceElement, "ETRDifference", formatPercentage(difference.getEtrDifference()));
        appendAdjustedCoveredTaxDifference(differenceElement, difference.getAdjustedCoveredTaxDifference());
        appendText(differenceElement, "NetGLoBEDifference", formatInteger(difference.getNetGlobeDifference()));
        appendText(differenceElement, "SBIEDifference", formatInteger(difference.getSbieDifference()));
        appendText(differenceElement, "AddCurrentTuTDifference",
                formatInteger(difference.getAdditionalCurrentTopUpTaxDifference()));
        appendText(differenceElement, "TuTDifference", formatInteger(difference.getTopUpTaxDifference()));
        appendText(differenceElement, "ElectionsDifference", difference.getElectionsDifference());
        appendText(differenceElement, "QRTCIncome", formatInteger(difference.getQrtcIncome()));
        appendText(differenceElement, "ExcessNegTaxCarryForw",
                formatInteger(difference.getExcessNegativeTaxCarryForward()));
        appendText(differenceElement, "TransitionDifference", formatBoolean(difference.getTransitionDifference()));
    }

    private void appendAdjustedCoveredTaxDifference(Element parent, AdjustedCoveredTaxDifference difference) {
        if (difference == null || !difference.hasAnyValue()) {
            return;
        }
        Element differenceElement = appendChild(parent, "AdjCoveredTaxDifference");
        appendText(differenceElement, "AggCurrentTaxExpense",
                formatInteger(difference.getAggregateCurrentTaxExpense()));
        appendText(differenceElement, "QRTCExpense", formatInteger(difference.getQrtcExpense()));
        appendText(differenceElement, "OtherTaxCredits", formatInteger(difference.getOtherTaxCredits()));
        appendText(differenceElement, "DeferTaxExpense", formatInteger(difference.getDeferredTaxExpense()));
    }

    private void appendGlobeTax(Element parent, GlobeTax globeTax) {
        Element globeTaxElement = appendChild(parent, "GLoBETax");
        if (globeTax == null) {
            return;
        }
        appendEtrs(globeTaxElement, globeTax.getEtrs());
        appendInitialInternationalActivity(globeTaxElement, globeTax.getInitialInternationalActivity());
    }

    private void appendEtrs(Element parent, List<Etr> etrs) {
        if (etrs == null) {
            return;
        }
        for (Etr etr : etrs) {
            if (!hasExportableEtrData(etr)) {
                continue;
            }
            Element etrElement = appendChild(parent, "ETR");
            appendJurisdictionSubgroup(etrElement, "SubGroup", etr.getSubgroup());
            appendEtrStatus(etrElement, etr.getEtrStatus());
            appendEtrElection(etrElement, etr.getElection());
        }
    }

    private void appendEtrStatus(Element parent, EtrStatus status) {
        Element statusElement = appendChild(parent, "ETRStatus");
        if (status == null) {
            return;
        }
        appendEtrException(statusElement, status.getEtrException());
        appendEtrComputation(statusElement, status.getEtrComputation());
    }

    private void appendEtrException(Element parent, EtrException exception) {
        if (!hasExportableEtrException(exception)) {
            return;
        }
        Element exceptionElement = appendChild(parent, "ETRException");
        appendDeMinimisSimplifiedNmceCalculation(
                exceptionElement,
                exception.getDeMinimisSimplifiedNmceCalculation());
        appendTransitionalCbcrSafeHarbour(exceptionElement, exception.getTransitionalCbcrSafeHarbour());
        appendUtprSafeHarbour(exceptionElement, exception.getUtprSafeHarbour());
    }

    private void appendDeMinimisSimplifiedNmceCalculation(
            Element parent,
            DeMinimisSimplifiedNmceCalculation calculation) {
        /*
         * The XSD requires FinancialData entries with Year plus an Average block.
         * The current Java model only stores the simplified Average values, so exporting
         * this block would either be empty or XSD-invalid.
         */
    }

    private void appendTransitionalCbcrSafeHarbour(Element parent, TransitionalCbcrSafeHarbour safeHarbour) {
        if (!canAppendTransitionalCbcrSafeHarbour(safeHarbour)) {
            return;
        }
        Element safeHarbourElement = appendChild(parent, "TransitionalCbCRSafeHarbour");
        appendText(safeHarbourElement, "Revenue", formatInteger(safeHarbour.getRevenue()));
        appendText(safeHarbourElement, "Profit", formatInteger(safeHarbour.getProfit()));
        appendText(safeHarbourElement, "IncomeTax", formatInteger(safeHarbour.getIncomeTax()));
    }

    private void appendUtprSafeHarbour(Element parent, UtprSafeHarbour safeHarbour) {
        if (!canAppendUtprSafeHarbour(safeHarbour)) {
            return;
        }
        Element safeHarbourElement = appendChild(parent, "UTPRSafeHarbour");
        appendText(safeHarbourElement, "CITRate", formatPercentage(safeHarbour.getCitRate()));
    }

    private void appendEtrComputation(Element parent, EtrComputation computation) {
        if (!canAppendOverallComputation(computation)) {
            return;
        }
        Element computationElement = appendChild(parent, "ETRComputation");
        Element overallComputation = appendChild(computationElement, "OverallComputation");
        appendText(overallComputation, "FANIL", formatInteger(computation.getFinancialAccountingNetIncomeOrLoss()));
        appendText(overallComputation, "AdjustedFANIL",
                formatInteger(computation.getAdjustedFinancialAccountingNetIncomeOrLoss()));
        Element netGlobeIncome = appendChild(overallComputation, "NetGlobeIncome");
        appendText(netGlobeIncome, "Total", formatInteger(computation.getGlobeIncomeOrLoss()));
        appendText(overallComputation, "IncomeTaxExpense", formatInteger(computation.getIncomeTaxExpense()));
        appendText(overallComputation, "ETRRate", formatPercentage(computation.getEffectiveTaxRate()));
        appendText(overallComputation, "TopUpTaxPercentage", formatPercentage(computation.getTopUpTaxPercentage()));
        /*
         * adjustedCoveredTaxes, substanceBasedIncomeExclusion and additionalTopUpTax are facade totals.
         * The corresponding XSD subtrees require more detailed canonical children, so they are not
         * emitted here until the model captures those details.
         */
        appendText(overallComputation, "ExcessProfits", formatInteger(computation.getExcessProfits()));
        appendText(overallComputation, "TopUpTax", formatInteger(computation.getTopUpTax()));
        Element excessNegativeTaxExpense = appendChild(overallComputation, "ExcessNegTaxExpense");
        appendText(excessNegativeTaxExpense, "PriorYearBalance",
                formatInteger(computation.getExcessNegativeTaxExpensePriorYearBalance()));
        appendText(excessNegativeTaxExpense, "GeneratedInRFY",
                formatInteger(computation.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear()));
        appendText(excessNegativeTaxExpense, "UtilizedInRFY",
                formatInteger(computation.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear()));
        appendText(excessNegativeTaxExpense, "Remaining",
                formatInteger(computation.getExcessNegativeTaxExpenseRemaining()));
    }

    private void appendEtrElection(Element parent, EtrElection election) {
        if (election == null || !election.hasAnyValue()) {
            return;
        }
        Element electionElement = appendChild(parent, "Election");
        appendText(electionElement, "SimplifiedReporting", formatBoolean(election.getSimplifiedReporting()));
    }

    private void appendInitialInternationalActivity(Element parent, InitialInternationalActivity activity) {
        if (!canAppendInitialInternationalActivity(activity)) {
            return;
        }
        Element activityElement = appendChild(parent, "InitialIntActivity");
        appendText(activityElement, "StartDate", formatDate(activity.getStartDate()));
        Element referenceJurisdiction = appendChild(activityElement, "ReferenceJurisdiction");
        appendText(referenceJurisdiction, "ResCountryCode", activity.getReferenceJurisdictionCode());
        appendText(referenceJurisdiction, "TangibleAssetValue",
                formatInteger(activity.getReferenceTangibleAssetValue()));
        appendInitialInternationalActivityJurisdictions(activityElement, activity.getOtherJurisdictions());
        appendText(activityElement, "RFYNumberOfJurisdictions",
                activity.getNumberOfJurisdictions() != null ? activity.getNumberOfJurisdictions().toString() : null);
        appendText(activityElement, "RFYSumTangibleAssetValue", formatInteger(activity.getSumTangibleAssetValue()));
    }

    private void appendInitialInternationalActivityJurisdictions(
            Element parent,
            List<InitialInternationalActivityJurisdiction> jurisdictions) {
        if (jurisdictions == null) {
            return;
        }
        for (InitialInternationalActivityJurisdiction jurisdiction : jurisdictions) {
            if (jurisdiction == null || !jurisdiction.hasAnyValue()) {
                continue;
            }
            Element jurisdictionElement = appendChild(parent, "OtherJurisdiction");
            appendText(jurisdictionElement, "ResCountryCode", jurisdiction.getJurisdictionCode());
            appendText(jurisdictionElement, "TangibleAssetValue",
                    formatInteger(jurisdiction.getTangibleAssetValue()));
        }
    }

    private void appendLowTaxJurisdiction(Element parent, LowTaxJurisdiction lowTaxJurisdiction) {
        if (lowTaxJurisdiction == null || !lowTaxJurisdiction.hasAnyValue()) {
            return;
        }
        Element lowTax = appendChild(parent, "LowTaxJurisdiction");
        appendText(lowTax, "TopUpTaxAmount", formatInteger(lowTaxJurisdiction.getTopUpTaxAmount()));
        appendLowTaxConstituentEntities(lowTax, lowTaxJurisdiction.getLowTaxConstituentEntities());
        appendUtprJurisdiction(lowTax, lowTaxJurisdiction.getUtpr());
    }

    private void appendLowTaxConstituentEntities(Element parent, List<LowTaxConstituentEntity> entities) {
        if (entities == null) {
            return;
        }
        for (LowTaxConstituentEntity entity : entities) {
            if (entity == null || !entity.hasAnyValue()) {
                continue;
            }
            Element ltce = appendChild(parent, "LTCE");
            appendTin(ltce, "TIN", entity.getTin());
            appendIirAllocations(ltce, entity.getIirAllocations());
        }
    }

    private void appendIirAllocations(Element parent, List<IirAllocation> allocations) {
        if (allocations == null) {
            return;
        }
        for (IirAllocation allocation : allocations) {
            if (allocation == null || !allocation.hasAnyValue()) {
                continue;
            }
            Element iir = appendChild(parent, "IIR");
            appendText(iir, "NetGlobeIncome", formatInteger(allocation.getNetGlobeIncome()));
            appendText(iir, "TopUpTax", formatInteger(allocation.getTopUpTax()));
            appendParentEntityAllocations(iir, allocation.getParentEntities());
        }
    }

    private void appendParentEntityAllocations(Element parent, List<ParentEntityAllocation> allocations) {
        if (allocations == null) {
            return;
        }
        for (ParentEntityAllocation allocation : allocations) {
            if (allocation == null || !allocation.hasAnyValue()) {
                continue;
            }
            Element parentEntity = appendChild(parent, "ParentEntity");
            appendTin(parentEntity, "TIN", allocation.getTin());
            appendText(parentEntity, "ResCountryCode", allocation.getResidenceCountryCode());
            appendText(parentEntity, "OtherOwnershipAllocation",
                    formatInteger(allocation.getOtherOwnershipAllocation()));
            appendText(parentEntity, "InclusionRatio", formatPercentage(allocation.getInclusionRatio()));
            appendText(parentEntity, "TopUpTaxShare", formatInteger(allocation.getTopUpTaxShare()));
            appendText(parentEntity, "IIROffSet", formatInteger(allocation.getIirOffset()));
            appendText(parentEntity, "TopUpTax", formatInteger(allocation.getTopUpTax()));
        }
    }

    private void appendUtprJurisdiction(Element parent, UtprJurisdiction jurisdiction) {
        if (jurisdiction == null || !jurisdiction.hasAnyValue()) {
            return;
        }
        Element utpr = appendChild(parent, "UTPR");
        if (UtprJurisdiction.MODE_SAFE_HARBOUR.equals(jurisdiction.getMode()) || jurisdiction.getCitRate() != null) {
            Element safeHarbour = appendChild(utpr, "UTPRSafeHarbour");
            appendText(safeHarbour, "CITRate", formatPercentage(jurisdiction.getCitRate()));
        } else {
            Element calculation = appendChild(utpr, "UTPRCalculation");
            appendText(calculation, "TotalUTPRTopUpTax", formatInteger(jurisdiction.getTotalUtprTopUpTax()));
            appendText(calculation, "Article2.5.1TopUpTax", formatInteger(jurisdiction.getArticle251TopUpTax()));
        }
    }

    private void appendUtprAttributions(Element parent, List<UTPRAttribution> attributions) {
        if (attributions == null) {
            return;
        }
        for (UTPRAttribution attribution : attributions) {
            if (attribution == null || !hasUtprAttributionData(attribution)) {
                continue;
            }
            Element attributionElement = appendChild(parent, "UTPRAttribution");
            appendTextValues(attributionElement, "RecJurCode", attribution.getRecipientJurisdictionCodes());
            appendUtprAttributionLines(attributionElement, attribution.getAttributionLines());
            appendAdditionalDataPoints(
                    attributionElement,
                    attribution.getAdditionalDataPoints(),
                    attribution.getAdditionalInfo());
            appendDocSpec(attributionElement, attribution.getDocSpec());
        }
    }

    private void appendUtprAttributionLines(Element parent, List<UtprAttributionLine> lines) {
        if (lines == null) {
            return;
        }
        for (UtprAttributionLine line : lines) {
            if (line == null || !hasUtprAttributionLineData(line)) {
                continue;
            }
            Element attribution = appendChild(parent, "Attribution");
            appendText(attribution, "ResCountryCode", line.getJurisdictionCode());
            appendText(attribution, "UTPRTopUpTaxCarryForward",
                    formatInteger(line.getUtprTopUpTaxCarryForward()));
            appendText(attribution, "Employees", formatInteger(line.getEmployees()));
            appendText(attribution, "TangibleAssetValue", formatInteger(line.getTangibleAssetValue()));
            appendText(attribution, "UTPRPercentage", formatPercentage(line.getUtprPercentage()));
            appendText(attribution, "UTPRTopUpTaxAttributed",
                    formatInteger(line.getAllocatedTopUpTaxAmount()));
            appendText(attribution, "AddCashTaxExpense", formatInteger(line.getAdditionalCashTaxExpense()));
            appendText(attribution, "UTPRTopUpTaxCarriedForward",
                    formatInteger(line.getUtprTopUpTaxCarriedForward()));
        }
    }

    private void appendAdditionalDataPoints(
            Element parent,
            List<AdditionalDataPoint> points,
            String legacyAdditionalInfo) {
        if (points != null) {
            for (AdditionalDataPoint point : points) {
                appendAdditionalDataPoint(parent, point);
            }
        }
        if (hasText(legacyAdditionalInfo)) {
            Element point = appendChild(parent, "AdditionalDataPoint");
            appendText(point, "Text", legacyAdditionalInfo);
        }
    }

    private void appendAdditionalDataPoint(Element parent, AdditionalDataPoint point) {
        if (point == null || !point.hasAnyValue()) {
            return;
        }
        Element pointElement = appendChild(parent, "AdditionalDataPoint");
        appendText(pointElement, "Description", point.getDescription());
        appendText(pointElement, "Amount", formatInteger(point.getAmount()));
        appendText(pointElement, "Percentage", formatPercentage(point.getPercentage()));
        appendText(pointElement, "Text", point.getText());
        appendText(pointElement, "Boolean", formatBoolean(point.getBooleanValue()));
    }

    private void appendDocSpec(Element parent, DocSpec docSpec) {
        if (docSpec == null || !hasDocSpecData(docSpec)) {
            return;
        }
        Element docSpecElement = appendChild(parent, "DocSpec");
        appendStfText(docSpecElement, "DocTypeIndic", docSpec.getDocTypeIndic());
        appendStfText(docSpecElement, "DocRefId", docSpec.getDocRefId());
        appendStfText(docSpecElement, "CorrDocRefId", docSpec.getCorrDocRefId());
    }

    private void appendTinValues(Element parent, String elementName, List<Tin> tins) {
        if (tins == null) {
            return;
        }
        for (Tin tin : tins) {
            appendTin(parent, elementName, tin);
        }
    }

    private void appendTin(Element parent, String elementName, Tin tin) {
        if (tin == null || !hasText(tin.getValue())) {
            return;
        }
        Element tinElement = appendChild(parent, elementName);
        String value = tin.getValue().trim();
        if (NO_TIN_VALUE.equalsIgnoreCase(value)) {
            tinElement.setTextContent(NO_TIN_VALUE);
            tinElement.setAttribute("unknown", "true");
            tinElement.setAttribute("TypeOfTIN", NO_TIN_TYPE);
            return;
        }

        tinElement.setTextContent(value);
        addAttribute(tinElement, "issuedBy", tin.getIssuedBy());
        if (tin.getUnknown() != null) {
            tinElement.setAttribute("unknown", formatBoolean(tin.getUnknown()));
        }
        addAttribute(tinElement, "TypeOfTIN", tin.getTypeOfTin());
    }

    private void appendTinText(Element parent, String elementName, String tinValue) {
        if (!hasText(tinValue)) {
            return;
        }
        Tin tin = new Tin(tinValue);
        appendTin(parent, elementName, tin);
    }

    private void appendTextValues(Element parent, String elementName, List<String> values) {
        if (values == null) {
            return;
        }
        for (String value : values) {
            appendText(parent, elementName, value);
        }
    }

    private Element appendChild(Element parent, String elementName) {
        Element child = globeElement(parent.getOwnerDocument(), elementName);
        parent.appendChild(child);
        return child;
    }

    private void appendText(Element parent, String elementName, String value) {
        if (!hasText(value)) {
            return;
        }
        Element child = appendChild(parent, elementName);
        child.setTextContent(value.trim());
    }

    private void appendStfText(Element parent, String elementName, String value) {
        if (!hasText(value)) {
            return;
        }
        Element child = parent.getOwnerDocument().createElementNS(STF_NS, "stf:" + elementName);
        child.setTextContent(value.trim());
        parent.appendChild(child);
    }

    private Element globeElement(Document document, String elementName) {
        return document.createElementNS(GLOBE_NS, elementName);
    }

    private void addAttribute(Element element, String name, String value) {
        if (hasText(value)) {
            element.setAttribute(name, value.trim());
        }
    }

    private String formatDate(LocalDate value) {
        return value != null ? value.toString() : null;
    }

    private String formatDateTime(LocalDateTime value) {
        return value != null ? value.withNano(0).format(DATE_TIME_FORMATTER) : null;
    }

    private String formatBoolean(Boolean value) {
        return value != null ? value.toString() : null;
    }

    private String formatInteger(BigDecimal value) {
        return value != null ? value.stripTrailingZeros().toPlainString() : null;
    }

    private String formatPercentage(BigDecimal value) {
        if (value == null) {
            return null;
        }
        BigDecimal normalizedValue = value;
        if (normalizedValue.scale() > 4) {
            normalizedValue = normalizedValue.setScale(4, RoundingMode.HALF_UP);
        }
        return normalizedValue.stripTrailingZeros().toPlainString();
    }

    private boolean hasExportableEtrData(Etr etr) {
        return etr != null
                && (etr.getSubgroup() != null && etr.getSubgroup().hasAnyValue()
                        || etr.getElection() != null && etr.getElection().hasAnyValue()
                        || hasExportableEtrStatus(etr.getEtrStatus()));
    }

    private boolean hasExportableEtrStatus(EtrStatus status) {
        return status != null
                && (hasExportableEtrException(status.getEtrException())
                        || canAppendOverallComputation(status.getEtrComputation()));
    }

    private boolean hasExportableEtrException(EtrException exception) {
        return exception != null
                && (canAppendDeMinimisSimplifiedNmceCalculation(
                        exception.getDeMinimisSimplifiedNmceCalculation())
                        || canAppendTransitionalCbcrSafeHarbour(exception.getTransitionalCbcrSafeHarbour())
                        || canAppendUtprSafeHarbour(exception.getUtprSafeHarbour()));
    }

    private boolean canAppendDeMinimisSimplifiedNmceCalculation(
            DeMinimisSimplifiedNmceCalculation calculation) {
        return false;
    }

    private boolean canAppendTransitionalCbcrSafeHarbour(TransitionalCbcrSafeHarbour safeHarbour) {
        return safeHarbour != null && safeHarbour.getProfit() != null;
    }

    private boolean canAppendUtprSafeHarbour(UtprSafeHarbour safeHarbour) {
        return safeHarbour != null && safeHarbour.getCitRate() != null;
    }

    private boolean canAppendOverallComputation(EtrComputation computation) {
        return computation != null
                && computation.getFinancialAccountingNetIncomeOrLoss() != null
                && computation.getAdjustedFinancialAccountingNetIncomeOrLoss() != null
                && computation.getGlobeIncomeOrLoss() != null
                && computation.getIncomeTaxExpense() != null
                && computation.getEffectiveTaxRate() != null
                && computation.getTopUpTaxPercentage() != null
                && computation.getExcessProfits() != null
                && computation.getTopUpTax() != null
                && computation.getExcessNegativeTaxExpensePriorYearBalance() != null
                && computation.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() != null
                && computation.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() != null
                && computation.getExcessNegativeTaxExpenseRemaining() != null;
    }

    private boolean canAppendInitialInternationalActivity(InitialInternationalActivity activity) {
        return activity != null
                && activity.getStartDate() != null
                && hasText(activity.getReferenceJurisdictionCode())
                && activity.getReferenceTangibleAssetValue() != null
                && activity.getOtherJurisdictions() != null
                && activity.getOtherJurisdictions().stream()
                        .anyMatch(jurisdiction -> jurisdiction != null
                                && hasText(jurisdiction.getJurisdictionCode())
                                && jurisdiction.getTangibleAssetValue() != null);
    }

    private boolean canAppendJurisdictionSection(JurisdictionSection section) {
        return hasTextValue(section.getRecipientJurisdictionCodes())
                && hasText(section.getJurisdictionCode())
                && hasCompleteDocSpec(section.getDocSpec());
    }

    private boolean hasGeneralSectionData(GeneralSection section) {
        return section != null
                && (hasDocSpecData(section.getDocSpec())
                        || hasTextValue(section.getRecipientJurisdictionCodes())
                        || hasValues(section.getUltimateParentEntities())
                        || hasValues(section.getConstituentEntities())
                        || hasValues(section.getExcludedEntities())
                        || section.getUnreportedChangesInCorporateStructure() != null
                        || hasText(section.getAdditionalInfo())
                        || hasAdditionalDataPointData(section.getAdditionalDataPoints()));
    }

    private boolean hasUpeData(Upe entity) {
        return entity != null
                && (hasEntityIdentificationData(entity.getIdentification())
                        || entity.getExcludedEntity() != null
                        || hasText(entity.getExcludedUpeStatus())
                        || hasText(entity.getArticle1035JurisdictionCode()));
    }

    private boolean hasConstituentEntityData(ConstituentEntity entity) {
        return entity != null
                && (hasEntityIdentificationData(entity.getIdentification())
                        || hasValues(entity.getOwnershipChanges())
                        || hasValues(entity.getOwnerships())
                        || entity.getQiir() != null && entity.getQiir().hasAnyValue()
                        || entity.getQutpr() != null && entity.getQutpr().hasAnyValue()
                        || hasText(entity.getAdditionalInfo()));
    }

    private boolean hasEntityIdentificationData(EntityIdentification identification) {
        return identification != null
                && (hasText(identification.getName())
                        || hasTextValue(identification.getResidenceCountryCodes())
                        || hasTinData(identification.getTins())
                        || hasTextValue(identification.getRules())
                        || hasTextValue(identification.getGlobeStatuses()));
    }

    private boolean hasOwnershipChangeData(OwnershipChange change) {
        return change != null
                && (change.getChangeDate() != null
                        || hasTextValue(change.getPreGlobeStatuses())
                        || hasValues(change.getPreOwnerships()));
    }

    private boolean hasPreOwnershipData(PreOwnership ownership) {
        return ownership != null
                && (hasText(ownership.getOwnershipType())
                        || hasTinData(ownership.getTin())
                        || ownership.getPreOwnershipPercentage() != null);
    }

    private boolean hasOwnershipData(Ownership ownership) {
        return ownership != null
                && (hasText(ownership.getOwnershipType())
                        || hasTinData(ownership.getOwnerTinDetail())
                        || ownership.getOwnershipPercentage() != null);
    }

    private boolean hasExcludedEntityData(ExcludedEntity entity) {
        return entity != null
                && (hasText(entity.getName())
                        || hasText(entity.getType())
                        || entity.getChangedSincePreviousYear() != null);
    }

    private boolean hasSummaryData(Summary summary) {
        return summary != null && summary.hasAnyValue();
    }

    private boolean hasJurisdictionSectionData(JurisdictionSection section) {
        return section != null
                && (hasDocSpecData(section.getDocSpec())
                        || hasTextValue(section.getRecipientJurisdictionCodes())
                        || hasText(section.getJurisdictionCode())
                        || hasValues(section.getTaxingRights())
                        || hasText(section.getLocalCurrencyCode())
                        || section.getGlobeTax() != null && section.getGlobeTax().hasAnyValue()
                        || section.getLowTaxJurisdiction() != null && section.getLowTaxJurisdiction().hasAnyValue()
                        || hasSafeHarbourFacadeData(section.getSafeHarbourAndExclusion())
                        || hasEtrComputationData(section.getEtrComputation())
                        || hasTopUpTaxComputationData(section.getTopUpTaxComputation())
                        || hasText(section.getAdditionalInfo())
                        || hasAdditionalDataPointData(section.getAdditionalDataPoints()));
    }

    private boolean hasUtprAttributionData(UTPRAttribution attribution) {
        return attribution != null
                && (hasDocSpecData(attribution.getDocSpec())
                        || hasTextValue(attribution.getRecipientJurisdictionCodes())
                        || hasValues(attribution.getAttributionLines())
                        || hasText(attribution.getAdditionalInfo())
                        || hasAdditionalDataPointData(attribution.getAdditionalDataPoints()));
    }

    private boolean hasUtprAttributionLineData(UtprAttributionLine line) {
        return line != null
                && (hasText(line.getJurisdictionCode())
                        || line.getUtprTopUpTaxCarryForward() != null
                        || line.getEmployees() != null
                        || line.getTangibleAssetValue() != null
                        || line.getUtprPercentage() != null
                        || line.getAllocatedTopUpTaxAmount() != null
                        || line.getAdditionalCashTaxExpense() != null
                        || line.getUtprTopUpTaxCarriedForward() != null
                        || hasText(line.getComment()));
    }

    private boolean hasDocSpecData(DocSpec docSpec) {
        return docSpec != null
                && (hasText(docSpec.getDocTypeIndic())
                        || hasText(docSpec.getDocRefId())
                        || hasText(docSpec.getCorrDocRefId()));
    }

    private boolean hasCompleteDocSpec(DocSpec docSpec) {
        return docSpec != null && hasText(docSpec.getDocTypeIndic()) && hasText(docSpec.getDocRefId());
    }

    private boolean hasSafeHarbourFacadeData(SafeHarbourAndExclusion safeHarbour) {
        return safeHarbour != null
                && (hasText(safeHarbour.getSelectedSafeHarbour())
                        || safeHarbour.getDeMinimisElection() != null
                        || safeHarbour.getTransitionalCbcrSafeHarbour() != null
                        || safeHarbour.getTransitionalUtprSafeHarbour() != null
                        || safeHarbour.getQdmttSafeHarbour() != null
                        || safeHarbour.getInitialPhaseOfInternationalActivity() != null);
    }

    private boolean hasEtrComputationData(EtrComputation computation) {
        return computation != null
                && (computation.getFinancialAccountingNetIncomeOrLoss() != null
                        || computation.getAdjustedFinancialAccountingNetIncomeOrLoss() != null
                        || computation.getGlobeIncomeOrLoss() != null
                        || computation.getAdjustedCoveredTaxes() != null
                        || computation.getIncomeTaxExpense() != null
                        || computation.getEffectiveTaxRate() != null
                        || computation.getTopUpTaxPercentage() != null
                        || computation.getSubstanceBasedIncomeExclusion() != null
                        || computation.getAdditionalTopUpTax() != null
                        || computation.getExcessProfits() != null
                        || computation.getTopUpTax() != null
                        || computation.getExcessNegativeTaxExpensePriorYearBalance() != null
                        || computation.getExcessNegativeTaxExpenseGeneratedInReportingFiscalYear() != null
                        || computation.getExcessNegativeTaxExpenseUtilizedInReportingFiscalYear() != null
                        || computation.getExcessNegativeTaxExpenseRemaining() != null);
    }

    private boolean hasTopUpTaxComputationData(TopUpTaxComputation computation) {
        return computation != null
                && (computation.getQdmttTopUpTax() != null
                        || computation.getGlobeTopUpTax() != null
                        || computation.getDomesticTopUpTax() != null
                        || computation.getAllocatedTopUpTax() != null
                        || computation.getResidualTopUpTax() != null);
    }

    private boolean hasAdditionalDataPointData(List<AdditionalDataPoint> points) {
        return points != null && points.stream().anyMatch(point -> point != null && point.hasAnyValue());
    }

    private boolean hasTinData(List<Tin> tins) {
        return tins != null && tins.stream().anyMatch(this::hasTinData);
    }

    private boolean hasTinData(Tin tin) {
        return tin != null
                && (hasText(tin.getValue())
                        || hasText(tin.getIssuedBy())
                        || hasText(tin.getTypeOfTin())
                        || tin.getUnknown() != null);
    }

    private boolean hasTextValue(List<String> values) {
        return values != null && values.stream().anyMatch(this::hasText);
    }

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
