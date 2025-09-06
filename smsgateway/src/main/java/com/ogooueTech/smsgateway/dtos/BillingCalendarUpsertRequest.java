package com.ogooueTech.smsgateway.dtos;

import java.time.LocalDate;

public record BillingCalendarUpsertRequest(
        Integer year,
        Integer month,      // 1..12
        LocalDate startDate,
        LocalDate endDate,
        LocalDate invoiceDate
) {}