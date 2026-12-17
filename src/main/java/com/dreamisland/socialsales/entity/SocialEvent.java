package com.dreamisland.socialsales.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A single incoming comment or mention. Rows are inserted with a native upsert in
 * {@link com.dreamisland.socialsales.repository.SocialEventRepository#insertIfAbsent}; JPA is used for reads and status updates.
 */
@Entity
@Table(name = "social_events")
public class SocialEvent {

    @Id
    private Long id;

    @Column(name = "external_event_id", nullable = false, unique = true)
    private String externalEventId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventSource source;

    @Column(name = "post_id")
    private String postId;

    @Column(name = "ad_id")
    private String adId;

    @Column(name = "author_handle")
    private String authorHandle;

    @Column(name = "raw_text")
    private String rawText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_payload", nullable = false)
    private String rawPayload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SocialEvent() {
    }

    public Long getId() {
        return id;
    }

    public String getExternalEventId() {
        return externalEventId;
    }

    public Platform getPlatform() {
        return platform;
    }

    public EventSource getSource() {
        return source;
    }

    public String getPostId() {
        return postId;
    }

    public String getAdId() {
        return adId;
    }

    public String getAuthorHandle() {
        return authorHandle;
    }

    public String getRawText() {
        return rawText;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public EventStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
