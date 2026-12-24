package com.vetcare.petmeds.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vetcare.petmeds.applicationPrimary.token.service.TokenService;
import com.vetcare.petmeds.applicationPrimary.user.repository.UserRepository;
import com.vetcare.petmeds.shared.ErrorDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;

@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public TokenAuthenticationFilter(TokenService tokenService, UserRepository userRepository, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        String requestPath = path.substring(contextPath.length());

        // Usar AntPathMatcher para verificar se a rota é pública
        org.springframework.util.AntPathMatcher pathMatcher = new org.springframework.util.AntPathMatcher();
        String[] routesNoProtected = {
                "/sessions",
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/v3/api-docs/**",
                "/v3/api-docs.yaml",
                "/swagger-resources/**",
                "/webjars/**",
                "/doc/**"
        };

        for (String route : routesNoProtected) {
            if (pathMatcher.match(route, requestPath)) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        String token = null;

        // Lê do cookie HttpOnly "token"
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        // Se não achou no cookie, tenta pelo header (para não quebrar o Postman)
        if (token == null) {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }
        }

        if (token == null || token.isBlank()) {
            ErrorDTO errorDTO = new ErrorDTO(
                    new Date(),
                    "Token ausente ou formato invalido",
                    "Houve um erro ao chamar esta rota, o token não foi informado ou encontra-se inválido"
            );

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            response.getWriter().write(objectMapper.writeValueAsString(errorDTO));
            return;
        }
        String userEmail = tokenService.validateToken(token);

        if (userEmail != null) {
            userRepository.findByEmail(userEmail).ifPresent(user -> {
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            });
        }
 else {
            ErrorDTO errorDTO = new ErrorDTO(
                    new Date(),
                    "Token ausente ou formato inválido",
                    "Houve um erro ao chamar esta rota, o token não foi informado ou encontra-se inválido"
            );


            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            response.getWriter().write(objectMapper.writeValueAsString(errorDTO));
            return;
        }

        filterChain.doFilter(request, response);
    }
}