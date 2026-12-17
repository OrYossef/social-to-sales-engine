package com.dreamisland.socialsales.repository;

import com.dreamisland.socialsales.entity.SocialEvent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SocialEventRepository extends JpaRepository<SocialEvent, Long> {

    /**
     * Second idempotency layer: the UNIQUE constraint on external_event_id makes a duplicate a no-op,
     * even when two deliveries race past the Redis check.
     *
     * @return the new row id, or empty if the event already exists
     */
    @Transactional
    @Query(value = """
            INSERT INTO social_events
                (external_event_id, platform, source, post_id, ad_id, author_handle, raw_text, raw_payload, status)
            VALUES
                (:externalEventId, :platform, :source, :postId, :adId, :authorHandle, :rawText,
                 CAST(:rawPayload AS jsonb), 'RECEIVED')
            ON CONFLICT (external_event_id) DO NOTHING
            RETURNING id
            """, nativeQuery = true)
    Optional<Long> insertIfAbsent(@Param("externalEventId") String externalEventId,
                                  @Param("platform") String platform,
                                  @Param("source") String source,
                                  @Param("postId") String postId,
                                  @Param("adId") String adId,
                                  @Param("authorHandle") String authorHandle,
                                  @Param("rawText") String rawText,
                                  @Param("rawPayload") String rawPayload);

    @Transactional
    @Modifying
    @Query(value = "UPDATE social_events SET status = :status, updated_at = now() WHERE id = :id", nativeQuery = true)
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    Optional<SocialEvent> findByExternalEventId(String externalEventId);
}
