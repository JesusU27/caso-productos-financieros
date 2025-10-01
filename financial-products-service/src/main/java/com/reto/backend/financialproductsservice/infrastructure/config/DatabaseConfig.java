package com.reto.backend.financialproductsservice.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.repository")
@EnableJpaAuditing
public class DatabaseConfig {
}

