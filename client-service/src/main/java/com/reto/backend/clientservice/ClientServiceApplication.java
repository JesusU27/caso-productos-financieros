package com.reto.backend.clientservice;

import com.reto.backend.clientservice.application.service.ClientService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {
        "com.reto.backend.clientservice",
        "com.reto.backend.commonstarter"  // Incluye el common-starter
})
@EnableTransactionManagement
@EnableConfigurationProperties
public class ClientServiceApplication {

    public static void main(String[] args) {


        SpringApplication.run(ClientServiceApplication.class, args);


    }

}
