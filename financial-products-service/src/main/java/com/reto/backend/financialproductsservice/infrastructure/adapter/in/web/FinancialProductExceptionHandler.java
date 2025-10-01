package com.reto.backend.financialproductsservice.infrastructure.adapter.in.web;


import com.reto.backend.commonstarter.dto.BaseResponse;
import com.reto.backend.commonstarter.util.TrackingIdUtil;
import com.reto.backend.financialproductsservice.domain.exception.FinancialProductNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
public class FinancialProductExceptionHandler {

    @ExceptionHandler(FinancialProductNotFoundException.class)
    public Mono<ResponseEntity<BaseResponse<Void>>> handleNotFound(
            FinancialProductNotFoundException ex, ServerWebExchange exchange) {

        return TrackingIdUtil.getCurrentTrackingId()
                .doOnNext(trackingId -> {
                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                            "Financial product not found: {}", ex.getMessage());
                })
                .map(trackingId -> {
                    BaseResponse.ErrorDetail errorDetail = BaseResponse.ErrorDetail.builder()
                            .code("PRODUCT_NOT_FOUND")
                            .description(ex.getMessage())
                            .build();

                    BaseResponse<Void> response = BaseResponse.error(
                            ex.getMessage(), trackingId, errorDetail);

                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
}