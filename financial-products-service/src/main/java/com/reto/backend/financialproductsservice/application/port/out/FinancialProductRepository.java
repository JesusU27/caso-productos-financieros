package com.reto.backend.financialproductsservice.application.port.out;


import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface FinancialProductRepository {
    Flux<FinancialProduct> findByClientUniqueCode(String clientUniqueCode);
    Mono<FinancialProduct> save(FinancialProduct product);
    Flux<FinancialProduct> findAll();
}

