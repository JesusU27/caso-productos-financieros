package com.reto.backend.clientservice.application.port.in;

import com.reto.backend.clientservice.domain.model.aggregates.Client;
import reactor.core.publisher.Mono;


public interface GetClientUseCase {

    /**
     * Retrieves a client by its encrypted unique code
     *
     * @param encryptedUniqueCode código encriptado
     * @return Mono con información de cliente
     * @throws com.reto.backend.clientservice.domain.exception.ClientNotFoundException si no se encuentra
     */
    Mono<Client> getClientByUniqueCode(String encryptedUniqueCode);
}
