package com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.repository;

import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.entity.FinancialProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FinancialProductJpaRepository extends JpaRepository<FinancialProductEntity, Long> {
    List<FinancialProductEntity> findByClientUniqueCode(String clientUniqueCode);
}