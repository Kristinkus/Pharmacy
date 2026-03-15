package com.pharmacy.application;

import com.pharmacy.api.dto.OfferDto;
import com.pharmacy.domain.repository.PharmacyInventoryRepository;
import com.pharmacy.infrastructure.validation.LogExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class OfferService {

    private final PharmacyInventoryRepository inventoryRepository;

    public OfferService(PharmacyInventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @LogExecution
    @Cacheable(cacheNames = "offers", key = "T(java.util.Objects).hash(#medicineId,#city,#pageable.pageNumber,#pageable.pageSize,#pageable.sort)")
    public Page<OfferDto> getOffers(Long medicineId, String city, Pageable pageable) {
        return inventoryRepository.findOffers(medicineId, city, pageable)
                .map(item -> new OfferDto(
                        item.getId(),
                        item.getPharmacy().getId(),
                        item.getPharmacy().getName(),
                        item.getPharmacy().getCity(),
                        item.getPharmacy().getAddressLine(),
                        item.getPrice(),
                        item.getQuantity()
                ));
    }
}

