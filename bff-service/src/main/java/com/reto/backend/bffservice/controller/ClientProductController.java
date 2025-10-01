package com.reto.backend.bffservice.controller;

import com.reto.backend.bffservice.dto.ClientResponse;
import com.reto.backend.bffservice.dto.ClientWithProductsResponse;
import com.reto.backend.bffservice.dto.ProductResponse;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import com.reto.backend.commonstarter.util.AESUtil;
import com.reto.backend.commonstarter.util.TrackingIdUtil;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/bff")
@RequiredArgsConstructor
@Tag(name = "BFF API", description = "Endpoints del BFF para clientes y productos")
public class ClientProductController {

    private final WebClient.Builder webClientBuilder;

    @GetMapping("/clients/{clientCode}")
    @Operation(
            summary = "Obtener cliente y sus productos",
            description = "Devuelve información del cliente y todos sus productos financieros usando el código único encriptado",
            responses = {
                    @ApiResponse(responseCode = "200", description = "OK"),
                    @ApiResponse(responseCode = "401", description = "No autorizado"),
                    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
            }
    )
    public Mono<ClientWithProductsResponse> getClientWithProducts(@PathVariable("clientCode") String encryptedCode) {
        WebClient client = webClientBuilder.build();

        CircuitBreaker clientServiceCB = CircuitBreaker.ofDefaults("clientServiceCB");
        CircuitBreaker productsCB = CircuitBreaker.ofDefaults("financialProductsCB");

        String clientServiceUrl = System.getenv("CLIENT_SERVICE_URL");
        String financialServiceUrl = System.getenv("FINANCIAL_PRODUCTS_SERVICE_URL");

        // Desencriptar código para usarlo en products
        String decryptedCode = AESUtil.decrypt(encryptedCode);

        // Generar tracking ID usando TrackingIdUtil
        return TrackingIdUtil.getCurrentTrackingId()
                .flatMap(trackingId -> {
                    // Llamar a CLIENT-SERVICE
                    Mono<ClientResponse> clientInfo = client.get()
                            .uri(clientServiceUrl + "/api/v1/clients/{clientCode}", encryptedCode)
                            .header(TrackingIdUtil.getTrackingIdHeader(), trackingId)
                            .retrieve()
                            .bodyToMono(ClientResponse.class)
                            .transformDeferred(CircuitBreakerOperator.of(clientServiceCB))
                            .retryWhen(Retry.fixedDelay(3, Duration.ofSeconds(1)))
                            .onErrorResume(ex -> Mono.just(
                                    ClientResponse.builder()
                                            .id(0L)
                                            .active(false)
                                            .unique_code("desconocido")
                                            .full_name("Desconocido")
                                            .build()
                            ));

                    // Llamar a FINANCIAL-PRODUCTS-SERVICE
                    Mono<List<ProductResponse>> products = client.get()
                            .uri(financialServiceUrl + "/api/v1/financial-products/{clientCode}", decryptedCode)
                            .header(TrackingIdUtil.getTrackingIdHeader(), trackingId)
                            .retrieve()
                            .bodyToFlux(ProductResponse.class)
                            .collectList()
                            .transformDeferred(CircuitBreakerOperator.of(productsCB))
                            .retryWhen(Retry.fixedDelay(3, Duration.ofSeconds(1)))
                            .onErrorResume(ex -> Mono.just(List.of()));


                    // Combinar resultados
                    return Mono.zip(clientInfo, products)
                            .map(tuple -> new ClientWithProductsResponse(
                                    tuple.getT1(),
                                    tuple.getT2(),
                                    trackingId
                            ));
                })
                // Contexto con un trackingId nuevo si no existe
                .contextWrite(TrackingIdUtil.withNewTrackingId());

    }

}
