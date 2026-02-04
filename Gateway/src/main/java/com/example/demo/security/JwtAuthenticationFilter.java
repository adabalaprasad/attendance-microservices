package com.example.demo.security;

import java.nio.charset.StandardCharsets;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.google.common.net.HttpHeaders;

import io.jsonwebtoken.ExpiredJwtException;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter
{

	 @Override
	 public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain) 
	 {

	        String path = exchange.getRequest().getURI().getPath();

	        // 1️⃣ Allow register & login
	        if (path.contains("/login") || path.contains("/register")) 
	        {
	            return chain.filter(exchange);
	        }

	        // 2️⃣ Get Authorization header
	        
	        String authHeader = exchange.getRequest()
	                                    .getHeaders()
	                                    .getFirst(HttpHeaders.AUTHORIZATION);

	        if (authHeader == null || !authHeader.startsWith("Bearer ")) 
	        {
	            return unauthorized(exchange, "Missing Authorization header");
	        }

	        String token = authHeader.substring(7);

	        try 
	        {
	            // 3️⃣ Validate token
	            String email = JwtUtil.extractEmail(token);

	            // (Optional) pass email to service
	            exchange.getRequest().mutate()
	                    .header("X-User-Email", email)
	                    .build();

	        } 
	        catch (ExpiredJwtException e) 
	        {
	            return unauthorized(exchange, "JWT token expired");
	        }
	        catch (Exception e) 
	        {
	            return unauthorized(exchange, "Invalid JWT token");
	        }

	        return chain.filter(exchange);
	    }

	    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) 
	    {
	        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
	        byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
	        return exchange.getResponse().writeWith(
	                Mono.just(exchange.getResponse()
	                        .bufferFactory().wrap(bytes)));
	    }
}
