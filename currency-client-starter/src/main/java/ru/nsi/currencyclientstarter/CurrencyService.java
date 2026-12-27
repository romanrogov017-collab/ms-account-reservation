package ru.nsi.currencyclientstarter;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

public class CurrencyService {

    private final RestTemplate restTemplate;
    private final CurrencyProperties properties;

    public CurrencyService(RestTemplate restTemplate, CurrencyProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    @Cacheable(cacheNames = "exchangeRates", key = "#fromCurrency + ':' + #toCurrency")
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        String url = String.format("%s/convert?from=%s&to=%s&amount=1&access_key=%s",
                properties.getBaseUrl(), fromCurrency, toCurrency, properties.getApiKey());

        System.out.println("Запрос на курс валют пошел");
        CurrencyResponse response = restTemplate.getForObject(url, CurrencyResponse.class);
        if (response == null || response.getResult() == null) {
            throw new RuntimeException("Не удалось получить курс валют");
        }
        return response.getResult();
    }

    public static class CurrencyResponse {
        private BigDecimal result;

        public BigDecimal getResult() {
            return result;
        }
    }
}
