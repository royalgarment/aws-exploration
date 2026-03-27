package com.ryanwoolf.authorizer;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.ryanwoolf.authorizer.model.AuthorizerResponse;
import com.ryanwoolf.authorizer.model.PartnerRecord;
import com.ryanwoolf.authorizer.service.PartnerLookup;
import com.ryanwoolf.authorizer.service.PartnerLookupService;

import java.util.HashMap;
import java.util.Map;

public class PartnerApiKeyAuthorizer implements RequestHandler<Map<String, Object>, AuthorizerResponse> {

    private final PartnerLookup partnerLookup;

    public PartnerApiKeyAuthorizer() {
        this(new PartnerLookupService());
    }

    PartnerApiKeyAuthorizer(PartnerLookup partnerLookup) {
        this.partnerLookup = partnerLookup;
    }

    @Override
    public AuthorizerResponse handleRequest(Map<String, Object> event, Context context) {
        Object routeKey = event.get("routeKey");
        context.getLogger().log("Authorizer invoked: " + (routeKey != null ? routeKey : "unknown"));

        String apiKey = extractApiKey(event);
        String partnerId = extractPartnerId(event);
        context.getLogger().log(
                "Headers parsed: hasApiKey=" + (apiKey != null && !apiKey.isBlank())
                        + ", partnerId=" + partnerId);

        if (apiKey == null || apiKey.isBlank() || partnerId == null || partnerId.isBlank()) {
            context.getLogger().log("Authorization denied: missing x-api-key or x-partner-id header");
            return AuthorizerResponse.denied();
        }

        PartnerRecord partner = partnerLookup.findByPartnerIdAndApiKey(partnerId, apiKey);

        if (partner == null || !partner.enabled()) {
            context.getLogger().log(
                    "Authorization denied: partner missing, hash mismatch, or partner disabled for partnerId="
                            + partnerId);
            return AuthorizerResponse.denied();
        }

        Map<String, Object> ctx = new HashMap<>();
        ctx.put("partner", partner.partner());
        ctx.put("authorized", true);
        context.getLogger().log("Authorization allowed for partnerId=" + partnerId + ", partner=" + partner.partner());

        return AuthorizerResponse.allowed(ctx);
    }

    private String extractApiKey(Map<String, Object> event) {
        return extractHeader(event, "x-api-key");
    }

    private String extractPartnerId(Map<String, Object> event) {
        return extractHeader(event, "x-partner-id");
    }

    private String extractHeader(Map<String, Object> event, String headerName) {
        Object headersObj = event.get("headers");
        if (!(headersObj instanceof Map<?, ?> headers)) {
            return null;
        }

        for (Map.Entry<?, ?> entry : headers.entrySet()) {
            String key = String.valueOf(entry.getKey());
            if (headerName.equalsIgnoreCase(key)) {
                return String.valueOf(entry.getValue());
            }
        }
        return null;
    }
}
