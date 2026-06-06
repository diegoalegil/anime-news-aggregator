package io.github.diegoalegil.animefeed.text;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HashGeneratorTest {

    @Test
    void producesKnownSha256() {
        // Well-known SHA-256 of "abc".
        assertThat(HashGenerator.sha256Hex("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }

    @Test
    void isStableAndHexLength() {
        assertThat(HashGenerator.sha256Hex("anime")).hasSize(64);
        assertThat(HashGenerator.sha256Hex("anime")).isEqualTo(HashGenerator.sha256Hex("anime"));
    }

    @Test
    void treatsNullAsEmpty() {
        assertThat(HashGenerator.sha256Hex(null)).isEqualTo(HashGenerator.sha256Hex(""));
    }
}
