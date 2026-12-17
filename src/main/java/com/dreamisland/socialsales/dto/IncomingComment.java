package com.dreamisland.socialsales.dto;

import com.dreamisland.socialsales.entity.Platform;

/**
 * A comment extracted from a Meta webhook payload, before it is stored.
 *
 * @param externalEventId the comment id from Meta, used as the idempotency key
 * @param rawPayload      the JSON of the single change this comment came from
 */
public record IncomingComment(
        String externalEventId,
        Platform platform,
        String postId,
        String adId,
        String authorHandle,
        String text,
        String rawPayload) {
}
