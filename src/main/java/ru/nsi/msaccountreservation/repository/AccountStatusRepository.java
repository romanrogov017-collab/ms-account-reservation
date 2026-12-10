package ru.nsi.msaccountreservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.nsi.msaccountreservation.entity.AccountStatusEntity;

@Repository
public interface AccountStatusRepository extends JpaRepository<AccountStatusEntity, Integer> {
}
