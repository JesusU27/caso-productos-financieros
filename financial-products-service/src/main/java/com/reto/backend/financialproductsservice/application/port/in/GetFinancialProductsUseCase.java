package com.reto.backend.financialproductsservice.application.port.in;

import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import reactor.core.publisher.Flux;

public interface GetFinancialProductsUseCase {
    Flux<FinancialProduct> getProductsByClient(String clientUniqueCode);
}

