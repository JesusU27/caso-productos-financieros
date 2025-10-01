package com.reto.backend.clientservice.infrastructure.adapter.out.persistence;


import com.reto.backend.clientservice.application.port.out.ClientRepository;
import com.reto.backend.clientservice.domain.model.aggregates.Client;
import com.reto.backend.clientservice.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClientRepositoryAdapter implements ClientRepository {

    private final ClientJpaRepository jpaRepository;
    private final ClientMapper clientMapper;

    //AND IS ACTIVE
    @Override
    public Optional<Client> findByUniqueCode(String uniqueCode) {
        return jpaRepository.findByUniqueCodeAndActiveTrue(uniqueCode)
                .map(clientMapper::toDomain);
    }

    @Override
    public Mono<Client> findByUniqueCodeReactive(String uniqueCode) {
        return Mono.fromCallable(() -> findByUniqueCode(uniqueCode))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .subscribeOn(Schedulers.boundedElastic()); // 👈 aquí
    }


    @Override
    public Client save(Client client) {
        var entity = clientMapper.toEntity(client);
        var savedEntity = jpaRepository.save(entity);
        return clientMapper.toDomain(savedEntity);
    }

    @Override
    public boolean existsByUniqueCode(String uniqueCode) {
        return jpaRepository.existsByUniqueCode(uniqueCode);
    }

    @Override
    public List<Client> findAll() {
        return jpaRepository.findAll().stream()
                .map(clientMapper::toDomain)
                .toList();
    }
}