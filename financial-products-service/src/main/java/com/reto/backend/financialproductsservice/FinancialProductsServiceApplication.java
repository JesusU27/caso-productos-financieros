package com.reto.backend.financialproductsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.reto.backend.financialproductsservice")
public class FinancialProductsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancialProductsServiceApplication.class, args);
    }

}
