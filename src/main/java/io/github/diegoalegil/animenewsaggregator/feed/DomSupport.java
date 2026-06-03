package io.github.diegoalegil.animenewsaggregator.feed;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

/**
 * Small namespace-aware helpers for reading direct child elements and attributes
 * from a DOM tree. Shared by the feed parsers.
 */
final class DomSupport {

    private DomSupport() {
    }

    static List<Element> childElements(Element parent, String namespaceUri, String localName) {
        List<Element> result = new ArrayList<>();
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && matches((Element) node, namespaceUri, localName)) {
                result.add((Element) node);
            }
        }
        return result;
    }

    static String childText(Element parent, String localName) {
        return childText(parent, null, localName);
    }

    static String childText(Element parent, String namespaceUri, String localName) {
        Element child = firstChild(parent, namespaceUri, localName);
        return child == null ? null : trimToNull(child.getTextContent());
    }

    static Element firstChild(Element parent, String namespaceUri, String localName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && matches((Element) node, namespaceUri, localName)) {
                return (Element) node;
            }
        }
        return null;
    }

    static String attr(Element element, String name) {
        return trimToNull(element.getAttribute(name));
    }

    static String localName(Element element) {
        return element.getLocalName() != null ? element.getLocalName() : element.getTagName();
    }

    static String firstNonBlank(String... values) {
        for (String value : values) {
            String trimmed = trimToNull(value);
            if (trimmed != null) {
                return trimmed;
            }
        }
        return null;
    }

    static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean matches(Element element, String namespaceUri, String localName) {
        if (!localName.equals(localName(element))) {
            return false;
        }
        return namespaceUri == null
                ? element.getNamespaceURI() == null
                : namespaceUri.equals(element.getNamespaceURI());
    }
}
