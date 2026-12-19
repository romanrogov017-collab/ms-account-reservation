package ru.nsi.currencyclientstarter.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import ru.nsi.currencyclientstarter.CurrencyProperties;
import ru.nsi.currencyclientstarter.CurrencyService;

@AutoConfiguration
@EnableConfigurationProperties(CurrencyProperties.class)
public class CurrencyAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate currencyRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    @ConditionalOnMissingBean
    public CurrencyService currencyService(RestTemplate restTemplate, CurrencyProperties properties) {


        System.out.println("CurrencyProperties baseUrl = " + properties.getBaseUrl());
        System.out.println("CurrencyProperties apiKey = " + properties.getApiKey());



        return new CurrencyService(restTemplate, properties);
    }

}