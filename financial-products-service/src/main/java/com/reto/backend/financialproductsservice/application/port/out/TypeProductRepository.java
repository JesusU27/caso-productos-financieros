package com.reto.backend.financialproductsservice.application.port.out;


import com.reto.backend.financialproductsservice.domain.model.entities.TypeProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface TypeProductRepository {
    Optional<TypeProduct> findByUniqueCode(String uniqueCode);

    TypeProduct save(TypeProduct tipoProducto);

    boolean existsByUniqueCode(String uniqueCode);

    Mono<TypeProduct> findById(Long id);
    Flux<TypeProduct> findAll();
}
