package com.pharmacy.application;

import com.pharmacy.api.dto.CreateReservationRequest;
import com.pharmacy.api.dto.ReservationDto;
import com.pharmacy.domain.model.Reservation;
import com.pharmacy.domain.model.UserAccount;
import com.pharmacy.domain.repository.PharmacyInventoryRepository;
import com.pharmacy.domain.repository.ReservationRepository;
import com.pharmacy.domain.repository.UserAccountRepository;
import com.pharmacy.infrastructure.validation.LogExecution;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PharmacyInventoryRepository inventoryRepository;
    private final UserAccountRepository userAccountRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              PharmacyInventoryRepository inventoryRepository,
                              UserAccountRepository userAccountRepository) {
        this.reservationRepository = reservationRepository;
        this.inventoryRepository = inventoryRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    @LogExecution
    public ReservationDto createReservation(CreateReservationRequest request) {
        var inventory = inventoryRepository.findById(request.inventoryItemId())
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));

        if (inventory.getQuantity() < request.quantity()) {
            throw new IllegalArgumentException("Not enough quantity in stock");
        }

        UserAccount user = userAccountRepository
                .findByEmailIgnoreCase(request.customerEmail())
                .orElseGet(() -> userAccountRepository.save(
                        UserAccount.builder()
                                .email(request.customerEmail())
                                .passwordHash("") // будет заполнен при регистрации
                                .fullName(request.customerEmail())
                                .enabled(true)
                                .build()
                ));

        var reservation = Reservation.builder()
                .user(user)
                .inventoryItem(inventory)
                .status(Reservation.Status.CREATED)
                .quantity(request.quantity())
                .reservedUntil(LocalDateTime.now().plusHours(2))
                .build();

        var saved = reservationRepository.save(reservation);
        return toDto(saved);
    }

    public ReservationDto getById(Long id) {
        return reservationRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
    }

    @Transactional
    public void cancel(Long id) {
        reservationRepository.findById(id).ifPresent(r -> {
            r = Reservation.builder()
                    .id(r.getId())
                    .user(r.getUser())
                    .inventoryItem(r.getInventoryItem())
                    .status(Reservation.Status.CANCELLED)
                    .quantity(r.getQuantity())
                    .reservedUntil(r.getReservedUntil())
                    .build();
            reservationRepository.save(r);
        });
    }

    public List<ReservationDto> getByUserEmail(String email) {
        return reservationRepository.findByUserEmail(email)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getId(),
                r.getUser().getId(),
                r.getInventoryItem().getId(),
                r.getStatus(),
                r.getQuantity(),
                r.getReservedUntil()
        );
    }
}

