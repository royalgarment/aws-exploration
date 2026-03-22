package com.ryanwoolf.authorizer.service;

import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.DecryptRequest;

import java.util.Base64;

public final class KmsApiKeyDecryptService {

    private final KmsClient kmsClient;

    public KmsApiKeyDecryptService(KmsClient kmsClient) {
        this.kmsClient = kmsClient;
    }

    /**
     * Decrypts a KMS ciphertext blob stored as standard Base64 in DynamoDB.
     */
    public byte[] decryptBase64Ciphertext(String base64Ciphertext) {
        byte[] blob = Base64.getDecoder().decode(base64Ciphertext);
        DecryptRequest request = DecryptRequest.builder()
                .ciphertextBlob(SdkBytes.fromByteArray(blob))
                .build();
        return kmsClient.decrypt(request).plaintext().asByteArray();
    }
}
