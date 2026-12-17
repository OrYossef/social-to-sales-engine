package com.dreamisland.socialsales.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.dreamisland.socialsales.config.MetaProperties;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class WebhookSignatureVerifierTest {

    private final WebhookSignatureVerifier verifier =
            new WebhookSignatureVerifier(new MetaProperties("test-app-secret", "test-verify-token"));

    private final byte[] body = "{\"object\":\"instagram\",\"text\":\"תודה רבה!\"}".getBytes(StandardCharsets.UTF_8);

    @Test
    void acceptsSignatureComputedWithAppSecret() {
        assertThat(verifier.isValid(body, verifier.sign(body))).isTrue();
    }

    @Test
    void matchesIndependentlyComputedSignature() {
        // printf '{}' | openssl dgst -sha256 -hmac test-app-secret
        byte[] emptyObject = "{}".getBytes(StandardCharsets.UTF_8);
        assertThat(verifier.sign(emptyObject))
                .isEqualTo("sha256=c1ea56948b53132ad57904aac904aa087052a6f88de4d1236961d54b6003c28c");
    }

    @Test
    void rejectsSignatureOfDifferentBody() {
        String signature = verifier.sign("{}".getBytes(StandardCharsets.UTF_8));
        assertThat(verifier.isValid(body, signature)).isFalse();
    }

    @Test
    void rejectsSignatureWithOtherSecret() {
        WebhookSignatureVerifier other = new WebhookSignatureVerifier(new MetaProperties("other-secret", "x"));
        assertThat(verifier.isValid(body, other.sign(body))).isFalse();
    }

    @Test
    void rejectsMissingOrMalformedHeader() {
        String valid = verifier.sign(body);
        assertThat(verifier.isValid(body, null)).isFalse();
        assertThat(verifier.isValid(body, "")).isFalse();
        assertThat(verifier.isValid(body, valid.substring("sha256=".length()))).isFalse();
        assertThat(verifier.isValid(body, "sha1=" + valid.substring("sha256=".length()))).isFalse();
        assertThat(verifier.isValid(body, "sha256=not-hex")).isFalse();
        assertThat(verifier.isValid(body, valid.substring(0, valid.length() - 2))).isFalse();
    }
}
