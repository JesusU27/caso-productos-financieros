package com.reto.backend.financialproductsservice.application.services;


import com.reto.backend.financialproductsservice.application.port.in.CreateFinancialProductUseCase;
import com.reto.backend.financialproductsservice.application.port.in.GetFinancialProductsUseCase;
import com.reto.backend.financialproductsservice.application.port.out.FinancialProductRepository;
import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FinancialProductService implements GetFinancialProductsUseCase, CreateFinancialProductUseCase {

    private final FinancialProductRepository repository;

    public FinancialProductService(FinancialProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Flux<FinancialProduct> getProductsByClient(String clientUniqueCode) {
        return repository.findByClientUniqueCode(clientUniqueCode);
    }

    @Override
    public Mono<FinancialProduct> createProduct(FinancialProduct product) {
        if (product.getUniqueProductNumber() == null) {
            product.setUniqueProductNumber(UUID.randomUUID().toString());
        }

        product.setStatus("ACTIVE");
        product.setCreatedAt(LocalDateTime.now());

        return repository.save(product);
    }
}