package cp.campus.gdairlines.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.ignoringRequestMatchers(request ->
                        request.getMethod().equals("POST")
                        && request.getServletPath().equals("/api/reservas")
                        && SecurityContextHolder.getContext().getAuthentication() == null))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/reservas/mias").authenticated()
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/app.js", "/cuentas.js",
                                "/styles.css", "/api/vuelos", "/api/reservas/*", "/api/cuenta",
                                "/api/cuenta/csrf", "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reservas", "/api/cuenta/registro").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().denyAll())
                .formLogin(login -> login.loginProcessingUrl("/api/cuenta/entrar")
                        .usernameParameter("correo")
                        .successHandler((req, res, authentication) -> res.setStatus(204))
                        .failureHandler((req, res, error) -> res.setStatus(401))
                        .permitAll())
                .logout(logout -> logout.logoutUrl("/api/cuenta/salir")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }
}
