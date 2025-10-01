package com.reto.backend.commonstarter.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO BASE para todas las respuestas del sistema
 *
 * PROPÓSITO:
 * - Estandarizar el formato de TODAS las respuestas API
 * - Incluir tracking ID para rastreo entre microservicios
 * - Manejar tanto éxitos como errores de forma consistente
 *
 * EJEMPLO DE USO:
 * // Respuesta exitosa con datos
 * BaseResponse<Cliente> response = BaseResponse.success(cliente, "TRK-123");
 *
 * // Respuesta de error
 * BaseResponse<Void> error = BaseResponse.error("Cliente no encontrado", "TRK-123");
 */
@Data                                         // Lombok: genera getters, setters, toString, etc.
@Builder                                     // Patrón Builder para crear objetos
@AllArgsConstructor                         // Constructor con todos los parámetros
@NoArgsConstructor                          // Constructor sin parámetros [Jackson]
@JsonInclude(JsonInclude.Include.NON_NULL)  // Jackson: no incluye campos null en el JSON
public class BaseResponse<T> {

    // === CAMPOS PRINCIPALES ===

    /**
     * ID único para rastrear este request a través de todos los microservicios
     * Formato: "TRK-XXXXXXXXXXXX" (generado en BFF, propagado a todos los servicios)
     */
    private String trackingId;

    /**
     * Indica si la operación fue exitosa
     * true = éxito, false = error
     */
    private boolean success;

    /**
     * Mensaje descriptivo de la respuesta
     * Ejemplos: "Success", "Cliente no encontrado", "Error de validación"
     */
    private String message;

    /**
     * Los datos reales de la respuesta (puede ser cualquier tipo)
     * null en caso de error o operaciones sin retorno (como DELETE)
     */
    private T data;

    /**
     * Momento exacto en que se generó esta respuesta
     * Útil para debugging y auditoría
     */
    private LocalDateTime timestamp;

    /**
     * Detalles adicionales del error (solo cuando success = false)
     * null en respuestas exitosas
     */
    private ErrorDetail error;

    // === MÉTODOS FACTORY (para crear respuestas fácilmente) ===

    /**
     * Crea una respuesta EXITOSA con datos
     *
     * @param data Los datos a devolver
     * @param trackingId ID de rastreo del request
     * @return BaseResponse exitosa con los datos
     */
    public static <T> BaseResponse<T> success(T data, String trackingId) {
        return BaseResponse.<T>builder()
                .trackingId(trackingId)
                .success(true)
                .message("Success")
                .data(data)
                .timestamp(LocalDateTime.now())
                .error(null)  // No hay error
                .build();
    }

    /**
     * Crea una respuesta EXITOSA sin datos
     * Útil para operaciones como DELETE o UPDATE que no devuelven datos
     *
     * @param trackingId ID de rastreo del request
     * @return BaseResponse exitosa sin datos
     */
    public static <T> BaseResponse<T> success(String trackingId) {
        return BaseResponse.<T>builder()
                .trackingId(trackingId)
                .success(true)
                .message("Success")
                .data(null)  // Sin datos
                .timestamp(LocalDateTime.now())
                .error(null)
                .build();
    }

    /**
     * Crea una respuesta de ERROR simple
     *
     * @param message Mensaje de error
     * @param trackingId ID de rastreo del request
     * @return BaseResponse de error
     */
    public static <T> BaseResponse<T> error(String message, String trackingId) {
        return BaseResponse.<T>builder()
                .trackingId(trackingId)
                .success(false)  // Marcado como fallido
                .message(message)
                .data(null)  // No hay datos en errores
                .timestamp(LocalDateTime.now())
                .error(null)  // Error simple sin detalles
                .build();
    }

    /**
     * Crea una respuesta de ERROR con detalles adicionales
     *
     * @param message Mensaje de error principal
     * @param trackingId ID de rastreo del request
     * @param error Detalles adicionales del error
     * @return BaseResponse de error con detalles
     */
    public static <T> BaseResponse<T> error(String message, String trackingId, ErrorDetail error) {
        return BaseResponse.<T>builder()
                .trackingId(trackingId)
                .success(false)
                .message(message)
                .data(null)
                .error(error)  // Detalles adicionales
                .timestamp(LocalDateTime.now())
                .build();
    }

    // === CLASE INTERNA PARA DETALLES DE ERROR ===

    //Información adicional sobre errores

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ErrorDetail {

        /**
         * Código de error estandarizado
         * Ejem: "NOT_FOUND", "VALIDATION_ERROR", "ENCRYPTION_ERROR"
         */
        private String code;

        /**
         * Descripción detallada del error
         * Ejem: "No existe un cliente con el código único proporcionado"
         */
        private String description;

        /**
         * Campo específico que causó el error (si aplica)
         * Ejem: "codigoUnico",
         * null si el error no está relacionado con un campo específico
         */
        private String field;
    }
}