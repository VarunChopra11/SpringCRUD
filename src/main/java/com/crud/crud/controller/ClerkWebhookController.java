package com.crud.crud.controller;

import com.crud.crud.service.ClerkWebhookService;
import com.crud.crud.service.InvalidClerkWebhookPayloadException;
import com.svix.exceptions.WebhookVerificationException;
import org.bson.json.JsonParseException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks/clerk")
@ConditionalOnProperty(prefix = "clerk.webhook", name = "enabled", havingValue = "true")
public class ClerkWebhookController {

    private final ClerkWebhookService clerkWebhookService;

    public ClerkWebhookController(ClerkWebhookService clerkWebhookService) {
        this.clerkWebhookService = clerkWebhookService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Boolean>> receive(
            @RequestBody String rawBody,
            @RequestHeader HttpHeaders headers
    ) {
        try {
            clerkWebhookService.process(rawBody, headers);
            return ResponseEntity.ok(Map.of("received", true));
        } catch (WebhookVerificationException | InvalidClerkWebhookPayloadException | JsonParseException exception) {
            return ResponseEntity.badRequest().build();
        }
    }
}
