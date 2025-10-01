package com.reto.backend.financialproductsservice.application.port.in;


import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import reactor.core.publisher.Mono;

public interface CreateFinancialProductUseCase {
    Mono<FinancialProduct> createProduct(FinancialProduct product);
}
