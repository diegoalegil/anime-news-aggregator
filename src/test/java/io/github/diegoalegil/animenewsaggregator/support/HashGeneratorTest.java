package io.github.diegoalegil.animenewsaggregator.support;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HashGeneratorTest {

    private final HashGenerator hashGenerator = new HashGenerator();

    @Test
    void matchesKnownSha256Vector() {
        // Standard SHA-256("abc") test vector.
        assertThat(hashGenerator.sha256Hex("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }

    @Test
    void isDeterministicForSameInput() {
        assertThat(hashGenerator.sha256Hex("anime news"))
                .isEqualTo(hashGenerator.sha256Hex("anime news"));
    }

    @Test
    void producesSixtyFourHexCharacters() {
        assertThat(hashGenerator.sha256Hex("anything")).hasSize(64).matches("[0-9a-f]{64}");
    }

    @Test
    void differentInputsProduceDifferentHashes() {
        assertThat(hashGenerator.sha256Hex("one")).isNotEqualTo(hashGenerator.sha256Hex("two"));
    }

    @Test
    void handlesNullAsEmptyString() {
        assertThat(hashGenerator.sha256Hex(null)).isEqualTo(hashGenerator.sha256Hex(""));
    }
}
