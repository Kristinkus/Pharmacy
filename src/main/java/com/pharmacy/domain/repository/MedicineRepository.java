package com.pharmacy.domain.repository;

import com.pharmacy.domain.model.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    @Query("""
            select m from Medicine m
            where (:query is null
                   or lower(m.name) like lower(concat('%', :query, '%'))
                   or lower(m.internationalName) like lower(concat('%', :query, '%')))
            """)
    Page<Medicine> searchByQuery(@Param("query") String query, Pageable pageable);
}

