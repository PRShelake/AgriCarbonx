package com.agricarbonx.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	private static final long EXPIRATION_MILLIS = 24L * 60 * 60 * 1000;

	private SecretKey signingKey() {
		byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
		if (keyBytes.length < 32) {
			throw new IllegalStateException("JWT_SECRET must contain at least 32 UTF-8 bytes.");
		}
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(UserDetails userDetails) {
		Date issuedAt = new Date();
		Date expiresAt = new Date(issuedAt.getTime() + EXPIRATION_MILLIS);
		return Jwts.builder().subject(userDetails.getUsername()).issuedAt(issuedAt).expiration(expiresAt)
				.signWith(signingKey()).compact();
	}

	public String extractUsername(String token) {
		return claims(token).getSubject();
	}

	private Claims claims(String token) {
		return Jwts.parser().verifyWith(signingKey()).build().parseSignedClaims(token).getPayload();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		try {
			Claims claims = claims(token);
			return claims.getSubject().equals(userDetails.getUsername()) && claims.getExpiration().after(new Date());
		} catch (RuntimeException ex) {
			return false;
		}
	}
}
