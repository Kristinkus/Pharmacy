package com.pharmacy.api.controller;

import com.pharmacy.api.dto.OfferDto;
import com.pharmacy.application.OfferService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    public Page<OfferDto> getOffers(
            @RequestParam Long medicineId,
            @RequestParam(required = false) String city,
            Pageable pageable
    ) {
        return offerService.getOffers(medicineId, city, pageable);
    }
}

