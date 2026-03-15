package com.pharmacy.api;

import com.pharmacy.api.dto.MedicineDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class MedicineControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void searchMedicinesReturnsOk() {
        ResponseEntity<String> response =
                restTemplate.getForEntity("/api/v1/medicines?page=0&size=5", String.class);
        assert response.getStatusCode() == HttpStatus.OK;
    }

    @Test
    void getNonExistingMedicineReturns404() {
        ResponseEntity<MedicineDto> response =
                restTemplate.getForEntity("/api/v1/medicines/999999", MedicineDto.class);
        assert response.getStatusCode() == HttpStatus.NOT_FOUND;
    }
}

