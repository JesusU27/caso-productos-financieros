package com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence;


import com.reto.backend.financialproductsservice.application.port.out.TypeProductRepository;

import com.reto.backend.financialproductsservice.domain.model.entities.TypeProduct;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.entity.TypeProductEntity;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.repository.TypeProductJpaRepository;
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
public class TypeProductRepositoryAdapter implements TypeProductRepository {

    private final TypeProductJpaRepository jpaRepository;
    private final TypeProductMapper mapper;

    @Override
    public Optional<TypeProduct> findByUniqueCode(String uniqueCode) {
        return jpaRepository.findByUniqueCodeAndActiveTrue(uniqueCode)
                .map(mapper::toDomain);
    }

    @Override
    public TypeProduct save(TypeProduct tipoProducto) {
        TypeProductEntity entity = mapper.toEntity(tipoProducto);
        TypeProductEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public boolean existsByUniqueCode(String uniqueCode) {
        return jpaRepository.existsByUniqueCode(uniqueCode);
    }


    @Override
    public Mono<TypeProduct> findById(Long id) {
        // Busca la entidad en JPA y la mapea a dominio de manera reactiva
        return Mono.fromCallable(() -> jpaRepository.findById(id))
                .flatMap(optional -> optional
                        .map(entity -> Mono.just(mapper.toDomain(entity)))
                        .orElseGet(Mono::empty));
    }

    @Override
    public Flux<TypeProduct> findAll() {
        // Recupera todas las entidades y las mapea a dominio de manera reactiva
        return Flux.fromIterable(jpaRepository.findAll())
                .map(mapper::toDomain);
    }


}
