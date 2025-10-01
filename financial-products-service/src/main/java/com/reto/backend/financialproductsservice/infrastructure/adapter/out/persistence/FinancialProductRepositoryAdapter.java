package com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence;


import com.reto.backend.financialproductsservice.application.port.out.FinancialProductRepository;

import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.repository.FinancialProductJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class FinancialProductRepositoryAdapter implements FinancialProductRepository {

    private final FinancialProductJpaRepository jpaRepository;
    private final FinancialProductMapper mapper;


    @Override
    public Flux<FinancialProduct> findByClientUniqueCode(String clientUniqueCode) {
        return Flux.fromIterable(jpaRepository.findByClientUniqueCode(clientUniqueCode))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<FinancialProduct> save(FinancialProduct product) {
        var entity = mapper.toEntity(product);
        var saved = jpaRepository.save(entity);
        return Mono.just(mapper.toDomain(saved));
    }

    @Override
    public Flux<FinancialProduct> findAll() {
        return null;
    }
}