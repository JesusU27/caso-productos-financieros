package com.reto.backend.commonstarter.exception;


import com.reto.backend.commonstarter.dto.BaseResponse;
import com.reto.backend.commonstarter.util.TrackingIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

/**
 * Manejador GLOBAL de excepciones para WebFlux
 *
 * PROPÓSITO:
 * - Centralizar el manejo de TODAS las excepciones del sistema
 * - Convertir excepciones en respuestas BaseResponse consistentes
 * - Mapear excepciones a códigos HTTP apropiados
 * - Incluir tracking ID en todas las respuestas de error
 * - Loggear errores de forma estandarizada
 *
 * ANOTACIÓN @RestControllerAdvice:
 * - Actúa como un "interceptor global" de excepciones
 * - Se aplica a TODOS los controllers del sistema
 *
 * FLUJO:
 * 1. Controller lanza excepción
 * 2. Este handler la captura automáticamente
 * 3. Convierte a BaseResponse con tracking ID
 * 4. Devuelve ResponseEntity con HTTP status apropiado
 */
@Slf4j
@RestControllerAdvice  // Aplica a todos los controllers del sistema
public class GlobalExceptionHandler {

    // === MANEJO DE EXCEPCIONES DE NEGOCIO ===

    /**
     * Maneja todas las BusinessException del sistema
     *
     * CUANDO SE EJECUTA:
     * - throw BusinessException.notFound("Cliente", "CLI001");
     * - throw BusinessException.validationError("Campo requerido", "campo");
     * - etc.
     *
     * PROCESO:
     * 1. Obtiene tracking ID del contexto reactivo
     * 2. Logea el error con tracking ID
     * 3. Crea BaseResponse con información del error
     * 4. Mapea a HTTP status apropiado
     *
     * @param ex BusinessException capturada
     * @param exchange ServerWebExchange (contexto de la petición web)
     * @return Mono con ResponseEntity que contiene BaseResponse de error
     */
    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<BaseResponse<Void>>> handleBusinessException(
            BusinessException ex, ServerWebExchange exchange) {

        return TrackingIdUtil.getCurrentTrackingId()
                .doOnNext(trackingId -> {
                    // Log del error con toda la información
                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                            "Business exception occurred: {}", ex.getFullErrorInfo());
                })
                .map(trackingId -> {
                    // Crear detalle del error
                    BaseResponse.ErrorDetail errorDetail = BaseResponse.ErrorDetail.builder()
                            .code(ex.getErrorCode())
                            .description(ex.getMessage())
                            .field(ex.getField())  // puede ser null
                            .build();

                    // Crear respuesta de error
                    BaseResponse<Void> response = BaseResponse.error(
                            ex.getMessage(), trackingId, errorDetail);

                    // Mapear a HTTP status apropiado
                    HttpStatus status = mapBusinessExceptionToHttpStatus(ex);

                    return ResponseEntity.status(status).body(response);
                });
    }

    // === MANEJO DE ERRORES DE VALIDACIÓN ===

    /**
     * Maneja errores de validación de Spring (WebFlux)
     *
     * CUANDO SE EJECUTA:
     * - @Valid en controllers con datos inválidos
     * - @NotNull, @NotEmpty, etc. fallan
     *
     * EJEMPLO:
     * public Mono<BaseResponse<Cliente>> create(@Valid @RequestBody CreateClienteRequest request)
     * Si 'request' falla validación → este método se ejecuta
     *
     * @param ex WebExchangeBindException (específica de WebFlux)
     * @param exchange ServerWebExchange
     * @return Mono con ResponseEntity de error de validación
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<BaseResponse<Void>>> handleValidationException(
            WebExchangeBindException ex, ServerWebExchange exchange) {

        return TrackingIdUtil.getCurrentTrackingId()
                .doOnNext(trackingId -> {
                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                            "Validation error occurred with {} field errors",
                            ex.getBindingResult().getFieldErrorCount());
                })
                .map(trackingId -> {
                    // Construir mensaje de error combinando todos los errores de campo
                    String errorMessage = "Validation failed: " +
                            ex.getBindingResult().getFieldErrors().stream()
                                    .map(FieldError::getDefaultMessage)
                                    .collect(Collectors.joining(", "));

                    // Obtener todos los campos que fallaron
                    String failedFields = ex.getBindingResult().getFieldErrors().stream()
                            .map(FieldError::getField)
                            .collect(Collectors.joining(", "));

                    // Crear detalle del error
                    BaseResponse.ErrorDetail errorDetail = BaseResponse.ErrorDetail.builder()
                            .code("VALIDATION_ERROR")
                            .description(errorMessage)
                            .field(failedFields)
                            .build();

                    BaseResponse<Void> response = BaseResponse.error(
                            errorMessage, trackingId, errorDetail);

                    return ResponseEntity.badRequest().body(response);
                });
    }

    // === MANEJO DE ERRORES DE SEGURIDAD ===

    /**
     * Maneja errores de autenticación (credenciales inválidas)
     *
     *
     * @param ex BadCredentialsException
     * @param exchange ServerWebExchange
     * @return Mono con ResponseEntity 401 Unauthorized
     */
    @ExceptionHandler(BadCredentialsException.class)
    public Mono<ResponseEntity<BaseResponse<Void>>> handleAuthenticationException(
            BadCredentialsException ex, ServerWebExchange exchange) {

        return TrackingIdUtil.getCurrentTrackingId()
                .doOnNext(trackingId -> {
                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                            "Authentication error: {}", ex.getMessage());
                })
                .map(trackingId -> {
                    BaseResponse.ErrorDetail errorDetail = BaseResponse.ErrorDetail.builder()
                            .code("AUTHENTICATION_ERROR")
                            .description("Authentication failed - invalid credentials")
                            .build();

                    BaseResponse<Void> response = BaseResponse.error(
                            "Authentication failed", trackingId, errorDetail);

                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                });
    }

    // === MANEJO DE ERRORES GENÉRICOS ===

    /**
     * Maneja CUALQUIER otra excepción no controlada específicamente
     *
     * CUANDO SE EJECUTA:
     * - NullPointerException
     * - IllegalArgumentException
     * - Errores de conexión a BD
     * - Cualquier RuntimeException no manejada arriba
     *
     * IMPORTANTE: Este es el "catch-all" final
     *
     * @param ex Exception genérica
     * @param exchange ServerWebExchange
     * @return Mono con ResponseEntity 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<BaseResponse<Void>>> handleGenericException(
            Exception ex, ServerWebExchange exchange) {

        return TrackingIdUtil.getCurrentTrackingId()
                .doOnNext(trackingId -> {
                    // Log completo del error (stack trace incluido)
                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                            "Unexpected error occurred: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
                    log.error("Full stack trace for tracking ID [{}]:", trackingId, ex);
                })
                .map(trackingId -> {
                    BaseResponse.ErrorDetail errorDetail = BaseResponse.ErrorDetail.builder()
                            .code("INTERNAL_ERROR")
                            .description("An unexpected error occurred")
                            .build();

                    // NO exponer detalles internos del error al cliente
                    BaseResponse<Void> response = BaseResponse.error(
                            "Internal server error", trackingId, errorDetail);

                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                });
    }

    // === MÉTODO PRIVADO PARA MAPEO DE HTTP STATUS ===

    /**
     * Mapea BusinessException a código HTTP apropiado
     *
     * MAPEOS:
     * - NOT_FOUND → 404
     * - VALIDATION_ERROR → 400
     * - AUTHENTICATION_ERROR → 401
     * - ACCESS_DENIED → 403
     * - SERVICE_UNAVAILABLE → 503
     * - Otros → 500
     *
     * @param ex BusinessException a mapear
     * @return HttpStatus apropiado
     */
    private HttpStatus mapBusinessExceptionToHttpStatus(BusinessException ex) {
        return switch (ex.getErrorCode()) {
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "VALIDATION_ERROR", "INVALID_DATA", "ENCRYPTION_ERROR" -> HttpStatus.BAD_REQUEST;
            case "AUTHENTICATION_ERROR" -> HttpStatus.UNAUTHORIZED;
            case "ACCESS_DENIED" -> HttpStatus.FORBIDDEN;
            case "ALREADY_EXISTS" -> HttpStatus.CONFLICT;
            case "SERVICE_UNAVAILABLE" -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

}