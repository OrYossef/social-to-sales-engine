package com.dreamisland.socialsales.controller;

import com.dreamisland.socialsales.config.MetaProperties;
import com.dreamisland.socialsales.security.WebhookSignatureVerifier;
import com.dreamisland.socialsales.service.WebhookIngestionService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Meta webhook endpoint for Facebook Page and Instagram comment notifications.
 */
@RestController
@RequestMapping("/webhooks/meta")
public class MetaWebhookController {

    static final String SIGNATURE_HEADER = "X-Hub-Signature-256";

    private final MetaProperties metaProperties;
    private final WebhookSignatureVerifier signatureVerifier;
    private final WebhookIngestionService ingestionService;

    public MetaWebhookController(MetaProperties metaProperties,
                                 WebhookSignatureVerifier signatureVerifier,
                                 WebhookIngestionService ingestionService) {
        this.metaProperties = metaProperties;
        this.signatureVerifier = signatureVerifier;
        this.ingestionService = ingestionService;
    }

    /** Subscription handshake: echo hub.challenge when the verify token matches. */
    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> verify(@RequestParam(name = "hub.mode", required = false) String mode,
                                         @RequestParam(name = "hub.verify_token", required = false) String token,
                                         @RequestParam(name = "hub.challenge", required = false) String challenge) {
        if ("subscribe".equals(mode) && token != null && challenge != null && tokenMatches(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /** Signature first, then store and return 200; processing continues asynchronously. */
    @PostMapping(consumes = MediaType.ALL_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> receive(@RequestBody byte[] rawBody,
                                          @RequestHeader(name = SIGNATURE_HEADER, required = false) String signature) {
        if (!signatureVerifier.isValid(rawBody, signature)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        ingestionService.ingest(rawBody);
        return ResponseEntity.ok("EVENT_RECEIVED");
    }

    private boolean tokenMatches(String token) {
        return MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8),
                metaProperties.verifyToken().getBytes(StandardCharsets.UTF_8));
    }
}
