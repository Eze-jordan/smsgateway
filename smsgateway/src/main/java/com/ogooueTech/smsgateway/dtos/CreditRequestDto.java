package com.ogooueTech.smsgateway.dtos;

import com.ogooueTech.smsgateway.enums.CreditStatus;
import com.ogooueTech.smsgateway.model.CreditRequest;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreditRequestDto(
        UUID id,
        String clientId,
        Integer quantity,
        CreditStatus status,
        String makerEmail,
        String checkerEmail,
        String idempotencyKey,
        String rejectReason,
        LocalDateTime createdAt,
        LocalDateTime validatedAt
) {
    public static CreditRequestDto from(CreditRequest cr) {
        return new CreditRequestDto(
                cr.getId(),
                cr.getClient().getIdclients(), // ajuste si autre getter
                cr.getQuantity(),
                cr.getStatus(),
                cr.getMakerEmail(),
                cr.getCheckerEmail(),
                cr.getIdempotencyKey(),
                cr.getRejectReason(),
                cr.getCreatedAt(),
                cr.getValidatedAt()
        );
    }
}
