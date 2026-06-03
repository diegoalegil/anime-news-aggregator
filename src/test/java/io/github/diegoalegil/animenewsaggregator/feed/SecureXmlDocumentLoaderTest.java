package io.github.diegoalegil.animenewsaggregator.feed;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecureXmlDocumentLoaderTest {

    private final SecureXmlDocumentLoader loader = new SecureXmlDocumentLoader();

    @Test
    void parsesWellFormedDocument() {
        Document document = loader.load(FeedFixtures.bytes("rss-sample.xml"));
        assertThat(document.getDocumentElement().getTagName()).isEqualTo("rss");
    }

    @Test
    void rejectsXxeExternalEntityDoctype() {
        assertThatThrownBy(() -> loader.load(FeedFixtures.bytes("xxe-doctype.xml")))
                .isInstanceOf(FeedParseException.class);
    }

    @Test
    void rejectsEntityExpansionAttack() {
        assertThatThrownBy(() -> loader.load(FeedFixtures.bytes("billion-laughs.xml")))
                .isInstanceOf(FeedParseException.class);
    }

    @Test
    void rejectsNotWellFormedXml() {
        assertThatThrownBy(() -> loader.load(FeedFixtures.bytes("not-well-formed.xml")))
                .isInstanceOf(FeedParseException.class);
    }
}
