package com.vetcare.petmeds.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    String[] routesNoProtected = {
            "/sessions",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/v3/api-docs.yaml",
            "/swagger-resources/**",
            "/webjars/**",
            "/swagger-ui/index.html",
            "/doc/**"
    };

    public SecurityConfig(TokenAuthenticationFilter tokenAuthenticationFilter, CustomAccessDeniedHandler accessDeniedHandler) {
        this.tokenAuthenticationFilter = tokenAuthenticationFilter;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .exceptionHandling(exception -> exception
                    .accessDeniedHandler(accessDeniedHandler)
            )
            .authorizeHttpRequests(authorize -> authorize
                // Para permitir as rotas publicas
                .requestMatchers(routesNoProtected).permitAll()

                    // Regras para as rotas de Usuario
                    .requestMatchers(HttpMethod.POST,"/users/**").hasRole("ADMIN") // Somente os ADM podem cadastrar novos usuarios
                    .requestMatchers(HttpMethod.PUT,"/users/**").hasRole("ADMIN") // Somente os ADM podem cadastrar novos usuarios
                    .requestMatchers(HttpMethod.DELETE,"/users/**").hasRole("ADMIN") // Somente os ADM podem cadastrar novos usuarios

                    // Regras de Acesso as Vacinas
                    .requestMatchers(HttpMethod.DELETE,"/vaccines/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.POST,"/vaccines/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.PUT,"/vaccines/**").hasAnyRole("ADMIN", "MED")

                    // Regras de Acesso as Aplicações de Vacinas
                    .requestMatchers(HttpMethod.POST,"/vaccination-records/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.PUT,"/vaccination-records/**").hasAnyRole("ADMIN", "MED")

                    // Regras de Acesso as Imagens
                    .requestMatchers(HttpMethod.POST, "/images/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.DELETE, "/images/**").hasAnyRole("ADMIN", "MED")

                    // Regras de Acesso aos Animais
                    .requestMatchers(HttpMethod.DELETE,"/animals/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.POST,"/animals/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.PUT,"/animals/**").hasAnyRole("ADMIN", "MED")

                    // Regras de Acesso aos CheckUps
                    .requestMatchers(HttpMethod.DELETE,"/initial-check-ups/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.POST,"/initial-check-ups/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.PUT,"/initial-check-ups/**").hasAnyRole("ADMIN", "MED")

                    // Regras de Acesso aos Medicamentos
                    .requestMatchers(HttpMethod.DELETE,"/medicines/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.POST,"/medicines/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.PUT,"/medicines/**").hasAnyRole("ADMIN", "MED")

                    // Regras de Acesso aos Histórico
                    .requestMatchers(HttpMethod.DELETE,"/histories/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.POST,"/histories/**").hasAnyRole("ADMIN", "MED")
                    .requestMatchers(HttpMethod.PUT,"/histories/**").hasAnyRole("ADMIN", "MED")

                // Qualquer outra rota exige autenticação
                .anyRequest().authenticated()
            )
            .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
