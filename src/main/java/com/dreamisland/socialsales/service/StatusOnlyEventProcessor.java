package com.dreamisland.socialsales.service;

import com.dreamisland.socialsales.entity.EventStatus;
import com.dreamisland.socialsales.repository.SocialEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Placeholder processor until the agents exist (phase 3): marks the event PROCESSED.
 * Logs only ids, never comment text or author handles.
 */
@Service
public class StatusOnlyEventProcessor implements EventProcessor {

    private static final Logger log = LoggerFactory.getLogger(StatusOnlyEventProcessor.class);

    private final SocialEventRepository repository;

    public StatusOnlyEventProcessor(SocialEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void process(Long socialEventId) {
        try {
            repository.updateStatus(socialEventId, EventStatus.PROCESSING.name());
            // Phase 3: router -> RAG -> action agents -> policy engine.
            repository.updateStatus(socialEventId, EventStatus.PROCESSED.name());
            log.info("Processed social event id={}", socialEventId);
        } catch (RuntimeException e) {
            log.error("Processing failed for social event id={}", socialEventId, e);
            repository.updateStatus(socialEventId, EventStatus.FAILED.name());
        }
    }
}
