package com.reto.backend.clientservice.application.port.out;

import com.reto.backend.clientservice.domain.model.aggregates.Client;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para acceso a datos del cliente
 * Define el contrato de lo que necesita la aplicación de la infraestructura
 */


public interface ClientRepository {

    /**
     * Finds a client by its unique code
     *
     * @param uniqueCode unique client code (already decrypted)
     * @return Optional with the client if it exists
     */
    Optional<Client> findByUniqueCode(String uniqueCode);

    /**
     * Reactive version to find a client by unique code
     *
     * @param uniqueCode unique client code (already decrypted)
     * @return Mono with the client if it exists
     */
    Mono<Client> findByUniqueCodeReactive(String uniqueCode);

    /**
     * Saves or updates a client
     *
     * @param client client to save
     * @return saved client
     */
    Client save(Client client);

    /**
     * Checks if a client exists with the given unique code
     *
     * @param uniqueCode unique code to verify
     * @return true if it exists, false otherwise
     */
    boolean existsByUniqueCode(String uniqueCode);


    List<Client> findAll();
}
