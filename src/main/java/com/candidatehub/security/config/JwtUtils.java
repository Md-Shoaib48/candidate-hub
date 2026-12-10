package com.candidatehub.security.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

	private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

	private final SecretKey key;
	private final long expirationMs;

	public JwtUtils(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expirationMs) {

		byte[] keyBytes = Decoders.BASE64.decode(secret);

		if (keyBytes.length < 32) {
			throw new IllegalStateException("jwt.secret must decode to at least 32 bytes (256 bits)");
		}
		this.key = Keys.hmacShaKeyFor(keyBytes);
		this.expirationMs = expirationMs;
	}

	public String generateToken(UserDetails userDetails) {

		String role = userDetails.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority)
				.orElseThrow(() -> new IllegalStateException("User has no authority"));

		Date now = new Date();
		return Jwts.builder().subject(userDetails.getUsername()).claim("role", role).issuedAt(now)
				.expiration(new Date(now.getTime() + expirationMs)).signWith(key, Jwts.SIG.HS256).compact();
	}

	public boolean validateToken(String token, UserDetails userDetails) {
		try {
			return getClaims(token).getSubject().equals(userDetails.getUsername());
		} catch (JwtException | IllegalArgumentException e) {
			logger.warn("Rejected JWT: {}", e.getClass().getSimpleName());
			return false;
		}
	}

	public String extractUsername(String token) {
		return getClaims(token).getSubject();
	}

	public GrantedAuthority extractAuthority(String token) {
		String role = getClaims(token).get("role", String.class);
		if (role == null || role.isBlank()) {
			throw new JwtException("Token has no role claim");
		}
		return new SimpleGrantedAuthority(role);
	}

	private Claims getClaims(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}

}
