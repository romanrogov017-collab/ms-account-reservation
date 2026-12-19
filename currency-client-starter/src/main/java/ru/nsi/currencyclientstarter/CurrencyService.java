package ru.nsi.currencyclientstarter;

import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

public class CurrencyService {

    private final RestTemplate restTemplate;
    private final CurrencyProperties properties;

    public CurrencyService(RestTemplate restTemplate, CurrencyProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        String url = String.format("%s/convert?from=%s&to=%s&amount=1&access_key=%s",
                properties.getBaseUrl(), fromCurrency, toCurrency, properties.getApiKey());

        // Пример ответа exchangerate.host: { "result": 1.23, "success": true, ... }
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

        public void setResult(BigDecimal result) {
            this.result = result;
        }
    }
}