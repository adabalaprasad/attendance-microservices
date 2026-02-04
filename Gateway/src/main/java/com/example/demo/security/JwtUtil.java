package com.example.demo.security;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtUtil 
{
	private static final String SECRET_KEY = "mysecretkeymysecretkeymysecretkeymysecretkey";

	    private static SecretKey getSignKey() 
	    {
	        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
	    }

	    public static String extractEmail(String token) 
	    {
	        return Jwts.parser()
	                .verifyWith(getSignKey())
	                .build()
	                .parseSignedClaims(token)
	                .getPayload()
	                .getSubject();
	    }
}
