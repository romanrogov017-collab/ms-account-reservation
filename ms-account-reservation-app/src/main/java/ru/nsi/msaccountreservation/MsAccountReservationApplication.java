package ru.nsi.msaccountreservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class MsAccountReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsAccountReservationApplication.class, args);
    }

}
