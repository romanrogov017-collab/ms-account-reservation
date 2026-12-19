package ru.nsi.msaccountreservation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.nsi.msaccountreservation.service.CurrencyClientService;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class CurrencyTest {

    private final CurrencyClientService currencyClientService;

    @GetMapping("/currency/rate")
    public BigDecimal getRate(@RequestParam String from, @RequestParam String to) {
        return currencyClientService.getRate(from, to);
    }
}
