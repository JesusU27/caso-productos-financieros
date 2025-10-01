package com.reto.backend.clientservice.infrastructure.adapter.in.web;

import com.reto.backend.clientservice.application.port.in.GetClientUseCase;
import com.reto.backend.clientservice.infrastructure.adapter.in.web.dto.ClientResponse;
import com.reto.backend.clientservice.infrastructure.adapter.in.web.dto.ClientWebMapper;
import com.reto.backend.commonstarter.util.TrackingIdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Slf4j
public class ClientController {

    private final GetClientUseCase getClientUseCase;
    private final ClientWebMapper clientWebMapper;

    @GetMapping("/{encryptedCode}")
    public Mono<ResponseEntity<ClientResponse>> getClientByCode(@PathVariable("encryptedCode") String encryptedCode,
                                                                @RequestHeader(value = "X-Tracking-ID", required = false) String trackingIdHeader) {
        log.info("Getting client by encrypted code: {}", encryptedCode);

        return Mono.justOrEmpty(trackingIdHeader)
                .defaultIfEmpty(TrackingIdUtil.generateTrackingId())
                .flatMap(trackingId -> {

                    TrackingIdUtil.logWithTrackingId(trackingId, "Getting client by encrypted code: {}", encryptedCode);

                    return getClientUseCase.getClientByUniqueCode(encryptedCode)
                            .map(clientWebMapper::toResponse)
                            .map(ResponseEntity::ok)
                            .doOnSuccess(response -> TrackingIdUtil.logWithTrackingId(trackingId, "Client retrieved successfully"))
                            .doOnError(error -> TrackingIdUtil.logErrorWithTrackingId(trackingId,
                                    "Error retrieving client", error));
                });
    }
}