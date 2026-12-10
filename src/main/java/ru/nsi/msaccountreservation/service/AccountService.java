package ru.nsi.msaccountreservation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nsi.msaccountreservation.entity.AccountEntity;
import ru.nsi.msaccountreservation.repository.AccountRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;

    public List<AccountEntity> findAll() {
        return accountRepository.findAll();
    }

    public Optional<AccountEntity> findById(UUID id) {
        return accountRepository.findById(id);
    }

    @Transactional
    public AccountEntity save(AccountEntity account) {
        return accountRepository.save(account);
    }

    @Transactional
    public void deleteById(UUID id) {
        accountRepository.deleteById(id);
    }

    @Transactional
    public void deleteAll() {
        accountRepository.deleteAll();
    }
}
