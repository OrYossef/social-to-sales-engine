package com.dreamisland.socialsales.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dreamisland.socialsales.dto.IncomingComment;
import com.dreamisland.socialsales.entity.Platform;
import com.dreamisland.socialsales.exception.InvalidPayloadException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class WebhookPayloadParserTest {

    private final WebhookPayloadParser parser = new WebhookPayloadParser(JsonMapper.builder().build());

    @Test
    void parsesInstagramCommentInHebrew() throws IOException {
        List<IncomingComment> comments = parser.parse(fixture("instagram-comment.json"));

        assertThat(comments).singleElement().satisfies(c -> {
            assertThat(c.externalEventId()).isEqualTo("18000000000000001");
            assertThat(c.platform()).isEqualTo(Platform.IG);
            assertThat(c.postId()).isEqualTo("17900000000000001");
            assertThat(c.adId()).isNull();
            assertThat(c.authorHandle()).isEqualTo("noa_test_123");
            assertThat(c.text()).isEqualTo("כמה עולה חבילה זוגית לסופ\"ש? 😍");
            assertThat(c.rawPayload()).contains("\"field\":\"comments\"");
        });
    }

    @Test
    void parsesFacebookCommentAndIgnoresReactions() throws IOException {
        List<IncomingComment> comments = parser.parse(fixture("facebook-comment.json"));

        assertThat(comments).singleElement().satisfies(c -> {
            assertThat(c.externalEventId()).isEqualTo("100000000000001_200000000000001");
            assertThat(c.platform()).isEqualTo(Platform.FB);
            assertThat(c.postId()).isEqualTo("100000000000001_300000000000001");
            assertThat(c.adId()).isEqualTo("120000000000000001");
            assertThat(c.authorHandle()).isEqualTo("Yael Testovich");
            assertThat(c.text()).isEqualTo("@דנה בואי נסגור לנו יום כיף בספא");
        });
    }

    @Test
    void ignoresUnknownObjectsAndFields() {
        String mentions = """
                {"object":"instagram","entry":[{"id":"1","time":1,"changes":[{"field":"mentions","value":{"media_id":"5"}}]}]}
                """;
        String user = """
                {"object":"user","entry":[{"id":"1","time":1,"changes":[{"field":"feed","value":{}}]}]}
                """;
        assertThat(parser.parse(bytes(mentions))).isEmpty();
        assertThat(parser.parse(bytes(user))).isEmpty();
    }

    @Test
    void ignoresFacebookCommentEditsAndDeletions() {
        String edited = """
                {"object":"page","entry":[{"id":"1","time":1,"changes":[{"field":"feed",
                 "value":{"item":"comment","verb":"edited","comment_id":"1_2","message":"תיקון"}}]}]}
                """;
        assertThat(parser.parse(bytes(edited))).isEmpty();
    }

    @Test
    void rejectsInvalidJson() {
        assertThatThrownBy(() -> parser.parse(bytes("not json")))
                .isInstanceOf(InvalidPayloadException.class);
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    static byte[] fixture(String name) throws IOException {
        try (InputStream in = WebhookPayloadParserTest.class.getResourceAsStream("/fixtures/" + name)) {
            return in.readAllBytes();
        }
    }
}
