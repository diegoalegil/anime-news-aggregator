package io.github.diegoalegil.animenewsaggregator.feed;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Loads feed XML into a DOM {@link Document} using a hardened parser.
 *
 * <p>This is the most security-sensitive component in the service: it disables
 * DTDs entirely, which blocks XML External Entity (XXE) and entity-expansion
 * ("billion laughs") attacks. Namespace awareness is enabled so the feed parsers
 * can read extension elements such as {@code media:thumbnail} and
 * {@code dc:creator}.
 */
@Component
public class SecureXmlDocumentLoader {

    private static final ErrorHandler RETHROWING_ERROR_HANDLER = new ErrorHandler() {
        @Override
        public void warning(SAXParseException exception) {
            // Warnings are not fatal and are ignored.
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }
    };

    public Document load(byte[] xml) {
        try {
            DocumentBuilder builder = secureFactory().newDocumentBuilder();
            // Rethrow parse errors as SAXException instead of printing them to stderr,
            // so failures surface only as a FeedParseException.
            builder.setErrorHandler(RETHROWING_ERROR_HANDLER);
            Document document = builder.parse(new ByteArrayInputStream(xml));
            document.getDocumentElement().normalize();
            return document;
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new FeedParseException("Feed XML could not be parsed", e);
        }
    }

    private static DocumentBuilderFactory secureFactory() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        // Disallowing the DOCTYPE declaration is the strongest XXE defence and
        // also blocks entity-expansion attacks.
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        return factory;
    }
}
