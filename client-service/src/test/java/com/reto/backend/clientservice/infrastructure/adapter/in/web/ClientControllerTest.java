package com.reto.backend.clientservice.infrastructure.adapter.in.web;

import com.reto.backend.clientservice.application.port.in.GetClientUseCase;
import com.reto.backend.clientservice.domain.model.aggregates.Client;
import com.reto.backend.clientservice.infrastructure.adapter.in.web.dto.ClientResponse;
import com.reto.backend.clientservice.infrastructure.adapter.in.web.dto.ClientWebMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = ClientController.class)
class ClientControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockBean
    private GetClientUseCase getClientUseCase;

    @MockBean
    private ClientWebMapper clientWebMapper;

    @Test
    void testGetClientByCode() {
        String encryptedCode = "ENCRYPTED123";

        // Mock del domain/model devuelto por el UseCase
        var clientDomain = new Client();

        // Mock del DTO de respuesta
        ClientResponse responseDto = new ClientResponse();
        responseDto.setFirstName("Juan");
        responseDto.setLastName("Perez");

        // Mockeamos el comportamiento del UseCase y Mapper
        Mockito.when(getClientUseCase.getClientByUniqueCode(encryptedCode))
                .thenReturn(Mono.just(clientDomain));
        Mockito.when(clientWebMapper.toResponse(clientDomain))
                .thenReturn(responseDto);

        // Ejecutamos el test con WebTestClient
        webClient.get()
                .uri("/api/v1/clients/{encryptedCode}", encryptedCode)
                .header("X-Tracking-ID", "TRK-TEST123")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ClientResponse.class)
                .isEqualTo(responseDto);
    }
}
