package fr.openglobexml.service.crm;

import fr.openglobexml.model.crm.CrmAnomaly;
import fr.openglobexml.model.crm.CrmAnomalyDetails;
import fr.openglobexml.model.crm.CrmControlResult;
import fr.openglobexml.model.crm.CrmDepositIdentification;
import fr.openglobexml.model.crm.CrmDepositQuality;
import fr.openglobexml.model.crm.CrmGir;
import fr.openglobexml.model.crm.CrmInfo;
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
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CrmImportService {

    private static final String FEATURE_DISALLOW_DOCTYPE =
            "http://apache.org/xml/features/disallow-doctype-decl";
    private static final String FEATURE_EXTERNAL_GENERAL_ENTITIES =
            "http://xml.org/sax/features/external-general-entities";
    private static final String FEATURE_EXTERNAL_PARAMETER_ENTITIES =
            "http://xml.org/sax/features/external-parameter-entities";
    private static final String FEATURE_LOAD_EXTERNAL_DTD =
            "http://apache.org/xml/features/nonvalidating/load-external-dtd";

    public CrmImportResult importCrm(InputStream inputStream, String originalFileName) {
        CrmImportResult result = new CrmImportResult();
        result.setOriginalFileName(originalFileName);

        if (inputStream == null) {
            return failure(result, "Aucun fichier CRM n'a ete transmis.");
        }
        if (!isXmlFile(originalFileName)) {
            return failure(result, "Le CRM doit etre un fichier XML simple avec l'extension .xml.");
        }

        try {
            Document document = parseDocument(inputStream);
            Element root = document.getDocumentElement();
            if (root == null || !isNamed(root, "crmGir")) {
                return failure(result, "Le document XML ne contient pas de racine crmGir.");
            }

            List<String> messages = new ArrayList<>();
            CrmGir crm = parseCrm(root, messages);
            result.setCrm(crm);
            result.setMessages(messages);
            result.setSuccess(true);
            return result;
        } catch (IllegalArgumentException exception) {
            return failure(result, exception.getMessage());
        }
    }

    private Document parseDocument(InputStream inputStream) {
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
            return builder.parse(inputStream);
        } catch (ParserConfigurationException | SAXException | IOException exception) {
            throw new IllegalArgumentException("Impossible de parser le document XML CRM.", exception);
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

    private CrmGir parseCrm(Element root, List<String> messages) {
        CrmGir crm = new CrmGir();
        crm.setInformation(parseInformation(child(root, "InformationsCRM"), messages));
        crm.setDepositIdentification(parseDepositIdentification(child(root, "IdentificationDepot"), messages));
        crm.setDepositQuality(parseDepositQuality(child(root, "QualiteDepot"), messages));
        return crm;
    }

    private CrmInfo parseInformation(Element element, List<String> messages) {
        CrmInfo information = new CrmInfo();
        if (element == null) {
            return information;
        }
        information.setCrmDate(parseDateTime(text(element, "CRMdate"),
                "InformationsCRM/CRMdate", messages));
        information.setCrmName(text(element, "CRMnom"));
        return information;
    }

    private CrmDepositIdentification parseDepositIdentification(Element element, List<String> messages) {
        CrmDepositIdentification identification = new CrmDepositIdentification();
        if (element == null) {
            return identification;
        }
        identification.setDeclarantSiren(text(element, "SIRENdeclarant"));
        identification.setOriginalSubmittedFileName(text(element, "FichierDeposeNomInitial"));
        identification.setFiscalYearStartDate(parseDate(text(element, "ExerciceDeclareDateOuverture"),
                "IdentificationDepot/ExerciceDeclareDateOuverture", messages));
        identification.setFiscalYearEndDate(parseDate(text(element, "ExerciceDeclareDateCloture"),
                "IdentificationDepot/ExerciceDeclareDateCloture", messages));
        identification.setMessageRefId(text(element, "MessageRefID"));
        return identification;
    }

    private CrmDepositQuality parseDepositQuality(Element element, List<String> messages) {
        CrmDepositQuality quality = new CrmDepositQuality();
        if (element == null) {
            return quality;
        }
        quality.setResult(mapControlResult(text(element, "ResultatControles")));
        quality.setAnomalyDetails(parseAnomalyDetails(child(element, "DetailsAnomalies"), messages));
        return quality;
    }

    private CrmAnomalyDetails parseAnomalyDetails(Element element, List<String> messages) {
        CrmAnomalyDetails details = new CrmAnomalyDetails();
        if (element == null) {
            return details;
        }
        details.setAnomalyCount(parseInteger(text(element, "NombreAnomalies"),
                "QualiteDepot/DetailsAnomalies/NombreAnomalies", messages));
        List<CrmAnomaly> anomalies = new ArrayList<>();
        for (Element anomalyElement : children(element, "Anomalie")) {
            CrmAnomaly anomaly = new CrmAnomaly();
            anomaly.setDocRefId(text(anomalyElement, "DocRefID"));
            anomaly.setCode(text(anomalyElement, "AnomalieCode"));
            anomaly.setDescription(text(anomalyElement, "AnomalieDescriptif"));
            anomalies.add(anomaly);
        }
        details.setAnomalies(anomalies);
        return details;
    }

    private CrmControlResult mapControlResult(String value) {
        String normalizedValue = normalize(value);
        if ("ACCEPTE".equals(normalizedValue)) {
            return CrmControlResult.ACCEPTED;
        }
        if ("REJETE".equals(normalizedValue)) {
            return CrmControlResult.REJECTED;
        }
        return CrmControlResult.UNKNOWN;
    }

    private LocalDate parseDate(String value, String path, List<String> messages) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            addMessage(messages, path + " ignore: date invalide '" + value + "'.");
            return null;
        }
    }

    private LocalDateTime parseDateTime(String value, String path, List<String> messages) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException ignored) {
            try {
                return OffsetDateTime.parse(value).toLocalDateTime();
            } catch (DateTimeParseException exception) {
                addMessage(messages, path + " ignore: date-heure invalide '" + value + "'.");
                return null;
            }
        }
    }

    private int parseInteger(String value, String path, List<String> messages) {
        if (value == null) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(value.trim()));
        } catch (NumberFormatException exception) {
            addMessage(messages, path + " ignore: entier invalide '" + value + "'.");
            return 0;
        }
    }

    private String text(Element parent, String localName) {
        Element child = child(parent, localName);
        return child != null ? text(child) : null;
    }

    private String text(Element element) {
        return element != null ? clean(element.getTextContent()) : null;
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

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String withoutAccents = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.toUpperCase(Locale.ROOT);
    }

    private boolean isXmlFile(String fileName) {
        return fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".xml");
    }

    private CrmImportResult failure(CrmImportResult result, String message) {
        result.setSuccess(false);
        result.setCrm(null);
        result.addMessage(message);
        return result;
    }

    private void addMessage(List<String> messages, String message) {
        if (messages != null && message != null && !message.isBlank()) {
            messages.add(message);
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
