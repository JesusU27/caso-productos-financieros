package com.reto.backend.clientservice.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.reto.backend.clientservice.infrastructure.adapter.out.persistence.repository")
@EnableJpaAuditing
public class DatabaseConfig {
}