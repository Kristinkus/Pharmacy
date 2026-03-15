package com.pharmacy.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicineDto {
    private Long id;
    private String name;
    private String internationalName;
    private String dosageForm;
    private String manufacturer;
    private boolean prescriptionRequired;
}