package com.pharmacy.api.mapper;

import com.pharmacy.api.dto.MedicineDto;
import com.pharmacy.domain.model.Medicine;
import org.springframework.stereotype.Component;

@Component
public class MedicineMapper {

    public MedicineDto toDto(Medicine entity) {
        if (entity == null) return null;

        return MedicineDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .internationalName(entity.getInternationalName())
                .dosageForm(entity.getDosageForm())
                .manufacturer(entity.getManufacturer())
                .prescriptionRequired(entity.isPrescriptionRequired())
                .build();
    }

    public Medicine toEntity(MedicineDto dto) {
        if (dto == null) return null;

        return Medicine.builder()
                .id(dto.getId())
                .name(dto.getName())
                .internationalName(dto.getInternationalName())
                .dosageForm(dto.getDosageForm())
                .manufacturer(dto.getManufacturer())
                .prescriptionRequired(dto.isPrescriptionRequired())
                .build();
    }
}