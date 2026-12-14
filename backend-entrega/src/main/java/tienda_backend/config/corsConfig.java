package tienda_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * CORS dentro de Spring Security.
 *
 * Spring Security detecta automáticamente este bean (se llama corsConfigurationSource) cuando
 * securityConfig usa .cors(...). Como el filtro de CORS corre ANTES de la autenticación, las
 * respuestas de error (401 sin token o con token vencido, 403) también llevan las cabeceras
 * Access-Control-*. Con el CORS de Spring MVC (WebMvcConfigurer) esas respuestas salían sin
 * cabeceras y el navegador bloqueaba la renovación del token.
 *
 * Orígenes permitidos: propiedad cors.allowed-origin-patterns (separados por coma).
 * Por defecto solo http://localhost:* (desarrollo). En producción defínela con la URL del frontend.
 */
@Configuration
public class corsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.allowed-origin-patterns:http://localhost:*,http://127.0.0.1:*}")
            String origenes) {

        CorsConfiguration config = new CorsConfiguration();

        List<String> patrones = Arrays.stream(origenes.split(","))
            .map(String::trim)
            .filter(o -> !o.isEmpty())
            .toList();

        config.setAllowedOriginPatterns(patrones);
        config.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization", "WWW-Authenticate"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente =
            new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", config);

        return fuente;
    }
}
