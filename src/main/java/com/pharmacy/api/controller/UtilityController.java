package com.pharmacy.api.controller;

import com.pharmacy.integration.CurrencyRateClient;
import com.pharmacy.integration.WeatherClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Вспомогательный контроллер для демонстрации интеграции с внешними REST API.
 */
@RestController
@RequestMapping("/api/v1/utils")
public class UtilityController {

    private final WeatherClient weatherClient;
    private final CurrencyRateClient currencyRateClient;

    public UtilityController(WeatherClient weatherClient,
                             CurrencyRateClient currencyRateClient) {
        this.weatherClient = weatherClient;
        this.currencyRateClient = currencyRateClient;
    }

    @GetMapping("/weather")
    public Map<String, Object> getWeather(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon
    ) {
        var tempOpt = weatherClient.getCurrentTemperature(lat, lon);
        return Map.of(
                "latitude", lat,
                "longitude", lon,
                "temperature", tempOpt.orElse(null)
        );
    }

    @GetMapping("/rate")
    public Map<String, Object> getCurrencyRate(
            @RequestParam("base") String base,
            @RequestParam("target") String target
    ) {
        var rateOpt = currencyRateClient.getRate(base, target);
        return Map.of(
                "base", base,
                "target", target,
                "rate", rateOpt.orElse(null)
        );
    }
}

