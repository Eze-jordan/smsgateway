package com.ogooueTech.smsgateway.dtos;

import com.ogooueTech.smsgateway.enums.ExerciceStatus;
import com.ogooueTech.smsgateway.model.Exercice;

import java.time.LocalDateTime;
import java.util.UUID;

public record ExerciceDto(UUID id, Integer year, ExerciceStatus status, LocalDateTime createdAt) {
    public static ExerciceDto from(Exercice e) {
        return new ExerciceDto(e.getId(), e.getYear(), e.getStatus(), e.getCreatedAt());
    }
}
