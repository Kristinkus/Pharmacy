package com.pharmacy.api.dto;

import com.pharmacy.domain.model.Reservation;

import java.time.LocalDateTime;

public record ReservationDto(
        Long id,
        Long userId,
        Long inventoryItemId,
        Reservation.Status status,
        Integer quantity,
        LocalDateTime reservedUntil
) {
}

