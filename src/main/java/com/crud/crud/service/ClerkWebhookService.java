package com.crud.crud.service;

import com.crud.crud.model.User;
import com.svix.Webhook;
import com.svix.exceptions.EmptyWebhookSecretException;
import com.svix.exceptions.WebhookVerificationException;
import org.bson.Document;
import org.bson.json.JsonParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@ConditionalOnProperty(prefix = "clerk.webhook", name = "enabled", havingValue = "true")
public class ClerkWebhookService {

    private final Webhook webhookVerifier;
    private final UserService userService;

    public ClerkWebhookService(
            @Value("${clerk.webhook.secret}") String webhookSecret,
            UserService userService
    ) throws EmptyWebhookSecretException {
        this.webhookVerifier = new Webhook(webhookSecret);
        this.userService = userService;
    }

    public void process(String rawBody, HttpHeaders headers)
            throws WebhookVerificationException, JsonParseException {
        Map<String, List<String>> signatureHeaders = new HashMap<>();
        for (String headerName : List.of("svix-id", "svix-timestamp", "svix-signature")) {
            List<String> values = headers.get(headerName);
            if (values != null) {
                signatureHeaders.put(headerName, values);
            }
        }
        webhookVerifier.verify(rawBody, signatureHeaders);

        Document event = Document.parse(rawBody);
        String eventType = requiredString(event, "type");
        if (!eventType.equals("user.created")
                && !eventType.equals("user.updated")
                && !eventType.equals("user.deleted")) {
            return;
        }

        Document data = requiredDocument(event, "data");
        String clerkUserId = requiredString(data, "id");
        if (eventType.equals("user.deleted")) {
            userService.deleteClerkUser(clerkUserId);
            return;
        }

        userService.syncClerkUser(toUser(data, clerkUserId));
    }

    private User toUser(Document data, String clerkUserId) {
        String primaryEmailId = optionalString(data, "primary_email_address_id");
        String email = null;
        boolean emailVerified = false;
        Object emailAddressesValue = data.get("email_addresses");

        if (emailAddressesValue instanceof List<?> emailAddresses) {
            for (Object value : emailAddresses) {
                if (!(value instanceof Document emailAddress)) {
                    throw new InvalidClerkWebhookPayloadException(
                            "email_addresses entries must be objects");
                }
                if (primaryEmailId == null
                        || !Objects.equals(primaryEmailId, optionalString(emailAddress, "id"))) {
                    continue;
                }

                email = optionalString(emailAddress, "email_address");
                Object verificationValue = emailAddress.get("verification");
                if (verificationValue instanceof Document verification) {
                    emailVerified = "verified".equals(optionalString(verification, "status"));
                } else if (verificationValue != null) {
                    throw new InvalidClerkWebhookPayloadException(
                            "email verification must be an object");
                }
                break;
            }
        } else if (emailAddressesValue != null) {
            throw new InvalidClerkWebhookPayloadException("email_addresses must be an array");
        }

        return new User(
                clerkUserId,
                email,
                optionalString(data, "first_name"),
                optionalString(data, "last_name"),
                optionalString(data, "image_url"),
                emailVerified,
                optionalInstant(data, "created_at"),
                optionalInstant(data, "updated_at")
        );
    }

    private static Document requiredDocument(Document source, String field) {
        Object value = source.get(field);
        if (value instanceof Document document) {
            return document;
        }
        throw new InvalidClerkWebhookPayloadException(field + " must be an object");
    }

    private static String requiredString(Document source, String field) {
        String value = optionalString(source, field);
        if (value == null || value.isBlank()) {
            throw new InvalidClerkWebhookPayloadException(field + " is required");
        }
        return value;
    }

    private static String optionalString(Document source, String field) {
        Object value = source.get(field);
        if (value == null) {
            return null;
        }
        if (value instanceof String string) {
            return string;
        }
        throw new InvalidClerkWebhookPayloadException(field + " must be a string");
    }

    private static Instant optionalInstant(Document source, String field) {
        Object value = source.get(field);
        if (value == null) {
            return null;
        }
        if (value instanceof Number timestamp) {
            return Instant.ofEpochMilli(timestamp.longValue());
        }
        throw new InvalidClerkWebhookPayloadException(field + " must be an epoch-millisecond timestamp");
    }
}
