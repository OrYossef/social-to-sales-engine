package com.dreamisland.socialsales.service;

import com.dreamisland.socialsales.config.AsyncConfig;
import com.dreamisland.socialsales.dto.IncomingComment;
import com.dreamisland.socialsales.dto.IngestionResult;
import com.dreamisland.socialsales.entity.EventSource;
import com.dreamisland.socialsales.repository.SocialEventRepository;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Stores each new comment once and hands it to the {@link EventProcessor} on a virtual thread.
 * Runs on the webhook request thread, so it does only the idempotency checks and one insert per comment.
 */
@Service
public class WebhookIngestionService {

    private final WebhookPayloadParser parser;
    private final IdempotencyGuard idempotencyGuard;
    private final SocialEventRepository repository;
    private final EventProcessor processor;
    private final ExecutorService executor;

    public WebhookIngestionService(WebhookPayloadParser parser,
                                   IdempotencyGuard idempotencyGuard,
                                   SocialEventRepository repository,
                                   EventProcessor processor,
                                   @Qualifier(AsyncConfig.EVENT_EXECUTOR) ExecutorService executor) {
        this.parser = parser;
        this.idempotencyGuard = idempotencyGuard;
        this.repository = repository;
        this.processor = processor;
        this.executor = executor;
    }

    public IngestionResult ingest(byte[] rawBody) {
        List<IncomingComment> comments = parser.parse(rawBody);
        int accepted = 0;
        for (IncomingComment comment : comments) {
            if (!idempotencyGuard.firstSeen(comment.externalEventId())) {
                continue;
            }
            Optional<Long> id = repository.insertIfAbsent(
                    comment.externalEventId(),
                    comment.platform().name(),
                    EventSource.WEBHOOK.name(),
                    comment.postId(),
                    comment.adId(),
                    comment.authorHandle(),
                    comment.text(),
                    comment.rawPayload());
            if (id.isPresent()) {
                accepted++;
                Long eventId = id.get();
                executor.execute(() -> processor.process(eventId));
            }
        }
        return new IngestionResult(comments.size(), accepted, comments.size() - accepted);
    }
}
