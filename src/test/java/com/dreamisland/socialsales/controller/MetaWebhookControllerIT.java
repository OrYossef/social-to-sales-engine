package com.dreamisland.socialsales.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dreamisland.socialsales.TestcontainersConfiguration;
import com.dreamisland.socialsales.entity.EventSource;
import com.dreamisland.socialsales.entity.EventStatus;
import com.dreamisland.socialsales.entity.Platform;
import com.dreamisland.socialsales.entity.SocialEvent;
import com.dreamisland.socialsales.repository.SocialEventRepository;
import com.dreamisland.socialsales.security.WebhookSignatureVerifier;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Phase 1 Definition of Done: a valid signed payload delivered twice returns 200 both times and is stored once;
 * a wrong signature returns 403.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
        "meta.app-secret=test-app-secret",
        "meta.verify-token=test-verify-token"
})
class MetaWebhookControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SocialEventRepository repository;

    @Autowired
    private WebhookSignatureVerifier signer;

    @Autowired
    private StringRedisTemplate redis;

    @BeforeEach
    void cleanState() {
        repository.deleteAll();
        redis.getConnectionFactory().getConnection().serverCommands().flushAll();
    }

    @Test
    void validSignedPayloadDeliveredTwiceIsStoredOnce() throws Exception {
        byte[] body = fixture("instagram-comment.json");

        postSigned(body).andExpect(status().isOk()).andExpect(content().string("EVENT_RECEIVED"));
        postSigned(body).andExpect(status().isOk());

        assertThat(repository.count()).isEqualTo(1);
        SocialEvent event = repository.findByExternalEventId("18000000000000001").orElseThrow();
        assertThat(event.getPlatform()).isEqualTo(Platform.IG);
        assertThat(event.getSource()).isEqualTo(EventSource.WEBHOOK);
        assertThat(event.getRawText()).isEqualTo("כמה עולה חבילה זוגית לסופ\"ש? 😍");
        assertThat(event.getAuthorHandle()).isEqualTo("noa_test_123");
    }

    @Test
    void databaseConstraintCatchesDuplicateWhenRedisKeyIsGone() throws Exception {
        byte[] body = fixture("facebook-comment.json");

        postSigned(body).andExpect(status().isOk());
        redis.getConnectionFactory().getConnection().serverCommands().flushAll();
        postSigned(body).andExpect(status().isOk());

        assertThat(repository.count()).isEqualTo(1);
        SocialEvent event = repository.findByExternalEventId("100000000000001_200000000000001").orElseThrow();
        assertThat(event.getPlatform()).isEqualTo(Platform.FB);
        assertThat(event.getAdId()).isEqualTo("120000000000000001");
    }

    @Test
    void storedEventIsProcessedAsynchronously() throws Exception {
        postSigned(fixture("instagram-comment.json")).andExpect(status().isOk());

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(repository.findByExternalEventId("18000000000000001").orElseThrow().getStatus())
                        .isEqualTo(EventStatus.PROCESSED));
    }

    @Test
    void wrongSignatureIsRejectedAndNothingIsStored() throws Exception {
        byte[] body = fixture("instagram-comment.json");
        String signatureOfOtherBody = signer.sign("{}".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(post("/webhooks/meta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(MetaWebhookController.SIGNATURE_HEADER, signatureOfOtherBody)
                        .content(body))
                .andExpect(status().isForbidden());

        assertThat(repository.count()).isZero();
    }

    @Test
    void missingSignatureIsRejected() throws Exception {
        mockMvc.perform(post("/webhooks/meta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fixture("instagram-comment.json")))
                .andExpect(status().isForbidden());

        assertThat(repository.count()).isZero();
    }

    @Test
    void signedButMalformedBodyReturns400() throws Exception {
        postSigned("not json".getBytes(StandardCharsets.UTF_8)).andExpect(status().isBadRequest());
    }

    @Test
    void verificationHandshakeEchoesChallenge() throws Exception {
        mockMvc.perform(get("/webhooks/meta")
                        .param("hub.mode", "subscribe")
                        .param("hub.verify_token", "test-verify-token")
                        .param("hub.challenge", "1158201444"))
                .andExpect(status().isOk())
                .andExpect(content().string("1158201444"));
    }

    @Test
    void verificationHandshakeRejectsWrongToken() throws Exception {
        mockMvc.perform(get("/webhooks/meta")
                        .param("hub.mode", "subscribe")
                        .param("hub.verify_token", "wrong-token")
                        .param("hub.challenge", "1158201444"))
                .andExpect(status().isForbidden());
    }

    private org.springframework.test.web.servlet.ResultActions postSigned(byte[] body) throws Exception {
        return mockMvc.perform(post("/webhooks/meta")
                .contentType(MediaType.APPLICATION_JSON)
                .header(MetaWebhookController.SIGNATURE_HEADER, signer.sign(body))
                .content(body));
    }

    private static byte[] fixture(String name) throws IOException {
        try (InputStream in = MetaWebhookControllerIT.class.getResourceAsStream("/fixtures/" + name)) {
            return in.readAllBytes();
        }
    }
}
