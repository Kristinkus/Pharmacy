package com.pharmacy.integration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;
import java.util.Optional;

/**
 * Простейший клиент к публичному API погоды (open-meteo.com).
 * Используется как демонстрация внешней REST-интеграции.
 */
@Component
public class WeatherClient {

    private static final Logger log = LoggerFactory.getLogger(WeatherClient.class);

    private final RestTemplate restTemplate = new RestTemplate();

    public Optional<Double> getCurrentTemperature(double lat, double lon) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://api.open-meteo.com/v1/forecast")
                .queryParam("latitude", lat)
                .queryParam("longitude", lon)
                .queryParam("current_weather", true)
                .build()
                .toUri();

        try {
            Map<?, ?> body = restTemplate.getForObject(uri, Map.class);
            if (body == null) {
                return Optional.empty();
            }
            Object current = body.get("current_weather");
            if (current instanceof Map<?, ?> currentMap) {
                Object temp = currentMap.get("temperature");
                if (temp instanceof Number number) {
                    return Optional.of(number.doubleValue());
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to fetch weather from external API: {}", ex.getMessage());
        }
        return Optional.empty();
    }
}

