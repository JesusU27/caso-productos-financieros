package com.reto.backend.financialproductsservice.infrastructure.config;


import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import com.reto.backend.financialproductsservice.domain.model.entities.TypeProduct;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.FinancialProductRepositoryAdapter;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.TypeProductRepositoryAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final FinancialProductRepositoryAdapter financialProductRepository;
    private final TypeProductRepositoryAdapter typeProductRepository;


    @Override
    public void run(String... args) {

        // ---------------------------
        // Tipos de productos
        // ---------------------------
        typeProductRepository.save(new TypeProduct(
                "TP-001",
                "Cuenta de Ahorros",
                "Cuenta de ahorros tradicional para clientes",
                true
        ));

        typeProductRepository.save(new TypeProduct(
                "TP-002",
                "Cuenta Corriente",
                "Cuenta corriente para clientes con cheque",
                true
        ));

        typeProductRepository.save(new TypeProduct(
                "TP-003",
                "Tarjeta de Crédito",
                "Tarjeta de crédito estándar",
                true
        ));

        System.out.println("DataLoader: tipos de productos loaded");

        // ---------------------------
        // Productos financieros
        // ---------------------------
        financialProductRepository.save(new FinancialProduct(
                "12345678",
                "PROD-12345",
                1L,
                "Cuenta de Ahorros",
                BigDecimal.valueOf(100000),
                "COP",
                "ACTIVO",
                LocalDate.now()
        ));

        financialProductRepository.save(new FinancialProduct(
                "12345678",
                "PROD-67890",
                2L,
                "Tarjeta de Crédito",
                BigDecimal.valueOf(500000),
                "COP",
                "ACTIVO",
                LocalDate.now()
        ));

        financialProductRepository.save(new FinancialProduct(
                "87654321",
                "PROD-54321",
                1L,
                "Cuenta Corriente",
                BigDecimal.valueOf(250000),
                "COP",
                "ACTIVO",
                LocalDate.now()
        ));

        System.out.println("DataLoader: financial products loaded");
    }

}
