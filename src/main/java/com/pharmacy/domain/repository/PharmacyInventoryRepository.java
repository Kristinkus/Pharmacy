package com.pharmacy.domain.repository;

import com.pharmacy.domain.model.PharmacyInventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PharmacyInventoryRepository extends JpaRepository<PharmacyInventoryItem, Long> {

    @EntityGraph(attributePaths = {"pharmacy", "medicine"})
    @Query("""
            select i from PharmacyInventoryItem i
            where i.medicine.id = :medicineId
              and (:city is null or lower(i.pharmacy.city) = lower(:city))
              and i.quantity > 0
            """)
    Page<PharmacyInventoryItem> findOffers(
            @Param("medicineId") Long medicineId,
            @Param("city") String city,
            Pageable pageable
    );
}

