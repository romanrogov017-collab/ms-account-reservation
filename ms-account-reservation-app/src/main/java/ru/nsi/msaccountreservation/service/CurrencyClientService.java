package ru.nsi.msaccountreservation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.nsi.currencyclientstarter.CurrencyService;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyClientService {

    private final CurrencyService currencyService;

    public BigDecimal getRate(String from, String to) {
        try {
            BigDecimal rate = currencyService.getExchangeRate(from, to);
            log.info("Курс {} -> {}: {}", from, to, rate);
            return rate;
        } catch (Exception e) {
            log.error("Ошибка при получении курса {} -> {}: {}", from, to, e.getMessage());
            throw new RuntimeException("Не удалось получить курс валют", e);
        }
    }
}
