package com.reto.backend.clientservice.infrastructure.config;

import com.reto.backend.clientservice.domain.model.aggregates.Client;
import com.reto.backend.clientservice.infrastructure.adapter.out.persistence.ClientRepositoryAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final ClientRepositoryAdapter repository;

    @Override
    public void run(String... args) {

        repository.save(new Client(
                "12345678",
                "Juan Carlos",
                "Pérez González",
                "CC",
                "12345678",
                LocalDateTime.now(),
                LocalDateTime.now(),
                true
        ));

        repository.save(new Client(
                "87654321",
                "María Elena",
                "García López",
                "CC",
                "87654321",
                LocalDateTime.now(),
                LocalDateTime.now(),
                true
        ));

        repository.save(new Client(
                "11223344",
                "Pedro Antonio",
                "Rodríguez Silva",
                "CE",
                "11223344",
                LocalDateTime.now(),
                LocalDateTime.now(),
                true
        ));

        System.out.println("DataLoader: clients loaded");
    }
}
