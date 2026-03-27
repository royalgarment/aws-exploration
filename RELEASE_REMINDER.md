# Release reminder — Partner API key authorizer

## Lambda environment variables

| Variable | Description |
|----------|-------------|
| `PARTNER_TABLE_NAME` | DynamoDB table name. |
| `PARTNER_TABLE_PK_ATTRIBUTE` | Optional. Partition key attribute name (default: `partnerId`). Override only if your table uses a different name. |

## IAM (Lambda execution role)

- **DynamoDB**: `GetItem` on the partner table (partition key attribute must match `PARTNER_TABLE_PK_ATTRIBUTE` / your table definition).

## DynamoDB item

| Attribute | Type |
|-----------|------|
| `partnerId` | String (PK) — unique partner identifier. |
| `apiKeyHash` | String — Argon2id encoded hash of the API key. |
| `partner` | String |
| `enabled` | BOOL |
