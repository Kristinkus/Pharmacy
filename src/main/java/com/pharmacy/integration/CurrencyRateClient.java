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
 * Второй внешний REST‑клиент: курсы валют (exchangerate.host).
 */
@Component
public class CurrencyRateClient {

    private static final Logger log = LoggerFactory.getLogger(CurrencyRateClient.class);

    private final RestTemplate restTemplate = new RestTemplate();

    public Optional<Double> getRate(String base, String target) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://api.exchangerate.host/latest")
                .queryParam("base", base)
                .queryParam("symbols", target)
                .build()
                .toUri();
        try {
            Map<?, ?> body = restTemplate.getForObject(uri, Map.class);
            if (body == null) {
                return Optional.empty();
            }
            Object ratesObj = body.get("rates");
            if (ratesObj instanceof Map<?, ?> rates) {
                Object rate = rates.get(target);
                if (rate instanceof Number number) {
                    return Optional.of(number.doubleValue());
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to fetch currency rate: {}", ex.getMessage());
        }
        return Optional.empty();
    }
}

