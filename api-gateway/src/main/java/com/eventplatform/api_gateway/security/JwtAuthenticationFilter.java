package com.eventplatform.api_gateway.security;


import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // 1) On laisse passer certaines routes sans JWT
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        // 2) On récupère le header Authorization
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return this.unauthorized(exchange, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        // 3) Validation du token
        if (!jwtUtil.isTokenValid(token)) {
            return this.unauthorized(exchange, "Invalid or expired token");
        }

        String username = jwtUtil.extractUsername(token);

        // 4) Optionnel : propager l'email user au backend
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Email", username)
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private boolean isPublicPath(String path) {
        // Auth User-Service
        if (path.startsWith("/user-service/auth")) return true;

        // Actuator / Eureka (à adapter selon ton besoin)
        if (path.startsWith("/actuator")) return true;
        if (path.startsWith("/eureka")) return true;

        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // tu peux écrire un body JSON si tu veux
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        // Priorité élevée (filtre avant les autres)
        return -1;
    }
}
