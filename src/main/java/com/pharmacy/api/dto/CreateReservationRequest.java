package com.pharmacy.api.dto;

public record CreateReservationRequest(
        Long inventoryItemId,
        Integer quantity,
        String customerEmail
) {
}

