package com.reto.backend.commonstarter.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)        // Solo se puede aplicar a métodos
@Retention(RetentionPolicy.RUNTIME) // Disponible en tiempo de ejecución (para AOP)
public @interface Trackable {


    String description() default "";


    boolean logArgs() default true;


    LogLevel level() default LogLevel.NORMAL;

    enum LogLevel {
        NORMAL,    // Logging INFO normal
        DETAILED,  // Logging DEBUG con más detalles
        CRITICAL   // Logging WARN para operaciones críticas
    }
}