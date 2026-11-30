package cp.campus.gdairlines.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${GD_CORS_ORIGENES:}") String origenes) {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(Arrays.stream(origenes.split(","))
                .map(String::strip).filter(origen -> !origen.isEmpty()).distinct().toList());
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuracion.setAllowedHeaders(List.of("Accept", "Content-Type", "X-CSRF-TOKEN"));
        configuracion.setExposedHeaders(List.of("Location"));
        configuracion.setAllowCredentials(true);
        configuracion.validateAllowCredentials();

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", configuracion);
        return fuente;
    }
}
