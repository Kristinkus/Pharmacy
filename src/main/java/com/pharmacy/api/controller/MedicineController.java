package com.pharmacy.api.controller;

import com.pharmacy.api.dto.MedicineDto;
import com.pharmacy.api.mapper.MedicineMapper;
import com.pharmacy.domain.repository.MedicineRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/medicines")
public class MedicineController {

    private final MedicineRepository repository;
    private final MedicineMapper mapper;

    public MedicineController(MedicineRepository repository, MedicineMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @GetMapping
    public Page<MedicineDto> search(
            @RequestParam(required = false) String query,
            Pageable pageable
    ) {
        return repository.searchByQuery(query, pageable)
                .map(mapper::toDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicineDto> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicineDto> create(@RequestBody MedicineDto dto) {
        var entity = mapper.toEntity(dto);
        var saved = repository.save(entity);
        var body = mapper.toDto(saved);
        return ResponseEntity
                .created(URI.create("/api/v1/medicines/" + saved.getId()))
                .body(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicineDto> update(
            @PathVariable Long id,
            @RequestBody MedicineDto dto
    ) {
        return repository.findById(id)
                .map(existing -> {
                    var toSave = mapper.toEntity(dto);
                    // сохранить исходный id
                    var withId = existing.toBuilder()
                            .name(toSave.getName())
                            .internationalName(toSave.getInternationalName())
                            .dosageForm(toSave.getDosageForm())
                            .manufacturer(toSave.getManufacturer())
                            .prescriptionRequired(toSave.isPrescriptionRequired())
                            .build();
                    var saved = repository.save(withId);
                    return new ResponseEntity<>(mapper.toDto(saved), HttpStatus.OK);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
        }
    }
}

