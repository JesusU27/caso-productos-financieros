package com.reto.backend.financialproductsservice.infrastructure.adapter.in.web;

import com.reto.backend.financialproductsservice.application.port.in.CreateFinancialProductUseCase;
import com.reto.backend.financialproductsservice.application.port.in.GetFinancialProductsUseCase;
import com.reto.backend.financialproductsservice.application.port.out.FinancialProductRepository;
import com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto.CreateFinancialProductRequest;
import com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto.FinancialProductResponse;
import com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto.FinancialProductWebMapper;
import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


@WebFluxTest(controllers = FinancialProductController.class)
class FinancialProductControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private FinancialProductRepository repository;

    @MockBean
    private GetFinancialProductsUseCase getUseCase;

    @MockBean
    private CreateFinancialProductUseCase createUseCase;

    @MockBean
    private FinancialProductWebMapper webMapper;

    @Test
    void testGetProductsByClient() {
        FinancialProduct product = new FinancialProduct(
                1L,
                "12345678",
                UUID.randomUUID().toString(),
                1L,
                "Cuenta Ahorro",
                new BigDecimal("1000.50"),
                "USD",
                "ACTIVE",
                LocalDate.of(2025, 9, 15),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        FinancialProductResponse response = new FinancialProductResponse();
        response.setName(product.getName());

        Mockito.when(getUseCase.getProductsByClient("12345678")).thenReturn(Flux.just(product));
        Mockito.when(webMapper.toResponse(product)).thenReturn(response);

        webClient.get()
                .uri("/api/v1/financial-products/12345678")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(FinancialProductResponse.class)
                .hasSize(1)
                .contains(response);
    }

    @Test
    void testCreateProduct() {
        // DTO que el controller espera
        CreateFinancialProductRequest request = new CreateFinancialProductRequest();
        request.setClientUniqueCode("12345678");
        request.setTypeProductId(1L);
        request.setName("Cuenta Ahorro");
        request.setBalance(new BigDecimal("1000.50"));
        request.setCurrency("USD");
        request.setOpeningDate(LocalDate.of(2025, 9, 15));

        // Entidad que el useCase retornará
        FinancialProduct product = new FinancialProduct(
                1L,
                request.getClientUniqueCode(),
                UUID.randomUUID().toString(),
                request.getTypeProductId(),
                request.getName(),
                request.getBalance(),
                request.getCurrency(),
                "ACTIVE",
                request.getOpeningDate(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        FinancialProductResponse response = new FinancialProductResponse();
        response.setName(product.getName());

        // Mock del useCase y del mapper
        Mockito.when(createUseCase.createProduct(Mockito.any(FinancialProduct.class)))
                .thenReturn(Mono.just(product));
        Mockito.when(webMapper.toResponse(product)).thenReturn(response);

        // Test del endpoint
        webClient.post()
                .uri("/api/v1/financial-products")
                .bodyValue(request)  // enviamos el DTO correcto
                .exchange()
                .expectStatus().isOk()
                .expectBody(FinancialProductResponse.class)
                .isEqualTo(response);
    }
}

