package com.ryanwoolf.authorizer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ryanwoolf.authorizer.model.AuthorizerResponse;
import com.ryanwoolf.authorizer.model.PartnerRecord;
import com.ryanwoolf.authorizer.service.HashingService;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartnerApiKeyAuthorizerTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void handleRequest_withSampleHttpApiV2Event_allowsWhenPartnerFound() throws Exception {
        Map<String, Object> event = loadSampleEvent();

        PartnerApiKeyAuthorizer authorizer = new PartnerApiKeyAuthorizer(
                apiKeyHash -> new PartnerRecord(apiKeyHash, "acme", true),
                new HashingService());

        AuthorizerResponse response = authorizer.handleRequest(event, new TestLambdaContext());

        assertTrue(response.isIsAuthorized());
        assertEquals("acme", response.getContext().get("partner"));
        assertEquals(true, response.getContext().get("authorized"));
    }

    @Test
    void handleRequest_withSampleHttpApiV2Event_deniesWhenPartnerMissing() throws Exception {
        Map<String, Object> event = loadSampleEvent();

        PartnerApiKeyAuthorizer authorizer = new PartnerApiKeyAuthorizer(
                apiKeyHash -> null,
                new HashingService());

        AuthorizerResponse response = authorizer.handleRequest(event, new TestLambdaContext());

        assertFalse(response.isIsAuthorized());
    }

    private static Map<String, Object> loadSampleEvent() throws Exception {
        InputStream stream = PartnerApiKeyAuthorizerTest.class.getResourceAsStream("/http-api-v2-authorizer-event.json");
        if (stream == null) {
            throw new IllegalStateException("Missing classpath resource /http-api-v2-authorizer-event.json");
        }
        try (stream) {
            return OBJECT_MAPPER.readValue(stream, new TypeReference<>() {});
        }
    }
}
