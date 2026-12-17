package com.dreamisland.socialsales.service;

import com.dreamisland.socialsales.dto.IncomingComment;
import com.dreamisland.socialsales.entity.Platform;
import com.dreamisland.socialsales.exception.InvalidPayloadException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Extracts new comments from Meta webhook payloads.
 * <ul>
 *   <li>Instagram: {@code object=instagram}, change field {@code comments} (or {@code live_comments}).</li>
 *   <li>Facebook Page: {@code object=page}, change field {@code feed} with {@code item=comment} and {@code verb=add}.</li>
 * </ul>
 * Every other change (likes, edits, deletions, posts) is ignored.
 */
@Component
public class WebhookPayloadParser {

    private final ObjectMapper objectMapper;

    public WebhookPayloadParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<IncomingComment> parse(byte[] rawBody) {
        JsonNode root;
        try {
            root = objectMapper.readTree(rawBody);
        } catch (JacksonException e) {
            throw new InvalidPayloadException("Body is not valid JSON", e);
        }
        String object = text(root, "object");
        List<IncomingComment> comments = new ArrayList<>();
        for (JsonNode entry : root.path("entry")) {
            for (JsonNode change : entry.path("changes")) {
                IncomingComment comment = switch (object) {
                    case "instagram" -> fromInstagram(change);
                    case "page" -> fromFacebook(change);
                    default -> null;
                };
                if (comment != null) {
                    comments.add(comment);
                }
            }
        }
        return comments;
    }

    private IncomingComment fromInstagram(JsonNode change) {
        String field = text(change, "field");
        if (!"comments".equals(field) && !"live_comments".equals(field)) {
            return null;
        }
        JsonNode value = change.path("value");
        String id = text(value, "id");
        if (id == null) {
            return null;
        }
        JsonNode media = value.path("media");
        return new IncomingComment(
                id,
                Platform.IG,
                text(media, "id"),
                text(media, "ad_id"),
                text(value.path("from"), "username"),
                text(value, "text"),
                change.toString());
    }

    private IncomingComment fromFacebook(JsonNode change) {
        if (!"feed".equals(text(change, "field"))) {
            return null;
        }
        JsonNode value = change.path("value");
        if (!"comment".equals(text(value, "item")) || !"add".equals(text(value, "verb"))) {
            return null;
        }
        String id = text(value, "comment_id");
        if (id == null) {
            return null;
        }
        return new IncomingComment(
                id,
                Platform.FB,
                text(value, "post_id"),
                text(value, "ad_id"),
                text(value.path("from"), "name"),
                text(value, "message"),
                change.toString());
    }

    private static String text(JsonNode node, String field) {
        JsonNode child = node.path(field);
        return child.isValueNode() && !child.isNull() ? child.asString() : null;
    }
}
