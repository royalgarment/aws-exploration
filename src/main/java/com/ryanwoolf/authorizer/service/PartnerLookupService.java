package com.ryanwoolf.authorizer.service;

import com.ryanwoolf.authorizer.model.PartnerRecord;
import com.ryanwoolf.authorizer.util.Env;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;

import java.util.Map;

public class PartnerLookupService implements PartnerLookup {

    private final DynamoDbClient dynamoDbClient;
    private final String tableName;

    public PartnerLookupService() {
        this.dynamoDbClient = DynamoDbClient.create();
        this.tableName = Env.required("PARTNER_TABLE_NAME");
    }

    @Override
    public PartnerRecord findByApiKeyHash(String apiKeyHash) {
        GetItemRequest request = GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of(
                        "apiKeyHash", AttributeValue.builder().s(apiKeyHash).build()
                ))
                .build();

        GetItemResponse response = dynamoDbClient.getItem(request);

        if (response.item() == null || response.item().isEmpty()) {
            return null;
        }

        Map<String, AttributeValue> item = response.item();

        String partner = item.containsKey("partner") ? item.get("partner").s() : null;
        boolean enabled = item.containsKey("enabled") && Boolean.TRUE.equals(item.get("enabled").bool());

        return new PartnerRecord(apiKeyHash, partner, enabled);
    }
}
