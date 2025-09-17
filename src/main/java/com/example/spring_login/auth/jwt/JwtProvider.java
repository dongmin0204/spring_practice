package com.example.spring_login.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

	private final Key key;
	private final long accessTtlMs;
	private final long refreshTtlMs;

	public JwtProvider(
		@Value("${app.jwt.secret}") String base64Secret,
		@Value("${app.jwt.access-ttl-ms:900000}") long accessTtlMs,
		@Value("${app.jwt.refresh-ttl-ms:1209600000}") long refreshTtlMs
	) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
		this.accessTtlMs = accessTtlMs;
		this.refreshTtlMs = refreshTtlMs;
	}

	public String generateAccessToken(String subject) {
		return generate(subject, accessTtlMs);
	}

	public String generateRefreshToken(String subject) {
		return generate(subject, refreshTtlMs);
	}

	private String generate(String subject, long ttlMs) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + ttlMs);
		return Jwts.builder()
			.setSubject(subject)
			.setIssuedAt(now)
			.setExpiration(exp)
			.signWith(key, SignatureAlgorithm.HS256)
			.compact();
	}

	public Claims parse(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
	}
}


