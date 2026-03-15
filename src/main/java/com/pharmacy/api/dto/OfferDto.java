package com.pharmacy.api.dto;

import java.math.BigDecimal;

public record OfferDto(
        Long inventoryItemId,
        Long pharmacyId,
        String pharmacyName,
        String city,
        String addressLine,
        BigDecimal price,
        Integer quantity
) {
}

