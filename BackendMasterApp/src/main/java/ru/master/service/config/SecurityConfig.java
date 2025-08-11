package ru.master.service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.Arrays;
import java.util.List;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
// Убираем securedEnabled и включаем prePostEnabled для @PreAuthorize (если будете использовать)
@EnableMethodSecurity(prePostEnabled = true) 
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final SecurityProperties securityProperties;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> {
                    // Разрешить публичные эндпоинты
                    for (SecurityProperties.PublicEndpoint endpoint : securityProperties.getPublicEndpoints()) {
                        HttpMethod method = HttpMethod.valueOf(endpoint.getMethod().toUpperCase());
                        String path = endpoint.getPath();
                        auth.requestMatchers(method, path).permitAll();
                    }
                    
                    // Добавить правило для админских эндпоинтов - требуется роль ADMIN
                    // Используем AntPathRequestMatcher для корректного сопоставления
                    auth.requestMatchers(new AntPathRequestMatcher("/admin/**"))
                       .hasAuthority("ADMIN");  // Проверяет наличие authorities с "ROLE_ADMIN"
                    
                    // Все остальные запросы требуют аутентификации
                    auth.anyRequest().authenticated();
                })
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        // Конфигурация для WebSocket
        CorsConfiguration wsConfig = new CorsConfiguration();
        wsConfig.addAllowedOriginPattern("*");
        wsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS"));
        wsConfig.setAllowedHeaders(List.of("*"));
        wsConfig.setAllowCredentials(true);
        wsConfig.setMaxAge(3600L);
        source.registerCorsConfiguration("/ws/**", wsConfig);
 
        // Остальные — с ограничениями
        CorsConfiguration securedConfig = new CorsConfiguration();
        //securedConfig.setAllowedOrigins(securityProperties.getCorsAllowedOrigins());
        securedConfig.setAllowedOriginPatterns(List.of("*")); // для тестирования вместо setAllowedOrigins
        securedConfig.setAllowedMethods(List.of("*"));
        securedConfig.setAllowCredentials(true);
        securedConfig.setAllowedHeaders(List.of("*"));
        securedConfig.setExposedHeaders(List.of("Content-Disposition", "Authorization"));
        securedConfig.setMaxAge(3600L);
        source.registerCorsConfiguration("/**", securedConfig);

        return source;
    }
}