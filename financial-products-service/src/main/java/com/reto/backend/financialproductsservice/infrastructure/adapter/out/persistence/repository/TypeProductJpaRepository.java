package com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.repository;


import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.entity.TypeProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TypeProductJpaRepository extends JpaRepository<TypeProductEntity, Long> {

    Optional<TypeProductEntity> findByUniqueCodeAndActiveTrue(String uniqueCode);

    boolean existsByUniqueCode(String uniqueCode);
}
