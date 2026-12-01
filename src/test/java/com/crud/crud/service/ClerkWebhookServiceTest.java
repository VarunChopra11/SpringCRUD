package com.crud.crud.service;

import com.crud.crud.model.User;
import com.svix.Webhook;
import com.svix.exceptions.WebhookVerificationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ClerkWebhookServiceTest {

    private static final String SECRET = "whsec_MfKQ9r8GKYqrTwjUPD8ILPZIo2LaLaSw";

    private UserService userService;
    private ClerkWebhookService clerkWebhookService;

    @BeforeEach
    void setUp() throws Exception {
        userService = mock(UserService.class);
        clerkWebhookService = new ClerkWebhookService(SECRET, userService);
    }

    @Test
    void createdEventSyncsPrimaryEmailAndProfile() throws Exception {
        String payload = """
                {
                  "type": "user.created",
                  "data": {
                    "id": "user_123",
                    "primary_email_address_id": "email_primary",
                    "email_addresses": [
                      {"id": "email_secondary", "email_address": "secondary@example.com"},
                      {
                        "id": "email_primary",
                        "email_address": "primary@example.com",
                        "verification": {"status": "verified"}
                      }
                    ],
                    "first_name": "Ada",
                    "last_name": "Lovelace",
                    "image_url": "https://example.com/avatar.png",
                    "created_at": 1700000000000,
                    "updated_at": 1700000001000
                  }
                }
                """;

        clerkWebhookService.process(payload, signedHeaders(payload));

        verify(userService).syncClerkUser(new User(
                "user_123",
                "primary@example.com",
                "Ada",
                "Lovelace",
                "https://example.com/avatar.png",
                true,
                Instant.ofEpochMilli(1700000000000L),
                Instant.ofEpochMilli(1700000001000L)
        ));
    }

    @Test
    void deletedEventDeletesByClerkUserId() throws Exception {
        String payload = """
                {"type":"user.deleted","data":{"id":"user_123","deleted":true}}
                """;

        clerkWebhookService.process(payload, signedHeaders(payload));

        verify(userService).deleteClerkUser("user_123");
    }

    @Test
    void invalidSignatureIsRejectedBeforeProcessing() {
        String payload = """
                {"type":"user.deleted","data":{"id":"user_123"}}
                """;

        assertThrows(
                WebhookVerificationException.class,
                () -> clerkWebhookService.process(payload, new HttpHeaders())
        );
        verifyNoInteractions(userService);
    }

    @Test
    void unknownSignedEventIsAcknowledgedWithoutSyncing() throws Exception {
        String payload = """
                {"type":"session.created","data":{"id":"session_123"}}
                """;

        clerkWebhookService.process(payload, signedHeaders(payload));

        verifyNoInteractions(userService);
    }

    private static HttpHeaders signedHeaders(String payload) throws Exception {
        String messageId = "msg_" + UUID.randomUUID();
        long timestamp = Instant.now().getEpochSecond();
        String signature = new Webhook(SECRET).sign(messageId, timestamp, payload);

        HttpHeaders headers = new HttpHeaders();
        headers.add("svix-id", messageId);
        headers.add("svix-timestamp", Long.toString(timestamp));
        headers.add("svix-signature", signature);
        return headers;
    }
}
