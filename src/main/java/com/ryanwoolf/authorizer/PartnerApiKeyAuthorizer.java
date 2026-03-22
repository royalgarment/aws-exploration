package com.ryanwoolf.authorizer;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.ryanwoolf.authorizer.model.AuthorizerResponse;
import com.ryanwoolf.authorizer.model.PartnerRecord;
import com.ryanwoolf.authorizer.service.HashingService;
import com.ryanwoolf.authorizer.service.PartnerLookup;
import com.ryanwoolf.authorizer.service.PartnerLookupService;

import java.util.HashMap;
import java.util.Map;

public class PartnerApiKeyAuthorizer implements RequestHandler<Map<String, Object>, AuthorizerResponse> {

    private final PartnerLookup partnerLookup;
    private final HashingService hashingService;

    public PartnerApiKeyAuthorizer() {
        this(new PartnerLookupService(), new HashingService());
    }

    PartnerApiKeyAuthorizer(PartnerLookup partnerLookup, HashingService hashingService) {
        this.partnerLookup = partnerLookup;
        this.hashingService = hashingService;
    }

    @Override
    public AuthorizerResponse handleRequest(Map<String, Object> event, Context context) {
        context.getLogger().log("Received authorizer event: " + event);

        String apiKey = extractApiKey(event);

        if (apiKey == null || apiKey.isBlank()) {
            return AuthorizerResponse.denied();
        }

        PartnerRecord partner = partnerLookup.findByApiKeyHash(apiKey);

        if (partner == null || !partner.enabled()) {
            return AuthorizerResponse.denied();
        }

        Map<String, Object> ctx = new HashMap<>();
        ctx.put("partner", partner.partner());
        ctx.put("authorized", true);

        return AuthorizerResponse.allowed(ctx);
    }

    @SuppressWarnings("unchecked")
    private String extractApiKey(Map<String, Object> event) {
        Object headersObj = event.get("headers");
        if (!(headersObj instanceof Map<?, ?> headers)) {
            return null;
        }

        for (Map.Entry<?, ?> entry : headers.entrySet()) {
            String key = String.valueOf(entry.getKey());
            if ("x-api-key".equalsIgnoreCase(key)) {
                return String.valueOf(entry.getValue());
            }
        }
        return null;
    }
}