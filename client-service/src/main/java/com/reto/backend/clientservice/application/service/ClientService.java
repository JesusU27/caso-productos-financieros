package com.reto.backend.clientservice.application.service;

import com.reto.backend.clientservice.application.port.in.GetClientUseCase;
import com.reto.backend.clientservice.application.port.out.ClientRepository;
import com.reto.backend.clientservice.domain.exception.ClientNotFoundException;
import com.reto.backend.clientservice.domain.model.aggregates.Client;
import com.reto.backend.commonstarter.util.AESUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

//impl del servicio en base al caso de uso
@Service
@RequiredArgsConstructor
@Slf4j
public class ClientService implements GetClientUseCase {

    private final ClientRepository clientRepository;
    private static final String SECRET_KEY = "MySecretKey12345";
    private static final String ALGORITHM = "AES/ECB/PKCS5Padding";

    @Override
    //Usa AESUTIL de common-starter
    public Mono<Client> getClientByUniqueCode(String encryptedCode) {
        return Mono.fromCallable(() -> AESUtil.decrypt(encryptedCode))
                .flatMap(clientRepository::findByUniqueCodeReactive)
                .switchIfEmpty(Mono.error(() -> new ClientNotFoundException(encryptedCode)))
                .doOnSuccess(client -> log.info("Client found with code: {}", client.getUniqueCode()))
                .doOnError(error -> log.error("Error finding client with encrypted code: {}", encryptedCode, error));
    }



}