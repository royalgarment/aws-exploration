# Release reminder — Partner API key authorizer

## Lambda environment variables

| Variable | Description |
|----------|-------------|
| `PARTNER_TABLE_NAME` | DynamoDB table name. |
| `API_KEY_HMAC_SECRET` | UTF-8 secret (≥ 32 bytes). Must match the value used when computing the HMAC hex stored in `apiKeyHash`. |
| `PARTNER_TABLE_PK_ATTRIBUTE` | Optional. Partition key attribute name (default: `apiKeyHash`). Override only if your table uses a different name. |

## IAM (Lambda execution role)

- **DynamoDB**: `GetItem` on the partner table (partition key attribute must match `PARTNER_TABLE_PK_ATTRIBUTE` / your table definition).
- **KMS**: `kms:Decrypt` on the CMK used to encrypt `encryptedApiKey` values.

## DynamoDB item

| Attribute | Type |
|-----------|------|
| `apiKeyHash` | String (PK) — HMAC-SHA256 hex per `HmacApiKeyLookupKeyService`. |
| `encryptedApiKey` | String — Base64 KMS ciphertext for the UTF-8 API key. |
| `partner` | String |
| `enabled` | BOOL |
