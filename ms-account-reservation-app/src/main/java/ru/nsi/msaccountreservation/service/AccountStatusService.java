package ru.nsi.msaccountreservation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nsi.msaccountreservation.entity.AccountStatusEntity;
import ru.nsi.msaccountreservation.repository.AccountStatusRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountStatusService {

    private final AccountStatusRepository accountStatusRepository;

    public List<AccountStatusEntity> findAll() {
        return accountStatusRepository.findAll();
    }

    public Optional<AccountStatusEntity> findByName(String name) {
        return accountStatusRepository.findAll().stream()
                .filter(a -> a.getName().equals(name))
                .findFirst();
    }

    public Optional<AccountStatusEntity> findById(Integer id) {
        return accountStatusRepository.findById(id);
    }
}
