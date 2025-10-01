package com.reto.backend.clientservice.infrastructure.adapter.in.web;

import com.reto.backend.clientservice.domain.exception.ClientNotFoundException;
import com.reto.backend.commonstarter.dto.BaseResponse;
import com.reto.backend.commonstarter.util.TrackingIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
public class ClientExceptionHandler {

    @ExceptionHandler(ClientNotFoundException.class)
    public Mono<ResponseEntity<BaseResponse<Void>>> handleClientNotFound(
            ClientNotFoundException ex, ServerWebExchange exchange) {

        return TrackingIdUtil.getCurrentTrackingId()
                .doOnNext(trackingId -> {
                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                            "Client not found: {}", ex.getMessage());
                })
                .map(trackingId -> {
                    BaseResponse.ErrorDetail errorDetail = BaseResponse.ErrorDetail.builder()
                            .code("CLIENT_NOT_FOUND")
                            .description(ex.getMessage())
                            .build();

                    BaseResponse<Void> response = BaseResponse.error(
                            ex.getMessage(), trackingId, errorDetail);

                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
}
