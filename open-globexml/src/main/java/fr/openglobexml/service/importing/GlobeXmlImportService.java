package fr.openglobexml.service.importing;

import fr.openglobexml.model.*;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rebuilds the in-memory GIR draft from an OECD GloBE XML document.
 */
public class GlobeXmlImportService {

    private static final String FEATURE_DISALLOW_DOCTYPE =
            "http://apache.org/xml/features/disallow-doctype-decl";
    private static final String FEATURE_EXTERNAL_GENERAL_ENTITIES =
            "http://xml.org/sax/features/external-general-entities";
    private static final String FEATURE_EXTERNAL_PARAMETER_ENTITIES =
            "http://xml.org/sax/features/external-parameter-entities";
    private static final String FEATURE_LOAD_EXTERNAL_DTD =
            "http://apache.org/xml/features/nonvalidating/load-external-dtd";

    public GlobeReturn importFromXml(String xml) {
        return importFromXml(xml, new ArrayList<>());
    }

    public GlobeReturn importFromXml(String xml, List<String> warnings) {
        if (xml == null || xml.isBlank()) {
            throw new IllegalArgumentException("Le fichier XML a importer est vide.");
        }

        Document document = parseDocument(xml);
        Element root = document.getDocumentElement();
        if (root == null || !isNamed(root, "GLOBE_OECD")) {
            throw new IllegalArgumentException("Le document XML ne contient pas de racine GLOBE_OECD.");
        }

        GlobeReturn draft = new GlobeReturn();
        draft.setVersion(attr(root, "version"));
        draft.setMessageSpec(parseMessageSpec(child(root, "MessageSpec"), warnings));

        Element body = child(root, "GLOBEBody");
        if (body != null) {
            draft.setFilingInfo(parseFilingInfo(child(body, "FilingInfo"), warnings));
            draft.setGeneralSection(parseGeneralSection(child(body, "GeneralSection"), warnings));
            draft.setSummaries(parseSummaries(body, warnings));
            draft.setJurisdictionSections(parseJurisdictionSections(body, warnings));
            draft.setUtprAttributions(parseUtprAttributions(body, warnings));
            warnUnknownChildren(body, "/GLOBE_OECD/GLOBEBody", warnings,
                    "FilingInfo", "GeneralSection", "Summary", "JurisdictionSection", "UTPRAttribution");
        }

        warnUnknownChildren(root, "/GLOBE_OECD", warnings, "MessageSpec", "GLOBEBody");
        return draft;
    }

    private Document parseDocument(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            setFeatureIfSupported(factory, FEATURE_DISALLOW_DOCTYPE, true);
            setFeatureIfSupported(factory, FEATURE_EXTERNAL_GENERAL_ENTITIES, false);
            setFeatureIfSupported(factory, FEATURE_EXTERNAL_PARAMETER_ENTITIES, false);
            setFeatureIfSupported(factory, FEATURE_LOAD_EXTERNAL_DTD, false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            setAttributeIfSupported(factory, XMLConstants.ACCESS_EXTERNAL_DTD, "");
            setAttributeIfSupported(factory, XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new SilentErrorHandler());
            return builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (ParserConfigurationException | SAXException | IOException exception) {
            throw new IllegalArgumentException("Impossible de parser le document XML GIR.", exception);
        }
    }

    private void setFeatureIfSupported(DocumentBuilderFactory factory, String feature, boolean enabled) {
        try {
            factory.setFeature(feature, enabled);
        } catch (ParserConfigurationException exception) {
            // Keep compatibility with JAXP providers that do not expose every hardening flag.
        }
    }

    private void setAttributeIfSupported(DocumentBuilderFactory factory, String name, String value) {
        try {
            factory.setAttribute(name, value);
        } catch (IllegalArgumentException ignored) {
            // Some JAXP providers do not expose external access attributes.
        }
    }

    private MessageSpec parseMessageSpec(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        MessageSpec messageSpec = new MessageSpec();
        messageSpec.setSendingEntityIn(text(element, "SendingEntityIN"));
        messageSpec.setTransmittingCountry(text(element, "TransmittingCountry"));
        messageSpec.setReceivingCountry(text(element, "ReceivingCountry"));
        messageSpec.setMessageType(text(element, "MessageType"));
        messageSpec.setWarning(text(element, "Warning"));
        messageSpec.setContact(text(element, "Contact"));
        messageSpec.setMessageRefId(text(element, "MessageRefId"));
        messageSpec.setMessageTypeIndic(text(element, "MessageTypeIndic"));
        messageSpec.setReportingPeriod(parseDate(text(element, "ReportingPeriod"),
                "/GLOBE_OECD/MessageSpec/ReportingPeriod", warnings));
        messageSpec.setTimestamp(parseDateTime(text(element, "Timestamp"),
                "/GLOBE_OECD/MessageSpec/Timestamp", warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/MessageSpec", warnings,
                "SendingEntityIN", "TransmittingCountry", "ReceivingCountry", "MessageType", "Warning",
                "Contact", "MessageRefId", "MessageTypeIndic", "ReportingPeriod", "Timestamp");
        return messageSpec;
    }

    private FilingInfo parseFilingInfo(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        FilingInfo filingInfo = new FilingInfo();
        filingInfo.setFilingEntity(parseFilingEntity(child(element, "FilingCE"), warnings));
        filingInfo.setAccountingInfo(parseAccountingInfo(child(element, "AccountingInfo"), warnings));
        filingInfo.setPeriod(parseReportingPeriod(child(element, "Period"), warnings));
        filingInfo.setMneGroupName(text(element, "NameMNE"));
        filingInfo.setAdditionalInfo(text(element, "AdditionalInfo"));
        filingInfo.setDocSpec(parseDocSpec(child(element, "DocSpec"), "/GLOBE_OECD/GLOBEBody/FilingInfo/DocSpec",
                warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/FilingInfo", warnings,
                "FilingCE", "AccountingInfo", "Period", "NameMNE", "AdditionalInfo", "DocSpec");
        return filingInfo;
    }

    private FilingEntity parseFilingEntity(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        FilingEntity filingEntity = new FilingEntity();
        filingEntity.setResidenceCountryCode(text(element, "ResCountryCode"));
        filingEntity.setName(text(element, "Name"));
        filingEntity.setTinDetail(parseTin(child(element, "TIN"),
                "/GLOBE_OECD/GLOBEBody/FilingInfo/FilingCE/TIN", warnings));
        filingEntity.setRole(text(element, "Role"));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/FilingInfo/FilingCE", warnings,
                "ResCountryCode", "Name", "TIN", "Role");
        return filingEntity;
    }

    private AccountingInfo parseAccountingInfo(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        AccountingInfo accountingInfo = new AccountingInfo();
        accountingInfo.setConsolidatedFinancialStatementType(text(element, "CFSofUPE"));
        accountingInfo.setFinancialAccountingStandard(text(element, "FAS"));
        accountingInfo.setCurrencyCode(text(element, "Currency"));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/FilingInfo/AccountingInfo", warnings,
                "CFSofUPE", "FAS", "Currency");
        return accountingInfo;
    }

    private ReportingPeriod parseReportingPeriod(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        ReportingPeriod period = new ReportingPeriod();
        period.setStartDate(parseDate(text(element, "Start"),
                "/GLOBE_OECD/GLOBEBody/FilingInfo/Period/Start", warnings));
        period.setEndDate(parseDate(text(element, "End"),
                "/GLOBE_OECD/GLOBEBody/FilingInfo/Period/End", warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/FilingInfo/Period", warnings, "Start", "End");
        return period;
    }

    private GeneralSection parseGeneralSection(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        GeneralSection section = new GeneralSection();
        section.setRecipientJurisdictionCodes(texts(element, "RecJurCode"));
        Element corporateStructure = child(element, "CorporateStructure");
        if (corporateStructure != null) {
            section.setUltimateParentEntities(parseUpeList(corporateStructure, warnings));
            section.setConstituentEntities(parseConstituentEntities(corporateStructure, warnings));
            section.setExcludedEntities(parseExcludedEntities(corporateStructure, warnings));
            section.setUnreportedChangesInCorporateStructure(parseBoolean(
                    text(corporateStructure, "UnreportChangeCorpStr"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UnreportChangeCorpStr",
                    warnings));
            warnUnknownChildren(corporateStructure,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure", warnings,
                    "UPE", "CE", "ExcludedEntity", "UnreportChangeCorpStr");
        }
        section.setAdditionalDataPoints(parseAdditionalDataPoints(element,
                "/GLOBE_OECD/GLOBEBody/GeneralSection", warnings));
        section.setDocSpec(parseDocSpec(child(element, "DocSpec"),
                "/GLOBE_OECD/GLOBEBody/GeneralSection/DocSpec", warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/GeneralSection", warnings,
                "RecJurCode", "CorporateStructure", "AdditionalDataPoint", "DocSpec");
        return section;
    }

    private List<Upe> parseUpeList(Element parent, List<String> warnings) {
        List<Upe> values = new ArrayList<>();
        for (Element element : children(parent, "UPE")) {
            values.add(parseUpe(element, warnings));
        }
        return values;
    }

    private Upe parseUpe(Element element, List<String> warnings) {
        Upe upe = new Upe();
        Element excludedUpe = child(element, "ExcludedUPE");
        Element otherUpe = child(element, "OtherUPE");
        if (excludedUpe != null) {
            upe.setExcludedEntity(Boolean.TRUE);
            upe.setExcludedUpeStatus(text(excludedUpe, "ExcludedUPEStatus"));
            upe.setArticle1035JurisdictionCode(text(excludedUpe, "Art10.3.5"));
            upe.setIdentification(parseEntityIdentification(child(excludedUpe, "ID"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE/ExcludedUPE/ID", warnings));
            warnUnknownChildren(excludedUpe,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE/ExcludedUPE", warnings,
                    "ExcludedUPEStatus", "Art10.3.5", "ID");
        } else if (otherUpe != null) {
            upe.setExcludedEntity(Boolean.FALSE);
            upe.setIdentification(parseEntityIdentification(child(otherUpe, "ID"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE/OtherUPE/ID", warnings));
            upe.setArticle1035JurisdictionCode(text(otherUpe, "Art10.3.5"));
            warnUnknownChildren(otherUpe,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE/OtherUPE", warnings,
                    "ID", "Art10.3.5");
        }
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/UPE", warnings,
                "ExcludedUPE", "OtherUPE");
        return upe;
    }

    private EntityIdentification parseEntityIdentification(Element element, String path, List<String> warnings) {
        if (element == null) {
            return null;
        }
        EntityIdentification identification = new EntityIdentification();
        identification.setName(text(element, "Name"));
        identification.setResidenceCountryCodes(texts(element, "ResCountryCode"));
        identification.setTins(parseTins(element, path + "/TIN", warnings));
        identification.setRules(texts(element, "Rules"));
        identification.setGlobeStatuses(texts(element, "GlobeStatus"));
        warnUnknownChildren(element, path, warnings, "Name", "ResCountryCode", "TIN", "Rules", "GlobeStatus");
        return identification;
    }

    private List<ConstituentEntity> parseConstituentEntities(Element parent, List<String> warnings) {
        List<ConstituentEntity> values = new ArrayList<>();
        for (Element element : children(parent, "CE")) {
            ConstituentEntity entity = new ConstituentEntity();
            entity.setIdentification(parseEntityIdentification(child(element, "ID"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/ID", warnings));
            entity.setOwnershipChanges(parseOwnershipChanges(element, warnings));
            entity.setOwnerships(parseOwnerships(element, warnings));
            entity.setQiir(parseQiir(child(element, "QIIR"), warnings));
            entity.setQutpr(parseQutpr(child(element, "QUTPR"), warnings));
            warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE", warnings,
                    "ID", "OwnershipChange", "Ownership", "QIIR", "QUTPR");
            values.add(entity);
        }
        return values;
    }

    private List<OwnershipChange> parseOwnershipChanges(Element parent, List<String> warnings) {
        List<OwnershipChange> values = new ArrayList<>();
        for (Element element : children(parent, "OwnershipChange")) {
            OwnershipChange change = new OwnershipChange();
            change.setChangeDate(parseDate(text(element, "ChangeDate"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/OwnershipChange/ChangeDate",
                    warnings));
            change.setPreGlobeStatuses(texts(element, "PreGlobeStatus"));
            change.setPreOwnerships(parsePreOwnerships(element, warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/OwnershipChange", warnings,
                    "ChangeDate", "PreGlobeStatus", "PreOwnership");
            values.add(change);
        }
        return values;
    }

    private List<PreOwnership> parsePreOwnerships(Element parent, List<String> warnings) {
        List<PreOwnership> values = new ArrayList<>();
        for (Element element : children(parent, "PreOwnership")) {
            PreOwnership ownership = new PreOwnership();
            ownership.setOwnershipType(text(element, "OwnershipType"));
            ownership.setTin(parseTin(child(element, "TIN"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/OwnershipChange/PreOwnership/TIN",
                    warnings));
            ownership.setPreOwnershipPercentage(parseBigDecimal(text(element, "PreOwnershipPercentage"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/OwnershipChange"
                            + "/PreOwnership/PreOwnershipPercentage",
                    warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/OwnershipChange/PreOwnership",
                    warnings, "OwnershipType", "TIN", "PreOwnershipPercentage");
            values.add(ownership);
        }
        return values;
    }

    private List<Ownership> parseOwnerships(Element parent, List<String> warnings) {
        List<Ownership> values = new ArrayList<>();
        for (Element element : children(parent, "Ownership")) {
            Ownership ownership = new Ownership();
            ownership.setOwnershipType(text(element, "OwnershipType"));
            ownership.setOwnerTinDetail(parseTin(child(element, "TIN"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/Ownership/TIN", warnings));
            ownership.setOwnershipPercentage(parseBigDecimal(text(element, "OwnershipPercentage"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/Ownership/OwnershipPercentage",
                    warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/Ownership", warnings,
                    "OwnershipType", "TIN", "OwnershipPercentage");
            values.add(ownership);
        }
        return values;
    }

    private Qiir parseQiir(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        Qiir qiir = new Qiir();
        qiir.setPopeIpe(text(element, "POPE-IPE"));
        qiir.setException(parseQiirException(child(element, "Exception"), warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QIIR", warnings,
                "POPE-IPE", "Exception");
        return qiir;
    }

    private QiirException parseQiirException(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        QiirException exception = new QiirException();
        Element rule = child(element, "ExceptionRule");
        if (rule != null) {
            Element art213 = child(rule, "Art2.1.3");
            Element art215 = child(rule, "Art2.1.5");
            if (art213 != null) {
                exception.setArt213(parseBoolean(text(art213),
                        "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QIIR"
                                + "/Exception/ExceptionRule/Art2.1.3",
                        warnings));
                exception.setExceptionRule(QiirException.RULE_ART_2_1_3);
            }
            if (art215 != null) {
                exception.setArt215(parseBoolean(text(art215),
                        "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QIIR"
                                + "/Exception/ExceptionRule/Art2.1.5",
                        warnings));
                exception.setExceptionRule(QiirException.RULE_ART_2_1_5);
            }
            warnUnknownChildren(rule,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QIIR/Exception/ExceptionRule",
                    warnings, "Art2.1.3", "Art2.1.5");
        }
        exception.setTin(parseTin(child(element, "TIN"),
                "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QIIR/Exception/TIN", warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QIIR/Exception", warnings,
                "ExceptionRule", "TIN");
        return exception;
    }

    private Qutpr parseQutpr(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        Qutpr qutpr = new Qutpr();
        qutpr.setArt93(parseBoolean(text(element, "Art9.3"),
                "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QUTPR/Art9.3", warnings));
        qutpr.setAggregateOwnership(parseBigDecimal(text(element, "AggOwnership"),
                "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QUTPR/AggOwnership", warnings));
        qutpr.setUpeOwnership(parseBoolean(text(element, "UPEOwnership"),
                "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QUTPR/UPEOwnership", warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/CE/QUTPR", warnings,
                "Art9.3", "AggOwnership", "UPEOwnership");
        return qutpr;
    }

    private List<ExcludedEntity> parseExcludedEntities(Element parent, List<String> warnings) {
        List<ExcludedEntity> values = new ArrayList<>();
        for (Element element : children(parent, "ExcludedEntity")) {
            ExcludedEntity entity = new ExcludedEntity();
            entity.setName(text(element, "Name"));
            entity.setType(text(element, "Type"));
            entity.setChangedSincePreviousYear(parseBoolean(text(element, "Change"),
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/ExcludedEntity/Change", warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/GeneralSection/CorporateStructure/ExcludedEntity", warnings,
                    "Name", "Type", "Change");
            values.add(entity);
        }
        return values;
    }

    private List<Summary> parseSummaries(Element body, List<String> warnings) {
        List<Summary> values = new ArrayList<>();
        for (Element element : children(body, "Summary")) {
            Summary summary = new Summary();
            summary.setRecipientJurisdictionCodes(texts(element, "RecJurCode"));
            Element jurisdiction = child(element, "Jurisdiction");
            if (jurisdiction != null) {
                summary.setJurisdictionCode(text(jurisdiction, "JurisdictionName"));
                summary.setSubgroups(parseJurisdictionSubgroups(jurisdiction, "Subgroup",
                        "/GLOBE_OECD/GLOBEBody/Summary/Jurisdiction/Subgroup", warnings));
                warnUnknownChildren(jurisdiction, "/GLOBE_OECD/GLOBEBody/Summary/Jurisdiction", warnings,
                        "JurisdictionName", "Subgroup");
            }
            summary.setTaxingRights(parseSummaryTaxingRights(element, warnings));
            summary.setSafeHarbours(texts(element, "SafeHarbour"));
            summary.setEtrRange(text(element, "ETRRange"));
            Element sbie = child(element, "SBIE");
            if (sbie != null) {
                summary.setSbieNotApplicable(parseBoolean(text(sbie, "NotApplicable"),
                        "/GLOBE_OECD/GLOBEBody/Summary/SBIE/NotApplicable", warnings));
                summary.setSbieNoTopUpTax(parseBoolean(text(sbie, "NoTut"),
                        "/GLOBE_OECD/GLOBEBody/Summary/SBIE/NoTut", warnings));
                warnUnknownChildren(sbie, "/GLOBE_OECD/GLOBEBody/Summary/SBIE", warnings,
                        "NotApplicable", "NoTut");
            }
            summary.setQdmttTopUpTaxRange(text(element, "QDMTTut"));
            summary.setGlobeTopUpTaxRange(text(element, "GLoBETut"));
            summary.setAdditionalDataPoints(parseAdditionalDataPoints(element,
                    "/GLOBE_OECD/GLOBEBody/Summary", warnings));
            summary.setDocSpec(parseDocSpec(child(element, "DocSpec"),
                    "/GLOBE_OECD/GLOBEBody/Summary/DocSpec", warnings));
            warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/Summary", warnings,
                    "RecJurCode", "Jurisdiction", "JurWithTaxingRights", "SafeHarbour", "ETRRange", "SBIE",
                    "QDMTTut", "GLoBETut", "AdditionalDataPoint", "DocSpec");
            values.add(summary);
        }
        return values;
    }

    private List<SummaryTaxingRight> parseSummaryTaxingRights(Element parent, List<String> warnings) {
        List<SummaryTaxingRight> values = new ArrayList<>();
        for (Element element : children(parent, "JurWithTaxingRights")) {
            SummaryTaxingRight taxingRight = new SummaryTaxingRight();
            taxingRight.setJurisdictionName(text(element, "JurisdictionName"));
            taxingRight.setDiffDomesticTut(text(element, "DiffDomesticTut"));
            warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/Summary/JurWithTaxingRights", warnings,
                    "JurisdictionName", "DiffDomesticTut");
            values.add(taxingRight);
        }
        return values;
    }

    private List<JurisdictionSection> parseJurisdictionSections(Element body, List<String> warnings) {
        List<JurisdictionSection> values = new ArrayList<>();
        for (Element element : children(body, "JurisdictionSection")) {
            JurisdictionSection section = new JurisdictionSection();
            section.setRecipientJurisdictionCodes(texts(element, "RecJurCode"));
            section.setJurisdictionCode(text(element, "Jurisdiction"));
            section.setTaxingRights(parseJurisdictionTaxingRights(element, warnings));
            section.setLocalCurrencyCode(text(element, "LocalCurrency"));
            Element globeTax = child(element, "GLoBETax");
            if (globeTax != null) {
                section.setGlobeTax(parseGlobeTax(globeTax, warnings));
            }
            section.setLowTaxJurisdiction(parseLowTaxJurisdiction(child(element, "LowTaxJurisdiction"), warnings));
            section.setAdditionalDataPoints(parseAdditionalDataPoints(element,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection", warnings));
            section.setDocSpec(parseDocSpec(child(element, "DocSpec"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/DocSpec", warnings));
            warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/JurisdictionSection", warnings,
                    "RecJurCode", "Jurisdiction", "JurWithTaxingRights", "LocalCurrency", "GLoBETax",
                    "LowTaxJurisdiction", "AdditionalDataPoint", "DocSpec");
            values.add(section);
        }
        return values;
    }

    private List<JurisdictionTaxingRight> parseJurisdictionTaxingRights(Element parent, List<String> warnings) {
        List<JurisdictionTaxingRight> values = new ArrayList<>();
        for (Element element : children(parent, "JurWithTaxingRights")) {
            JurisdictionTaxingRight taxingRight = new JurisdictionTaxingRight();
            taxingRight.setJurisdictionName(text(element, "JurisdictionName"));
            taxingRight.setSubgroups(parseJurisdictionSubgroups(element, "Subgroup",
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/Subgroup", warnings));
            taxingRight.setReportDifference(parseReportDifference(child(element, "ReportDifference"), warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights", warnings,
                    "JurisdictionName", "Subgroup", "ReportDifference");
            values.add(taxingRight);
        }
        return values;
    }

    private List<JurisdictionSubgroup> parseJurisdictionSubgroups(
            Element parent,
            String elementName,
            String path,
            List<String> warnings) {
        List<JurisdictionSubgroup> values = new ArrayList<>();
        for (Element element : children(parent, elementName)) {
            values.add(parseJurisdictionSubgroup(element, path, warnings));
        }
        return values;
    }

    private JurisdictionSubgroup parseJurisdictionSubgroup(Element element, String path, List<String> warnings) {
        JurisdictionSubgroup subgroup = new JurisdictionSubgroup();
        subgroup.setTin(parseTin(child(element, "TIN"), path + "/TIN", warnings));
        subgroup.setTypeOfSubGroups(texts(element, "TypeofSubGroup"));
        warnUnknownChildren(element, path, warnings, "TIN", "TypeofSubGroup");
        return subgroup;
    }

    private ReportDifference parseReportDifference(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        ReportDifference difference = new ReportDifference();
        difference.setEtrDifference(parseBigDecimal(text(element, "ETRDifference"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/ETRDifference",
                warnings));
        difference.setAdjustedCoveredTaxDifference(parseAdjustedCoveredTaxDifference(
                child(element, "AdjCoveredTaxDifference"), warnings));
        difference.setNetGlobeDifference(parseBigDecimal(text(element, "NetGLoBEDifference"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/NetGLoBEDifference",
                warnings));
        difference.setSbieDifference(parseBigDecimal(text(element, "SBIEDifference"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/SBIEDifference",
                warnings));
        difference.setAdditionalCurrentTopUpTaxDifference(parseBigDecimal(text(element, "AddCurrentTuTDifference"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/AddCurrentTuTDifference",
                warnings));
        difference.setTopUpTaxDifference(parseBigDecimal(text(element, "TuTDifference"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/TuTDifference",
                warnings));
        difference.setElectionsDifference(text(element, "ElectionsDifference"));
        difference.setQrtcIncome(parseBigDecimal(text(element, "QRTCIncome"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/QRTCIncome",
                warnings));
        difference.setExcessNegativeTaxCarryForward(parseBigDecimal(text(element, "ExcessNegTaxCarryForw"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/ExcessNegTaxCarryForw",
                warnings));
        difference.setTransitionDifference(parseBoolean(text(element, "TransitionDifference"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights"
                        + "/ReportDifference/TransitionDifference",
                warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/ReportDifference", warnings,
                "ETRDifference", "AdjCoveredTaxDifference", "NetGLoBEDifference", "SBIEDifference",
                "AddCurrentTuTDifference", "TuTDifference", "ElectionsDifference", "QRTCIncome",
                "ExcessNegTaxCarryForw", "TransitionDifference");
        return difference;
    }

    private AdjustedCoveredTaxDifference parseAdjustedCoveredTaxDifference(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        AdjustedCoveredTaxDifference difference = new AdjustedCoveredTaxDifference();
        difference.setAggregateCurrentTaxExpense(parseBigDecimal(text(element, "AggCurrentTaxExpense"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/ReportDifference"
                        + "/AdjCoveredTaxDifference/AggCurrentTaxExpense",
                warnings));
        difference.setQrtcExpense(parseBigDecimal(text(element, "QRTCExpense"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/ReportDifference"
                        + "/AdjCoveredTaxDifference/QRTCExpense",
                warnings));
        difference.setOtherTaxCredits(parseBigDecimal(text(element, "OtherTaxCredits"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/ReportDifference"
                        + "/AdjCoveredTaxDifference/OtherTaxCredits",
                warnings));
        difference.setDeferredTaxExpense(parseBigDecimal(text(element, "DeferTaxExpense"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/ReportDifference"
                        + "/AdjCoveredTaxDifference/DeferTaxExpense",
                warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/JurWithTaxingRights/ReportDifference"
                        + "/AdjCoveredTaxDifference",
                warnings, "AggCurrentTaxExpense", "QRTCExpense", "OtherTaxCredits", "DeferTaxExpense");
        return difference;
    }

    private GlobeTax parseGlobeTax(Element element, List<String> warnings) {
        GlobeTax globeTax = new GlobeTax();
        List<Etr> etrs = new ArrayList<>();
        for (Element etrElement : children(element, "ETR")) {
            Etr etr = new Etr();
            Element subgroup = child(etrElement, "SubGroup");
            if (subgroup != null) {
                etr.setSubgroup(parseJurisdictionSubgroup(subgroup,
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/SubGroup", warnings));
            }
            etr.setEtrStatus(parseEtrStatus(child(etrElement, "ETRStatus"), warnings));
            etr.setElection(parseEtrElection(child(etrElement, "Election"), warnings));
            warnUnknownChildren(etrElement, "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR", warnings,
                    "SubGroup", "ETRStatus", "Election");
            etrs.add(etr);
        }
        globeTax.setEtrs(etrs);
        globeTax.setInitialInternationalActivity(parseInitialInternationalActivity(
                child(element, "InitialIntActivity"), warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax", warnings,
                "ETR", "InitialIntActivity");
        return globeTax;
    }

    private EtrStatus parseEtrStatus(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        EtrStatus status = new EtrStatus();
        status.setEtrException(parseEtrException(child(element, "ETRException"), warnings));
        status.setEtrComputation(parseEtrComputation(child(element, "ETRComputation"), warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus", warnings,
                "ETRException", "ETRComputation");
        return status;
    }

    private EtrException parseEtrException(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        EtrException exception = new EtrException();
        exception.setDeMinimisSimplifiedNmceCalculation(parseDeMinimisSimplifiedNmceCalculation(
                child(element, "Deminimis-SimplifiedNMCECalc"), warnings));
        exception.setTransitionalCbcrSafeHarbour(parseTransitionalCbcrSafeHarbour(
                child(element, "TransitionalCbCRSafeHarbour"), warnings));
        exception.setUtprSafeHarbour(parseUtprSafeHarbour(child(element, "UTPRSafeHarbour"), warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException", warnings,
                "Deminimis-SimplifiedNMCECalc", "TransitionalCbCRSafeHarbour", "UTPRSafeHarbour");
        return exception;
    }

    private DeMinimisSimplifiedNmceCalculation parseDeMinimisSimplifiedNmceCalculation(
            Element element,
            List<String> warnings) {
        if (element == null) {
            return null;
        }
        DeMinimisSimplifiedNmceCalculation calculation = new DeMinimisSimplifiedNmceCalculation();
        calculation.setBasis(text(element, "Basis"));
        Element average = child(element, "Average");
        if (average != null) {
            calculation.setRevenue(parseBigDecimal(text(average, "Revenue"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                            + "/Deminimis-SimplifiedNMCECalc/Average/Revenue",
                    warnings));
            calculation.setGlobeRevenue(parseBigDecimal(text(average, "GlobeRevenue"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                            + "/Deminimis-SimplifiedNMCECalc/Average/GlobeRevenue",
                    warnings));
            calculation.setNetGlobeIncome(parseBigDecimal(text(average, "NetGlobeIncome"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                            + "/Deminimis-SimplifiedNMCECalc/Average/NetGlobeIncome",
                    warnings));
            calculation.setFinancialAccountingNetIncomeOrLoss(parseBigDecimal(text(average, "FANIL"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                            + "/Deminimis-SimplifiedNMCECalc/Average/FANIL",
                    warnings));
            warnUnknownChildren(average,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                            + "/Deminimis-SimplifiedNMCECalc/Average",
                    warnings, "Revenue", "GlobeRevenue", "NetGlobeIncome", "FANIL");
        }
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/Deminimis-SimplifiedNMCECalc",
                warnings, "Basis", "FinancialData", "Average");
        return calculation.hasAnyValue() ? calculation : null;
    }

    private EtrComputation parseEtrComputation(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        EtrComputation computation = new EtrComputation();
        Element overallComputation = child(element, "OverallComputation");
        if (overallComputation != null) {
            computation.setFinancialAccountingNetIncomeOrLoss(parseBigDecimal(text(overallComputation, "FANIL"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/FANIL",
                    warnings));
            computation.setAdjustedFinancialAccountingNetIncomeOrLoss(parseBigDecimal(
                    text(overallComputation, "AdjustedFANIL"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/AdjustedFANIL",
                    warnings));
            Element netGlobeIncome = child(overallComputation, "NetGlobeIncome");
            if (netGlobeIncome != null) {
                computation.setGlobeIncomeOrLoss(parseBigDecimal(text(netGlobeIncome, "Total"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/NetGlobeIncome/Total",
                        warnings));
                warnUnknownChildren(netGlobeIncome,
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/NetGlobeIncome",
                        warnings, "Total", "Adjustments", "IntShippingIncome");
            }
            Element adjustedCoveredTax = child(overallComputation, "AdjustedCoveredTax");
            if (adjustedCoveredTax != null) {
                computation.setAdjustedCoveredTaxes(parseBigDecimal(text(adjustedCoveredTax, "Total"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/AdjustedCoveredTax/Total",
                        warnings));
                warnUnknownChildren(adjustedCoveredTax,
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/AdjustedCoveredTax",
                        warnings, "Total", "AggregrateCurrentTax", "Adjustments", "PostFilingAdjust",
                        "DeemedDistTax", "DeferTaxAdjustAmt", "TransBlendCFC");
            }
            computation.setIncomeTaxExpense(parseBigDecimal(text(overallComputation, "IncomeTaxExpense"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/IncomeTaxExpense",
                    warnings));
            computation.setEffectiveTaxRate(parseBigDecimal(text(overallComputation, "ETRRate"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/ETRRate",
                    warnings));
            computation.setTopUpTaxPercentage(parseBigDecimal(text(overallComputation, "TopUpTaxPercentage"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/TopUpTaxPercentage",
                    warnings));
            Element substanceExclusion = child(overallComputation, "SubstanceExclusion");
            if (substanceExclusion != null) {
                computation.setSubstanceBasedIncomeExclusion(parseBigDecimal(text(substanceExclusion, "Total"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/SubstanceExclusion/Total",
                        warnings));
                warnUnknownChildren(substanceExclusion,
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/SubstanceExclusion",
                        warnings, "Total", "PayrollCost", "PayrollMarkUp", "TangibleAssetValue",
                        "TangibleAssetMarkup", "PEAllocation", "FTEAllocation");
            }
            computation.setExcessProfits(parseBigDecimal(text(overallComputation, "ExcessProfits"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/ExcessProfits",
                    warnings));
            computation.setTopUpTax(parseBigDecimal(text(overallComputation, "TopUpTax"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation/TopUpTax",
                    warnings));
            Element excessNegativeTaxExpense = child(overallComputation, "ExcessNegTaxExpense");
            if (excessNegativeTaxExpense != null) {
                computation.setExcessNegativeTaxExpensePriorYearBalance(parseBigDecimal(
                        text(excessNegativeTaxExpense, "PriorYearBalance"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/ExcessNegTaxExpense/PriorYearBalance",
                        warnings));
                computation.setExcessNegativeTaxExpenseGeneratedInReportingFiscalYear(parseBigDecimal(
                        text(excessNegativeTaxExpense, "GeneratedInRFY"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/ExcessNegTaxExpense/GeneratedInRFY",
                        warnings));
                computation.setExcessNegativeTaxExpenseUtilizedInReportingFiscalYear(parseBigDecimal(
                        text(excessNegativeTaxExpense, "UtilizedInRFY"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/ExcessNegTaxExpense/UtilizedInRFY",
                        warnings));
                computation.setExcessNegativeTaxExpenseRemaining(parseBigDecimal(
                        text(excessNegativeTaxExpense, "Remaining"),
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/ExcessNegTaxExpense/Remaining",
                        warnings));
                warnUnknownChildren(excessNegativeTaxExpense,
                        "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                                + "/ETRComputation/OverallComputation/ExcessNegTaxExpense",
                        warnings, "PriorYearBalance", "GeneratedInRFY", "UtilizedInRFY", "Remaining");
            }
            warnUnknownChildren(overallComputation,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus"
                            + "/ETRComputation/OverallComputation",
                    warnings, "FANIL", "AdjustedFANIL", "NetGlobeIncome", "IncomeTaxExpense", "ETRRate",
                    "TopUpTaxPercentage", "AdjustedCoveredTax", "SubstanceExclusion", "ExcessProfits",
                    "AdditionalTopUpTax", "QDMTT", "TopUpTax", "ExcessNegTaxExpense");
        }
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRComputation",
                warnings, "CEComputation", "OverallComputation", "Non-MaterialCE");
        return hasEtrComputationValue(computation) ? computation : null;
    }

    private TransitionalCbcrSafeHarbour parseTransitionalCbcrSafeHarbour(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        TransitionalCbcrSafeHarbour safeHarbour = new TransitionalCbcrSafeHarbour();
        safeHarbour.setRevenue(parseBigDecimal(text(element, "Revenue"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/TransitionalCbCRSafeHarbour/Revenue",
                warnings));
        safeHarbour.setProfit(parseBigDecimal(text(element, "Profit"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/TransitionalCbCRSafeHarbour/Profit",
                warnings));
        safeHarbour.setIncomeTax(parseBigDecimal(text(element, "IncomeTax"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/TransitionalCbCRSafeHarbour/IncomeTax",
                warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/TransitionalCbCRSafeHarbour",
                warnings, "Revenue", "Profit", "IncomeTax");
        return safeHarbour;
    }

    private UtprSafeHarbour parseUtprSafeHarbour(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        UtprSafeHarbour safeHarbour = new UtprSafeHarbour();
        safeHarbour.setCitRate(parseBigDecimal(text(element, "CITRate"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/UTPRSafeHarbour/CITRate",
                warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/ETRStatus/ETRException"
                        + "/UTPRSafeHarbour",
                warnings, "CITRate");
        return safeHarbour;
    }

    private EtrElection parseEtrElection(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        EtrElection election = new EtrElection();
        election.setSimplifiedReporting(parseBoolean(text(element, "SimplifiedReporting"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/Election/SimplifiedReporting",
                warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/ETR/Election", warnings,
                "SimplifiedReporting");
        return election;
    }

    private InitialInternationalActivity parseInitialInternationalActivity(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        InitialInternationalActivity activity = new InitialInternationalActivity();
        activity.setStartDate(parseDate(text(element, "StartDate"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity/StartDate", warnings));
        Element referenceJurisdiction = child(element, "ReferenceJurisdiction");
        if (referenceJurisdiction != null) {
            activity.setReferenceJurisdictionCode(text(referenceJurisdiction, "ResCountryCode"));
            activity.setReferenceTangibleAssetValue(parseBigDecimal(text(referenceJurisdiction, "TangibleAssetValue"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity"
                            + "/ReferenceJurisdiction/TangibleAssetValue",
                    warnings));
            warnUnknownChildren(referenceJurisdiction,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity"
                            + "/ReferenceJurisdiction",
                    warnings, "ResCountryCode", "TangibleAssetValue");
        }
        List<InitialInternationalActivityJurisdiction> otherJurisdictions = new ArrayList<>();
        for (Element jurisdictionElement : children(element, "OtherJurisdiction")) {
            InitialInternationalActivityJurisdiction jurisdiction =
                    new InitialInternationalActivityJurisdiction();
            jurisdiction.setJurisdictionCode(text(jurisdictionElement, "ResCountryCode"));
            jurisdiction.setTangibleAssetValue(parseBigDecimal(text(jurisdictionElement, "TangibleAssetValue"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity"
                            + "/OtherJurisdiction/TangibleAssetValue",
                    warnings));
            warnUnknownChildren(jurisdictionElement,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity/OtherJurisdiction",
                    warnings, "ResCountryCode", "TangibleAssetValue");
            otherJurisdictions.add(jurisdiction);
        }
        activity.setOtherJurisdictions(otherJurisdictions);
        activity.setNumberOfJurisdictions(parseInteger(text(element, "RFYNumberOfJurisdictions"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity/RFYNumberOfJurisdictions",
                warnings));
        activity.setSumTangibleAssetValue(parseBigDecimal(text(element, "RFYSumTangibleAssetValue"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity"
                        + "/RFYSumTangibleAssetValue",
                warnings));
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/GLoBETax/InitialIntActivity", warnings,
                "StartDate", "ReferenceJurisdiction", "OtherJurisdiction", "RFYNumberOfJurisdictions",
                "RFYSumTangibleAssetValue");
        return activity;
    }

    private LowTaxJurisdiction parseLowTaxJurisdiction(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        LowTaxJurisdiction lowTaxJurisdiction = new LowTaxJurisdiction();
        lowTaxJurisdiction.setTopUpTaxAmount(parseBigDecimal(text(element, "TopUpTaxAmount"),
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/TopUpTaxAmount", warnings));
        List<LowTaxConstituentEntity> entities = new ArrayList<>();
        for (Element ltceElement : children(element, "LTCE")) {
            LowTaxConstituentEntity entity = new LowTaxConstituentEntity();
            entity.setTin(parseTin(child(ltceElement, "TIN"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/TIN", warnings));
            entity.setIirAllocations(parseIirAllocations(ltceElement, warnings));
            warnUnknownChildren(ltceElement,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE", warnings,
                    "TIN", "IIR");
            entities.add(entity);
        }
        lowTaxJurisdiction.setLowTaxConstituentEntities(entities);
        lowTaxJurisdiction.setUtpr(parseUtprJurisdiction(child(element, "UTPR"), warnings));
        warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction", warnings,
                "TopUpTaxAmount", "LTCE", "UTPR");
        return lowTaxJurisdiction;
    }

    private List<IirAllocation> parseIirAllocations(Element parent, List<String> warnings) {
        List<IirAllocation> values = new ArrayList<>();
        for (Element element : children(parent, "IIR")) {
            IirAllocation allocation = new IirAllocation();
            allocation.setNetGlobeIncome(parseBigDecimal(text(element, "NetGlobeIncome"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR/NetGlobeIncome",
                    warnings));
            allocation.setTopUpTax(parseBigDecimal(text(element, "TopUpTax"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR/TopUpTax",
                    warnings));
            allocation.setParentEntities(parseParentEntityAllocations(element, warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR", warnings,
                    "NetGlobeIncome", "TopUpTax", "ParentEntity");
            values.add(allocation);
        }
        return values;
    }

    private List<ParentEntityAllocation> parseParentEntityAllocations(Element parent, List<String> warnings) {
        List<ParentEntityAllocation> values = new ArrayList<>();
        for (Element element : children(parent, "ParentEntity")) {
            ParentEntityAllocation allocation = new ParentEntityAllocation();
            allocation.setTin(parseTin(child(element, "TIN"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR/ParentEntity/TIN",
                    warnings));
            allocation.setResidenceCountryCode(text(element, "ResCountryCode"));
            allocation.setOtherOwnershipAllocation(parseBigDecimal(text(element, "OtherOwnershipAllocation"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR"
                            + "/ParentEntity/OtherOwnershipAllocation",
                    warnings));
            allocation.setInclusionRatio(parseBigDecimal(text(element, "InclusionRatio"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR"
                            + "/ParentEntity/InclusionRatio",
                    warnings));
            allocation.setTopUpTaxShare(parseBigDecimal(text(element, "TopUpTaxShare"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR"
                            + "/ParentEntity/TopUpTaxShare",
                    warnings));
            allocation.setIirOffset(parseBigDecimal(text(element, "IIROffSet"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR"
                            + "/ParentEntity/IIROffSet",
                    warnings));
            allocation.setTopUpTax(parseBigDecimal(text(element, "TopUpTax"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR"
                            + "/ParentEntity/TopUpTax",
                    warnings));
            warnUnknownChildren(element,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/LTCE/IIR/ParentEntity",
                    warnings, "TIN", "ResCountryCode", "OtherOwnershipAllocation", "InclusionRatio",
                    "TopUpTaxShare", "IIROffSet", "TopUpTax");
            values.add(allocation);
        }
        return values;
    }

    private UtprJurisdiction parseUtprJurisdiction(Element element, List<String> warnings) {
        if (element == null) {
            return null;
        }
        UtprJurisdiction jurisdiction = new UtprJurisdiction();
        Element safeHarbour = child(element, "UTPRSafeHarbour");
        Element calculation = child(element, "UTPRCalculation");
        if (safeHarbour != null) {
            jurisdiction.setMode(UtprJurisdiction.MODE_SAFE_HARBOUR);
            jurisdiction.setCitRate(parseBigDecimal(text(safeHarbour, "CITRate"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/UTPR"
                            + "/UTPRSafeHarbour/CITRate",
                    warnings));
            warnUnknownChildren(safeHarbour,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/UTPR/UTPRSafeHarbour",
                    warnings, "CITRate");
        }
        if (calculation != null) {
            jurisdiction.setMode(UtprJurisdiction.MODE_CALCULATION);
            jurisdiction.setTotalUtprTopUpTax(parseBigDecimal(text(calculation, "TotalUTPRTopUpTax"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/UTPR"
                            + "/UTPRCalculation/TotalUTPRTopUpTax",
                    warnings));
            jurisdiction.setArticle251TopUpTax(parseBigDecimal(text(calculation, "Article2.5.1TopUpTax"),
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/UTPR"
                            + "/UTPRCalculation/Article2.5.1TopUpTax",
                    warnings));
            warnUnknownChildren(calculation,
                    "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/UTPR/UTPRCalculation",
                    warnings, "TotalUTPRTopUpTax", "Article2.5.1TopUpTax");
        }
        warnUnknownChildren(element,
                "/GLOBE_OECD/GLOBEBody/JurisdictionSection/LowTaxJurisdiction/UTPR", warnings,
                "UTPRSafeHarbour", "UTPRCalculation");
        return jurisdiction;
    }

    private List<UTPRAttribution> parseUtprAttributions(Element body, List<String> warnings) {
        List<UTPRAttribution> values = new ArrayList<>();
        for (Element element : children(body, "UTPRAttribution")) {
            UTPRAttribution attribution = new UTPRAttribution();
            attribution.setRecipientJurisdictionCodes(texts(element, "RecJurCode"));
            attribution.setAttributionLines(parseUtprAttributionLines(element, warnings));
            attribution.setAdditionalDataPoints(parseAdditionalDataPoints(element,
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution", warnings));
            attribution.setDocSpec(parseDocSpec(child(element, "DocSpec"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/DocSpec", warnings));
            warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/UTPRAttribution", warnings,
                    "RecJurCode", "Attribution", "AdditionalDataPoint", "DocSpec");
            values.add(attribution);
        }
        return values;
    }

    private List<UtprAttributionLine> parseUtprAttributionLines(Element parent, List<String> warnings) {
        List<UtprAttributionLine> values = new ArrayList<>();
        for (Element element : children(parent, "Attribution")) {
            UtprAttributionLine line = new UtprAttributionLine();
            line.setJurisdictionCode(text(element, "ResCountryCode"));
            line.setUtprTopUpTaxCarryForward(parseBigDecimal(text(element, "UTPRTopUpTaxCarryForward"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/UTPRTopUpTaxCarryForward", warnings));
            line.setEmployees(parseBigDecimal(text(element, "Employees"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/Employees", warnings));
            line.setTangibleAssetValue(parseBigDecimal(text(element, "TangibleAssetValue"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/TangibleAssetValue", warnings));
            line.setUtprPercentage(parseBigDecimal(text(element, "UTPRPercentage"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/UTPRPercentage", warnings));
            line.setAllocatedTopUpTaxAmount(parseBigDecimal(text(element, "UTPRTopUpTaxAttributed"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/UTPRTopUpTaxAttributed", warnings));
            line.setAdditionalCashTaxExpense(parseBigDecimal(text(element, "AddCashTaxExpense"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/AddCashTaxExpense", warnings));
            line.setUtprTopUpTaxCarriedForward(parseBigDecimal(text(element, "UTPRTopUpTaxCarriedForward"),
                    "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution/UTPRTopUpTaxCarriedForward", warnings));
            warnUnknownChildren(element, "/GLOBE_OECD/GLOBEBody/UTPRAttribution/Attribution", warnings,
                    "ResCountryCode", "UTPRTopUpTaxCarryForward", "Employees", "TangibleAssetValue",
                    "UTPRPercentage", "UTPRTopUpTaxAttributed", "AddCashTaxExpense",
                    "UTPRTopUpTaxCarriedForward");
            values.add(line);
        }
        return values;
    }

    private List<AdditionalDataPoint> parseAdditionalDataPoints(
            Element parent,
            String parentPath,
            List<String> warnings) {
        List<AdditionalDataPoint> values = new ArrayList<>();
        for (Element element : children(parent, "AdditionalDataPoint")) {
            AdditionalDataPoint point = new AdditionalDataPoint();
            String path = parentPath + "/AdditionalDataPoint";
            point.setDescription(text(element, "Description"));
            point.setAmount(parseBigDecimal(text(element, "Amount"), path + "/Amount", warnings));
            point.setPercentage(parseBigDecimal(text(element, "Percentage"), path + "/Percentage", warnings));
            point.setText(text(element, "Text"));
            point.setBooleanValue(parseBoolean(text(element, "Boolean"), path + "/Boolean", warnings));
            warnUnknownChildren(element, path, warnings, "Description", "Amount", "Percentage", "Text", "Boolean");
            values.add(point);
        }
        return values;
    }

    private DocSpec parseDocSpec(Element element, String path, List<String> warnings) {
        if (element == null) {
            return null;
        }
        DocSpec docSpec = new DocSpec();
        docSpec.setDocTypeIndic(text(element, "DocTypeIndic"));
        docSpec.setDocRefId(text(element, "DocRefId"));
        docSpec.setCorrDocRefId(text(element, "CorrDocRefId"));
        warnUnknownChildren(element, path, warnings, "DocTypeIndic", "DocRefId", "CorrDocRefId");
        return docSpec;
    }

    private List<Tin> parseTins(Element parent, String path, List<String> warnings) {
        List<Tin> values = new ArrayList<>();
        for (Element element : children(parent, "TIN")) {
            values.add(parseTin(element, path, warnings));
        }
        return values;
    }

    private Tin parseTin(Element element, String path, List<String> warnings) {
        if (element == null) {
            return null;
        }
        Tin tin = new Tin();
        tin.setValue(text(element));
        tin.setIssuedBy(attr(element, "issuedBy"));
        tin.setUnknown(parseBoolean(attr(element, "unknown"), path + "@unknown", warnings));
        tin.setTypeOfTin(attr(element, "TypeOfTIN"));
        return tin;
    }

    private List<String> texts(Element parent, String localName) {
        List<String> values = new ArrayList<>();
        for (Element child : children(parent, localName)) {
            String value = text(child);
            if (value != null) {
                values.add(value);
            }
        }
        return values;
    }

    private String text(Element parent, String localName) {
        Element child = child(parent, localName);
        return child != null ? text(child) : null;
    }

    private String text(Element element) {
        return element != null ? clean(element.getTextContent()) : null;
    }

    private String attr(Element element, String name) {
        if (element == null || !element.hasAttribute(name)) {
            return null;
        }
        return clean(element.getAttribute(name));
    }

    private LocalDate parseDate(String value, String path, List<String> warnings) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            addWarning(warnings, path + " ignore: date invalide '" + value + "'.");
            return null;
        }
    }

    private LocalDateTime parseDateTime(String value, String path, List<String> warnings) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException ignored) {
            try {
                return OffsetDateTime.parse(value).toLocalDateTime();
            } catch (DateTimeParseException exception) {
                addWarning(warnings, path + " ignore: date-heure invalide '" + value + "'.");
                return null;
            }
        }
    }

    private Boolean parseBoolean(String value, String path, List<String> warnings) {
        if (value == null) {
            return null;
        }
        String normalizedValue = value.trim().toLowerCase();
        if ("true".equals(normalizedValue) || "1".equals(normalizedValue)) {
            return Boolean.TRUE;
        }
        if ("false".equals(normalizedValue) || "0".equals(normalizedValue)) {
            return Boolean.FALSE;
        }
        addWarning(warnings, path + " ignore: booleen invalide '" + value + "'.");
        return null;
    }

    private BigDecimal parseBigDecimal(String value, String path, List<String> warnings) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            addWarning(warnings, path + " ignore: nombre invalide '" + value + "'.");
            return null;
        }
    }

    private Integer parseInteger(String value, String path, List<String> warnings) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            addWarning(warnings, path + " ignore: entier invalide '" + value + "'.");
            return null;
        }
    }

    private Element child(Element parent, String localName) {
        List<Element> children = children(parent, localName);
        return children.isEmpty() ? null : children.get(0);
    }

    private List<Element> children(Element parent, String localName) {
        List<Element> values = new ArrayList<>();
        if (parent == null) {
            return values;
        }
        NodeList nodeList = parent.getChildNodes();
        for (int index = 0; index < nodeList.getLength(); index++) {
            Node node = nodeList.item(index);
            if (node instanceof Element element && isNamed(element, localName)) {
                values.add(element);
            }
        }
        return values;
    }

    private boolean isNamed(Element element, String expectedLocalName) {
        return expectedLocalName.equals(localName(element));
    }

    private String localName(Node node) {
        String localName = node.getLocalName();
        if (localName != null) {
            return localName;
        }
        String nodeName = node.getNodeName();
        int prefixSeparator = nodeName != null ? nodeName.indexOf(':') : -1;
        return prefixSeparator >= 0 ? nodeName.substring(prefixSeparator + 1) : nodeName;
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    private boolean hasEtrComputationValue(EtrComputation computation) {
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

    private void warnUnknownChildren(Element element, String path, List<String> warnings, String... knownChildren) {
        Set<String> knownNames = new HashSet<>(Arrays.asList(knownChildren));
        NodeList childNodes = element.getChildNodes();
        for (int index = 0; index < childNodes.getLength(); index++) {
            Node node = childNodes.item(index);
            if (node instanceof Element && !knownNames.contains(localName(node))) {
                addWarning(warnings, "Element XML ignore: " + path + "/" + localName(node));
            }
        }
    }

    private void addWarning(List<String> warnings, String warning) {
        if (warnings != null && warning != null && !warnings.contains(warning)) {
            warnings.add(warning);
        }
    }

    private static final class SilentErrorHandler implements ErrorHandler {

        @Override
        public void warning(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }
    }
}
