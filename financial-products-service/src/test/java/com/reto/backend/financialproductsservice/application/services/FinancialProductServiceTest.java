package com.reto.backend.financialproductsservice.application.services;

import com.reto.backend.financialproductsservice.application.port.out.FinancialProductRepository;
import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

class FinancialProductServiceTest {

    private FinancialProductRepository repository;
    private FinancialProductService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(FinancialProductRepository.class);
        service = new FinancialProductService(repository);
    }

    @Test
    void testGetProductsByClient() {
        String clientCode = "12345678";

        FinancialProduct product1 = new FinancialProduct(
                1L, clientCode, UUID.randomUUID().toString(), 1L,
                "Cuenta Ahorro", new BigDecimal("1000.50"), "USD", "ACTIVE",
                LocalDate.of(2025, 9, 15), LocalDateTime.now(), LocalDateTime.now()
        );

        Mockito.when(repository.findByClientUniqueCode(clientCode))
                .thenReturn(Flux.just(product1));

        Flux<FinancialProduct> result = service.getProductsByClient(clientCode);

        StepVerifier.create(result)
                .expectNextMatches(p -> p.getClientUniqueCode().equals(clientCode)
                        && p.getName().equals("Cuenta Ahorro"))
                .verifyComplete();
    }

    @Test
    void testCreateProduct() {
        FinancialProduct product = new FinancialProduct(
                null, "12345678", null, 1L,
                "Cuenta Ahorro", new BigDecimal("1000.50"), "USD", null,
                LocalDate.of(2025, 9, 15), null, null
        );

        FinancialProduct savedProduct = new FinancialProduct(
                1L, "12345678", UUID.randomUUID().toString(), 1L,
                "Cuenta Ahorro", new BigDecimal("1000.50"), "USD", "ACTIVE",
                LocalDate.of(2025, 9, 15), LocalDateTime.now(), LocalDateTime.now()
        );

        Mockito.when(repository.save(Mockito.any(FinancialProduct.class)))
                .thenReturn(Mono.just(savedProduct));

        Mono<FinancialProduct> result = service.createProduct(product);

        StepVerifier.create(result)
                .expectNextMatches(p -> p.getStatus().equals("ACTIVE")
                        && p.getUniqueProductNumber() != null)
                .verifyComplete();
    }
}
