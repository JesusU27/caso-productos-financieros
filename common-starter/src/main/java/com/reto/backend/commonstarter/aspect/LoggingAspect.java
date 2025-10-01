package com.reto.backend.commonstarter.aspect;

import com.reto.backend.commonstarter.util.TrackingIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;


@Slf4j // Simple Logging Facade for Java
@Aspect     // Marca esta clase como un Aspecto AOP
@Component  // Para que Spring la detecte y configure automáticamente
public class LoggingAspect {

    @Pointcut("execution(* com.reto.backend.*.controller..*(..))")
    public void controllerMethods() {}

    /**
     * Pointcut para TODOS los métodos en paquetes de services
     */
    @Pointcut("execution(* com.reto.backend.*.service..*(..))")
    public void serviceMethods() {}

    /**
     * Pointcut para métodos anotados con @Trackable
     * (Esta anotación la crearemos en la siguiente clase)
     */
    @Pointcut("@annotation(com.reto.backend.commonstarter.annotation.Trackable)")
    public void trackableMethods() {}


    @Around("controllerMethods() || serviceMethods() || trackableMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        // Obtener información del método interceptado
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String fullMethodName = className + "." + methodName;

        // Marcar tiempo de inicio
        Instant startTime = Instant.now();

        try {
            // Ejecutar el método original
            Object result = joinPoint.proceed();

            // CASO 1: El método devuelve Mono<T> (operación reactiva única)
            if (result instanceof Mono<?> mono) {
                return handleMonoLogging(mono, fullMethodName, startTime, joinPoint.getArgs());
            }

            // CASO 2: El método devuelve Flux<T> (stream reactivo)
            else if (result instanceof Flux<?> flux) {
                return handleFluxLogging(flux, fullMethodName, startTime, joinPoint.getArgs());
            }

            // CASO 3: Método síncrono normal
            else {
                return handleSyncLogging(result, fullMethodName, startTime, joinPoint.getArgs());
            }

        } catch (Exception e) {
            // Si el método lanza excepción antes de devolver Mono/Flux
            handleSyncError(e, fullMethodName, startTime, joinPoint.getArgs());
            throw e;
        }
    }


    private Mono<?> handleMonoLogging(Mono<?> mono, String fullMethodName, Instant startTime, Object[] args) {
        return mono
                // CUANDO ALGUIEN SE SUSCRIBE al Mono (inicia la operación)
                .doOnSubscribe(subscription ->
                        TrackingIdUtil.getCurrentTrackingId()
                                .subscribe(trackingId ->
                                        TrackingIdUtil.logWithTrackingId(trackingId,
                                                "Starting execution: {} with args: {}",
                                                fullMethodName,
                                                sanitizeArgs(args)
                                        )
                                )
                )
                // CUANDO EL MONO COMPLETA EXITOSAMENTE
                .doOnSuccess(value -> {
                    Duration duration = Duration.between(startTime, Instant.now());
                    TrackingIdUtil.getCurrentTrackingId()
                            .subscribe(trackingId ->
                                    TrackingIdUtil.logWithTrackingId(trackingId,
                                            "Completed execution: {} in {} ms",
                                            fullMethodName,
                                            duration.toMillis()
                                    )
                            );
                })
                // CUANDO EL MONO TERMINA CON ERROR
                .doOnError(error -> {
                    Duration duration = Duration.between(startTime, Instant.now());
                    TrackingIdUtil.getCurrentTrackingId()
                            .subscribe(trackingId ->
                                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                                            "Error in execution: {} after {} ms: {}",
                                            error, fullMethodName, duration.toMillis(), error.getMessage()
                                    )
                            );
                });
    }


    private Flux<?> handleFluxLogging(Flux<?> flux, String fullMethodName, Instant startTime, Object[] args) {
        return flux

                .doOnSubscribe(subscription ->
                        TrackingIdUtil.getCurrentTrackingId()
                                .subscribe(trackingId ->
                                        TrackingIdUtil.logWithTrackingId(trackingId,
                                                "Starting flux execution: {} with args: {}",
                                                fullMethodName,
                                                sanitizeArgs(args)
                                        )
                                )
                )

                .doOnComplete(() -> {
                    Duration duration = Duration.between(startTime, Instant.now());
                    TrackingIdUtil.getCurrentTrackingId()
                            .subscribe(trackingId ->
                                    TrackingIdUtil.logWithTrackingId(trackingId,
                                            "Completed flux execution: {} in {} ms",
                                            fullMethodName,
                                            duration.toMillis()
                                    )
                            );
                })

                .doOnError(error -> {
                    Duration duration = Duration.between(startTime, Instant.now());
                    TrackingIdUtil.getCurrentTrackingId()
                            .subscribe(trackingId ->
                                    TrackingIdUtil.logErrorWithTrackingId(trackingId,
                                            "Error in flux execution: {} after {} ms: {}",
                                            error, fullMethodName, duration.toMillis(), error.getMessage()
                                    )
                            );
                });
    }

    private Object handleSyncLogging(Object result, String fullMethodName, Instant startTime, Object[] args) {
        Duration duration = Duration.between(startTime, Instant.now());

        // Para métodos síncronos, usamos log directo
        log.info("Completed synchronous execution: {} with args: {} in {} ms",
                fullMethodName, sanitizeArgs(args), duration.toMillis());

        return result;
    }

    /**
     * Maneja errores en métodos síncronos
     */
    private void handleSyncError(Exception error, String fullMethodName, Instant startTime, Object[] args) {
        Duration duration = Duration.between(startTime, Instant.now());

        log.error("Error in synchronous execution: {} with args: {} after {} ms",
                fullMethodName, sanitizeArgs(args), duration.toMillis(), error);
    }

    private Object[] sanitizeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return new Object[]{"[no args]"};
        }

        return Arrays.stream(args)
                .map(arg -> {
                    if (arg == null) {
                        return "null";
                    }

                    String argStr = arg.toString();

                    // Ocultar datos sensibles (case-insensitive)
                    String lowerArgStr = argStr.toLowerCase();
                    if (lowerArgStr.contains("password") ||
                            lowerArgStr.contains("token") ||
                            lowerArgStr.contains("secret") ||
                            lowerArgStr.contains("key")) {
                        return "[HIDDEN]";
                    }

                    // Truncar argumentos muy largos para evitar logs gigantes
                    if (argStr.length() > 100) {
                        return argStr.substring(0, 97) + "...";
                    }

                    return argStr;
                })
                .toArray();
    }
}