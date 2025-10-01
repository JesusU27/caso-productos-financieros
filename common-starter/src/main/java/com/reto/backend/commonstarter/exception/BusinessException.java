package com.reto.backend.commonstarter.exception;

import lombok.Getter;

/**
 * Excepción PERSONALIZADA para errores de negocio del sistema
 *
 * PROPÓSITO:
 * - Distinguir errores de negocio de errores técnicos/sistema
 * - Proporcionar códigos de error estandarizados
 * - Facilitar el manejo específico de errores en GlobalExceptionHandler
 * - Incluir información adicional como el campo que causó el error
 *
 * DIFERENCIA CON RuntimeException:
 * - RuntimeException: errores técnicos (NullPointer, etc.)
 * - BusinessException: errores de lógica de negocio (cliente no encontrado, etc.)
 *
 * EJEMPLOS DE USO:
 * - Cliente no encontrado
 * - Código único inválido
 * - Error de encriptación
 * - Validación de datos falló
 */
@Getter  // Lombok genera getters automáticamente
public class BusinessException extends RuntimeException {

    /**
     * Código de error estandarizado
     * Permite al frontend/cliente identificar el tipo específico de error
     *
     * CÓDIGOS COMUNES:
     * - "NOT_FOUND": Recurso no encontrado
     * - "VALIDATION_ERROR": Error de validación de datos
     * - "ENCRYPTION_ERROR": Error en encriptación/desencriptación
     * - "AUTHENTICATION_ERROR": Error de autenticación
     * - "SERVICE_UNAVAILABLE": Servicio no disponible
     */
    private final String errorCode;

    /**
     * Campo específico que causó el error (opcional)
     * Útil para errores de validación donde necesitas señalar qué campo falló
     *
     * EJEMPLOS:
     * - "codigoUnico" si el código único es inválido
     * - "numeroDocumento" si el documento no es válido
     * - null si el error no está asociado a un campo específico
     */
    private final String field;

    // === CONSTRUCTORES BÁSICOS ===

    /**
     * Constructor simple con solo mensaje
     * Usa código de error genérico "BUSINESS_ERROR"
     *
     * @param message Mensaje descriptivo del error
     */
    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
        this.field = null;
    }

    /**
     * Constructor con mensaje y código de error
     *
     * @param message Mensaje descriptivo del error
     * @param errorCode Código de error específico
     */
    public BusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.field = null;
    }

    /**
     * Constructor completo con mensaje, código y campo
     *
     * @param message Mensaje descriptivo del error
     * @param errorCode Código de error específico
     * @param field Campo que causó el error
     */
    public BusinessException(String message, String errorCode, String field) {
        super(message);
        this.errorCode = errorCode;
        this.field = field;
    }

    /**
     * Constructor con mensaje y causa (excepción original)
     *
     * @param message Mensaje descriptivo del error
     * @param cause Excepción que causó este error
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "BUSINESS_ERROR";
        this.field = null;
    }

    /**
     * Constructor completo con mensaje, código y causa
     *
     * @param message Mensaje descriptivo del error
     * @param errorCode Código de error específico
     * @param cause Excepción que causó este error
     */
    public BusinessException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.field = null;
    }

    // === MÉTODOS FACTORY (para crear excepciones comunes fácilmente) ===

    /**
     * Crea una excepción de "recurso no encontrado"
     *
     * USO:
     * throw BusinessException.notFound("Cliente", "CLI001");
     *
     * RESULTADO:
     * - message: "Cliente not found with identifier: CLI001"
     * - errorCode: "NOT_FOUND"
     *
     * @param entity Tipo de entidad (Cliente, Producto, etc.)
     * @param identifier Identificador que no se encontró
     * @return BusinessException configurada
     */
    public static BusinessException notFound(String entity, String identifier) {
        return new BusinessException(
                String.format("%s not found with identifier: %s", entity, identifier),
                "NOT_FOUND"
        );
    }

    /**
     * Crea una excepción de error de validación
     *
     * USO:
     * throw BusinessException.validationError("El código único es requerido", "codigoUnico");
     *
     * @param message Mensaje específico de validación
     * @param field Campo que falló la validación
     * @return BusinessException configurada
     */
    public static BusinessException validationError(String message, String field) {
        return new BusinessException(message, "VALIDATION_ERROR", field);
    }

    /**
     * Crea una excepción de error de encriptación
     *
     * USO:
     * throw BusinessException.encryptionError("No se pudo desencriptar el código único");
     *
     * @param message Mensaje del error de encriptación
     * @return BusinessException configurada
     */
    public static BusinessException encryptionError(String message) {
        return new BusinessException(message, "ENCRYPTION_ERROR");
    }

    /**
     * Crea una excepción de error de autenticación
     *
     * USO:
     * throw BusinessException.authenticationError("Token JWT inválido");
     *
     * @param message Mensaje del error de autenticación
     * @return BusinessException configurada
     */
    public static BusinessException authenticationError(String message) {
        return new BusinessException(message, "AUTHENTICATION_ERROR");
    }

    /**
     * Crea una excepción de servicio no disponible
     *
     * USO:
     * throw BusinessException.serviceUnavailable("client-service");
     *
     * @param serviceName Nombre del servicio no disponible
     * @return BusinessException configurada
     */
    public static BusinessException serviceUnavailable(String serviceName) {
        return new BusinessException(
                String.format("Service %s is currently unavailable", serviceName),
                "SERVICE_UNAVAILABLE"
        );
    }

    /**
     * Crea una excepción de datos inválidos
     *
     *
     * @param message Mensaje específico sobre los datos inválidos
     * @param field Campo con datos inválidos
     * @return BusinessException configurada
     */
    public static BusinessException invalidData(String message, String field) {
        return new BusinessException(message, "INVALID_DATA", field);
    }

    /**
     * Crea una excepción de acceso denegado
     *
     * @param message Mensaje del error de acceso
     * @return BusinessException configurada
     */
    public static BusinessException accessDenied(String message) {
        return new BusinessException(message, "ACCESS_DENIED");
    }

    /**
     * Crea una excepción de recurso ya existente
     *
     * @param entity Tipo de entidad que ya existe
     * @param identifier Identificador que ya existe
     * @return BusinessException configurada
     */
    public static BusinessException alreadyExists(String entity, String identifier) {
        return new BusinessException(
                String.format("%s already exists with identifier: %s", entity, identifier),
                "ALREADY_EXISTS"
        );
    }

    // === MÉTODOS DE UTILIDAD ===

    /**
     * Verifica si esta excepción es de un tipo específico
     *
     *
     * @param expectedErrorCode Código a verificar
     * @return true si coincide el código de error
     */
    public boolean isErrorCode(String expectedErrorCode) {
        return this.errorCode != null && this.errorCode.equals(expectedErrorCode);
    }

    /**
     * Obtiene información completa del error como string
     * @return String con toda la información del error
     */
    public String getFullErrorInfo() {
        StringBuilder info = new StringBuilder();
        info.append("BusinessException{");
        info.append("errorCode='").append(errorCode).append('\'');
        info.append(", message='").append(getMessage()).append('\'');
        if (field != null) {
            info.append(", field='").append(field).append('\'');
        }
        info.append('}');
        return info.toString();
    }
}