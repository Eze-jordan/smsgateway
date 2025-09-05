package com.ogooueTech.smsgateway.dtos;

public record CreditCreateRequest(
        String clientId,
        Integer quantity,
        String idempotencyKey
) {}