package com.pharmacy.domain.repository;

import com.pharmacy.domain.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            select r from Reservation r
            where lower(r.user.email) = lower(:email)
            order by r.reservedUntil desc
            """)
    List<Reservation> findByUserEmail(@Param("email") String email);
}

