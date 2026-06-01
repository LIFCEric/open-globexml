package fr.openglobexml.service.export;

import fr.openglobexml.service.validation.ValidationResult;

import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates generated GIR XML against the bundled OECD XSD resources.
 */
public class GlobeXmlValidationService {

    private static final String XSD_RESOURCE_PATH = "xsd/";
    private static final String MAIN_SCHEMA = "GLOBEXML_v1.0.xsd";
    private static final List<String> REQUIRED_SCHEMAS = List.of(
            MAIN_SCHEMA,
            "oecdglobetypes_v5.0.xsd",
            "isoglobetypes_v1.1.xsd"
    );

    public ValidationResult validateXmlAgainstXsd(String xml) {
        ValidationResult result = new ValidationResult();
        if (xml == null || xml.isBlank()) {
            result.addBlocking("xml", "xml.empty", "Le XML a valider est vide.");
            return result;
        }

        try {
            Schema schema = buildSchema();
            Validator validator = schema.newValidator();
            validator.setErrorHandler(new CollectingErrorHandler(result));
            setValidatorProperty(validator, XMLConstants.ACCESS_EXTERNAL_DTD, "");
            setValidatorProperty(validator, XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.validate(new StreamSource(new StringReader(xml)));
        } catch (SAXException exception) {
            result.addBlocking("xml", "xml.xsd.invalid", exception.getMessage());
        } catch (IOException exception) {
            result.addBlocking("xml", "xml.xsd.io", "Impossible de lire le XML ou les schemas XSD : "
                    + exception.getMessage());
        }

        return result;
    }

    private Schema buildSchema() throws SAXException, IOException {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        setSchemaFactoryProperty(factory, XMLConstants.ACCESS_EXTERNAL_DTD, "");
        setSchemaFactoryProperty(factory, XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setResourceResolver(new ClasspathXsdResolver());

        for (String schemaName : REQUIRED_SCHEMAS) {
            loadSchemaBytes(schemaName);
        }

        ResourceSource mainSource = loadSchemaBytes(MAIN_SCHEMA);
        Source source = new StreamSource(new ByteArrayInputStream(mainSource.bytes()));
        source.setSystemId(mainSource.systemId());
        return factory.newSchema(source);
    }

    private ResourceSource loadSchemaBytes(String schemaName) throws IOException {
        String resourceName = XSD_RESOURCE_PATH + schemaName;
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL resource = classLoader.getResource(resourceName);
        if (resource == null) {
            resource = GlobeXmlValidationService.class.getClassLoader().getResource(resourceName);
        }
        if (resource == null) {
            throw new IOException("Schema XSD introuvable dans les ressources : " + resourceName);
        }
        try (InputStream stream = resource.openStream()) {
            return new ResourceSource(stream.readAllBytes(), resource.toExternalForm());
        }
    }

    private void setSchemaFactoryProperty(SchemaFactory factory, String name, String value) {
        try {
            factory.setProperty(name, value);
        } catch (SAXException | IllegalArgumentException ignored) {
            // Keep compatibility with JAXP providers that do not expose these properties.
        }
    }

    private void setValidatorProperty(Validator validator, String name, String value) {
        try {
            validator.setProperty(name, value);
        } catch (SAXException | IllegalArgumentException ignored) {
            // Keep compatibility with JAXP providers that do not expose these properties.
        }
    }

    private final class ClasspathXsdResolver implements LSResourceResolver {
        @Override
        public LSInput resolveResource(
                String type,
                String namespaceURI,
                String publicId,
                String systemId,
                String baseURI) {
            if (systemId == null || systemId.isBlank()) {
                return null;
            }
            String schemaName = systemId.substring(systemId.lastIndexOf('/') + 1);
            if (!REQUIRED_SCHEMAS.contains(schemaName)) {
                return null;
            }
            try {
                ResourceSource source = loadSchemaBytes(schemaName);
                return new ByteArrayLsInput(publicId, source.systemId(), source.bytes());
            } catch (IOException exception) {
                return null;
            }
        }
    }

    private static final class ByteArrayLsInput implements LSInput {

        private final String publicId;
        private final String systemId;
        private final byte[] bytes;
        private String baseUri;
        private String encoding = StandardCharsets.UTF_8.name();
        private boolean certifiedText;

        private ByteArrayLsInput(String publicId, String systemId, byte[] bytes) {
            this.publicId = publicId;
            this.systemId = systemId;
            this.bytes = bytes;
        }

        @Override
        public Reader getCharacterStream() {
            return null;
        }

        @Override
        public void setCharacterStream(Reader characterStream) {
        }

        @Override
        public InputStream getByteStream() {
            return new ByteArrayInputStream(bytes);
        }

        @Override
        public void setByteStream(InputStream byteStream) {
        }

        @Override
        public String getStringData() {
            return null;
        }

        @Override
        public void setStringData(String stringData) {
        }

        @Override
        public String getSystemId() {
            return systemId;
        }

        @Override
        public void setSystemId(String systemId) {
        }

        @Override
        public String getPublicId() {
            return publicId;
        }

        @Override
        public void setPublicId(String publicId) {
        }

        @Override
        public String getBaseURI() {
            return baseUri;
        }

        @Override
        public void setBaseURI(String baseURI) {
            this.baseUri = baseURI;
        }

        @Override
        public String getEncoding() {
            return encoding;
        }

        @Override
        public void setEncoding(String encoding) {
            this.encoding = encoding;
        }

        @Override
        public boolean getCertifiedText() {
            return certifiedText;
        }

        @Override
        public void setCertifiedText(boolean certifiedText) {
            this.certifiedText = certifiedText;
        }
    }

    private static final class CollectingErrorHandler implements ErrorHandler {

        private final ValidationResult result;

        private CollectingErrorHandler(ValidationResult result) {
            this.result = result;
        }

        @Override
        public void warning(SAXParseException exception) {
            result.addWarning("xml", "xml.xsd.warning", format(exception));
        }

        @Override
        public void error(SAXParseException exception) {
            result.addBlocking("xml", "xml.xsd.error", format(exception));
        }

        @Override
        public void fatalError(SAXParseException exception) {
            result.addBlocking("xml", "xml.xsd.fatal", format(exception));
        }

        private String format(SAXParseException exception) {
            List<String> parts = new ArrayList<>();
            if (exception.getLineNumber() > 0) {
                parts.add("ligne " + exception.getLineNumber());
            }
            if (exception.getColumnNumber() > 0) {
                parts.add("colonne " + exception.getColumnNumber());
            }
            parts.add(exception.getMessage());
            return String.join(" - ", parts);
        }
    }

    private record ResourceSource(byte[] bytes, String systemId) {
    }
}
