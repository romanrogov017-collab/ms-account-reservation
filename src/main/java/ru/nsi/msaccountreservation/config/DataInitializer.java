package ru.nsi.msaccountreservation.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.nsi.msaccountreservation.entity.AccountStatus;
import ru.nsi.msaccountreservation.repository.AccountStatusRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AccountStatusRepository accountStatusRepository;

    @Override
    public void run(String... args) throws Exception {

        Map<String, String> requiredStatuses = Map.of(
                "NEW", "Счёт создан в БД",
                "IN_CREATION", "Запрос на создание счета был отправлен в смежную систему",
                "CREATED", "Счёт создан в смежной системе",
                "CANCELLED", "Счёт аннулирован",
                "CLOSED", "Счёт закрыт"
        );

        List<AccountStatus> existingStatuses = accountStatusRepository.findAll();
        Map<String, AccountStatus> existingByName = existingStatuses.stream()
                .collect(Collectors.toMap(AccountStatus::getName, s -> s));

        for (Map.Entry<String, String> entry : requiredStatuses.entrySet()) {
            if (!existingByName.containsKey(entry.getKey())) {
                AccountStatus status = new AccountStatus();
                status.setName(entry.getKey());
                status.setDescription(entry.getValue());
                accountStatusRepository.save(status);
            }
        }
    }
}
