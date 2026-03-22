package com.ryanwoolf.authorizer.service;

import com.ryanwoolf.authorizer.model.PartnerRecord;
import com.ryanwoolf.authorizer.util.Env;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

public class PartnerLookupService implements PartnerLookup {

    static final String ATTR_ENCRYPTED_API_KEY = "apiKeyHash";
    static final String ATTR_PARTNER = "partner";
    static final String ATTR_ENABLED = "enabled";

    private final DynamoDbClient dynamoDbClient;
    private final KmsApiKeyDecryptService kmsApiKeyDecryptService;
    private final HmacApiKeyLookupKeyService hmacApiKeyLookupKeyService;
    private final String tableName;
    private final String partitionKeyAttributeName;

    public PartnerLookupService() {
        this(
                DynamoDbClient.create(),
                new KmsApiKeyDecryptService(KmsClient.create()),
                new HmacApiKeyLookupKeyService(),
                Env.required("PARTNER_TABLE_NAME"),
                Env.optional("PARTNER_TABLE_PK_ATTRIBUTE", "apiKeyHash"));
    }

    PartnerLookupService(
            DynamoDbClient dynamoDbClient,
            KmsApiKeyDecryptService kmsApiKeyDecryptService,
            HmacApiKeyLookupKeyService hmacApiKeyLookupKeyService,
            String tableName,
            String partitionKeyAttributeName) {
        this.dynamoDbClient = dynamoDbClient;
        this.kmsApiKeyDecryptService = kmsApiKeyDecryptService;
        this.hmacApiKeyLookupKeyService = hmacApiKeyLookupKeyService;
        this.tableName = tableName;
        this.partitionKeyAttributeName = partitionKeyAttributeName;
    }

    @Override
    public PartnerRecord findByApiKey(String apiKey) {
        String lookupKeyHex = hmacApiKeyLookupKeyService.lookupKeyHex(apiKey);

        GetItemRequest request = GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of(
                        partitionKeyAttributeName, AttributeValue.builder().s(lookupKeyHex).build()))
                .build();

        GetItemResponse response = dynamoDbClient.getItem(request);

        if (response.item() == null || response.item().isEmpty()) {
            return null;
        }

        Map<String, AttributeValue> item = response.item();

        if (!item.containsKey(ATTR_ENCRYPTED_API_KEY) || item.get(ATTR_ENCRYPTED_API_KEY).s() == null) {
            throw new IllegalStateException(
                    "Partner row missing required attribute: " + ATTR_ENCRYPTED_API_KEY);
        }

        String encryptedBase64 = item.get(ATTR_ENCRYPTED_API_KEY).s();
        byte[] decryptedUtf8 = kmsApiKeyDecryptService.decryptBase64Ciphertext(encryptedBase64);
        byte[] presentedUtf8 = apiKey.getBytes(StandardCharsets.UTF_8);

        if (!MessageDigest.isEqual(decryptedUtf8, presentedUtf8)) {
            return null;
        }

        String partner = item.containsKey(ATTR_PARTNER) ? item.get(ATTR_PARTNER).s() : null;
        boolean enabled = item.containsKey(ATTR_ENABLED) && Boolean.TRUE.equals(item.get(ATTR_ENABLED).bool());

        return new PartnerRecord(partner, enabled);
    }
}
