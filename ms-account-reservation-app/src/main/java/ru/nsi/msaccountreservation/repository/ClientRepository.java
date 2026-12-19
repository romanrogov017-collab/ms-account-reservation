package ru.nsi.msaccountreservation.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.nsi.msaccountreservation.entity.ClientEntity;

import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {

    boolean existsByMdmId (Long mdmId);

//    Optional<ClientEntity> findByMdmId(Long mdmId);
//
@Query("""
        SELECT c FROM ClientEntity c
        WHERE (:lastName IS NULL OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', CAST(:lastName AS string), '%')))
          AND (:mdmId IS NULL OR c.mdmId = :mdmId)
        """)
Page<ClientEntity> search(@Param("lastName") String lastName,
                          @Param("mdmId") Long mdmId,
                          Pageable pageable);
}
