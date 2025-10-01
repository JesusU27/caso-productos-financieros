package com.reto.backend.commonstarter.util;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.util.UUID;

/**
 * Utilidad para manejar TRACKING IDs a través de toda la aplicación
 *
 * PROPÓSITO (del PDF):
 * "Debe existir un identificador para realizar el tracking desde el BFF hasta el último microservicio"
 *
 * CÓMO FUNCIONA:
 * 1. El BFF genera un tracking ID único para cada request
 * 2. Este ID se propaga a través de TODOS los microservicios
 * 3. Se usa el contexto reactivo de WebFlux para mantener el ID
 * 4. Cada log y respuesta incluye este ID
 *
 * EJEMPLO DE FLUJO:
 * Request → BFF (genera TRK-ABC123)
 *         → Client Service (usa TRK-ABC123)
 *         → Financial Service (usa TRK-ABC123)
 *         ← Response (incluye TRK-ABC123)
 */
@Slf4j
public class TrackingIdUtil {

    // === CONSTANTES ===

    /**
     * Clave para almacenar el tracking ID en el contexto reactivo
     * El contexto reactivo es como un "hilo local" pero para programación reactiva
     */
    public static final String TRACKING_ID_KEY = "trackingId";

    /**
     * Nombre del header HTTP para propagar el tracking ID entre servicios
     * Los microservicios se enviarán este header entre ellos
     */
    private static final String TRACKING_ID_HEADER = "X-Tracking-ID";

    /**
     * Prefijo para los tracking IDs generados
     * Formato final: "TRK-A1B2C3D4E5F6"
     */
    private static final String TRACKING_PREFIX = "TRK-";

    // === GENERACIÓN DE TRACKING ID ===

    /**
     * Genera un nuevo tracking ID único
     *
     * FORMATO: TRK-XXXXXXXXXXXX (12 caracteres hexadecimales en mayúscula)
     * EJEMPLO: TRK-A1B2C3D4E5F6
     *
     * @return Tracking ID único
     */
    public static String generateTrackingId() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String shortId = uuid.substring(0, 12).toUpperCase();
        String trackingId = TRACKING_PREFIX + shortId;

        log.debug("Generated new tracking ID: {}", trackingId);
        return trackingId;
    }

    // === MANEJO CON CONTEXTO REACTIVO ===

    /**
     * Obtiene el tracking ID actual del contexto reactivo
     * Si no existe, genera uno nuevo
     *
     * USO TÍPICO:
     * TrackingIdUtil.getCurrentTrackingId()
     *   .flatMap(trackingId -> {
     *       // Usar el tracking ID aquí
     *       return someReactiveOperation();
     *   });
     *
     * @return Mono que emite el tracking ID actual
     */
    public static Mono<String> getCurrentTrackingId() {
        return Mono.deferContextual(contextView -> {
            // Intenta obtener el ID del contexto, si no existe, genera uno nuevo
            String trackingId = contextView.getOrDefault(TRACKING_ID_KEY, generateTrackingId());
            return Mono.just(trackingId);
        });
    }

    /**
     * Establece un tracking ID en el contexto reactivo
     *
     * @param context Contexto reactivo actual
     * @param trackingId ID a establecer
     * @return Nuevo contexto con el tracking ID
     */
    public static Context withTrackingId(Context context, String trackingId) {
        return context.put(TRACKING_ID_KEY, trackingId);
    }

    /**
     * Crea un contexto reactivo con un nuevo tracking ID
     *
     * @return Contexto con tracking ID generado
     */
    public static Context withNewTrackingId() {
        return Context.of(TRACKING_ID_KEY, generateTrackingId());
    }

    // === MÉTODOS DE CONVENIENCIA ===

    /**
     * Ejecuta una operación reactiva con un tracking ID específico
     *
     * USO:
     * TrackingIdUtil.withTrackingId(someMonoOperation(), "TRK-123")
     *   .subscribe();
     *
     * @param mono Operación reactiva a ejecutar
     * @param trackingId ID a usar
     * @return Mono con el tracking ID en el contexto
     */
    public static <T> Mono<T> withTrackingId(Mono<T> mono, String trackingId) {
        return mono.contextWrite(context -> withTrackingId(context, trackingId));
    }

    /**
     * Ejecuta una operación reactiva con un NUEVO tracking ID generado
     *
     * @param mono Operación reactiva a ejecutar
     * @return Mono con un nuevo tracking ID en el contexto
     */
    public static <T> Mono<T> withNewTrackingId(Mono<T> mono) {
        return mono.contextWrite(withNewTrackingId());
    }

    // === LOGGING CON TRACKING ID ===

    /**
     * Log INFO con tracking ID incluido
     *
     * FORMATO DEL LOG: [TRK-ABC123] Su mensaje aquí
     *
     * @param trackingId ID de rastreo
     * @param message Mensaje a loggear (puede incluir {} para parámetros)
     * @param args Argumentos para el mensaje
     */
    public static void logWithTrackingId(String trackingId, String message, Object... args) {
        // Agregar el tracking ID al inicio del mensaje
        String messageWithTracking = "[{}] " + message;

        // Crear array con tracking ID + argumentos originales
        Object[] allArgs = new Object[args.length + 1];
        allArgs[0] = trackingId;
        System.arraycopy(args, 0, allArgs, 1, args.length);

        log.info(messageWithTracking, allArgs);
    }

    public static void logErrorWithTrackingId(String trackingId, String message, Object... args) {
        String messageWithTracking = "[{}] " + message;

        Object[] allArgs = new Object[args.length + 1];
        allArgs[0] = trackingId;
        System.arraycopy(args, 0, allArgs, 1, args.length);

        log.error(messageWithTracking, allArgs);
    }
    /**
     * Log ERROR con tracking ID incluido
     *
     * @param trackingId ID de rastreo
     * @param message Mensaje de error
     * @param throwable Excepción ocurrida
     */
    public static void logErrorWithTrackingId(String trackingId, String message, Throwable throwable) {
        String messageWithTracking = "[{}] " + message;
        log.error(messageWithTracking, trackingId, throwable);
    }

    // === GETTERS PARA CONSTANTES ===

    /**
     * Obtiene el nombre del header HTTP para tracking ID
     *
     * @return Nombre del header ("X-Tracking-ID")
     */
    public static String getTrackingIdHeader() {
        return TRACKING_ID_HEADER;
    }

    /**
     * Obtiene la clave del contexto reactivo
     *
     * @return Clave del contexto ("trackingId")
     */
    public static String getTrackingIdKey() {
        return TRACKING_ID_KEY;
    }

    // === VALIDACIONES ===

    /**
     * Valida si un string tiene formato de tracking ID válido
     *
     * @param trackingId String a validar
     * @return true si tiene formato válido (TRK-XXXXXXXXXXXX)
     */
    public static boolean isValidTrackingId(String trackingId) {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            return false;
        }

        // Debe empezar con "TRK-" y tener exactamente 16 caracteres
        return trackingId.matches("^TRK-[A-F0-9]{12}$");
    }
}