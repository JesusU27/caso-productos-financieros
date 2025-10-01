package com.reto.backend.clientservice.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Configuración web para el microservicio Client Service
 *
 * Configura CORS, WebClient para comunicación con otros microservicios,
 * y otras configuraciones web necesarias para el proyecto.
 */
@Configuration
public class WebConfig implements WebFluxConfigurer {

    /**
     * Configuración de CORS para permitir comunicación con el BFF
     * y otros microservicios
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods(
                        HttpMethod.GET.name(),
                        HttpMethod.POST.name(),
                        HttpMethod.PUT.name(),
                        HttpMethod.DELETE.name(),
                        HttpMethod.OPTIONS.name()
                )
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList(
                HttpHeaders.AUTHORIZATION,
                HttpHeaders.CONTENT_TYPE,
                HttpHeaders.ACCEPT,
                "X-Tracking-ID",
                "X-Request-ID"
        ));
        configuration.setExposedHeaders(Arrays.asList("X-Tracking-ID", "X-Request-ID"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(Duration.ofHours(1));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return new CorsWebFilter(source);
    }

    /**
     * WebClient para comunicación reactiva con otros microservicios
     * Configurado con timeouts y headers por defecto
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json")
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(1024 * 1024)); // 1MB buffer
    }

    /**
     * WebClient específico para comunicación interna entre microservicios
     */
    @Bean
    public WebClient internalWebClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder
                .build();
    }
}