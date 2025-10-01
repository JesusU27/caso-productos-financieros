package com.reto.backend.clientservice.infrastructure.adapter.out.persistence.repository;


import com.reto.backend.clientservice.infrastructure.adapter.out.persistence.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientJpaRepository extends JpaRepository<ClientEntity, Long> {

    Optional<ClientEntity> findByUniqueCode(String uniqueCode);

    Optional<ClientEntity> findByDocumentNumber(String documentNumber);

    boolean existsByUniqueCode(String uniqueCode);

    boolean existsByDocumentNumber(String documentNumber);

    Optional<ClientEntity> findByUniqueCodeAndActiveTrue(String uniqueCode);
}