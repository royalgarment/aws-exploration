package com.ryanwoolf.authorizer.model;

public record PartnerRecord(String apiKeyHash, String partner, boolean enabled) {
}