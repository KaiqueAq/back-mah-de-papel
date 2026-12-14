package senai.mah.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtService {
	private final SecretKey key;
	private final long expirationMinutes;

	public JwtService(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
		byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
		if (secretBytes.length < 32) throw new IllegalArgumentException("JWT_SECRET precisa ter pelo menos 32 bytes");
		this.key = Keys.hmacShaKeyFor(secretBytes);
		this.expirationMinutes = expirationMinutes;
	}

	public IssuedToken emitir(String username, String role) {
		Instant agora = Instant.now();
		Instant expiracao = agora.plus(expirationMinutes, ChronoUnit.MINUTES);
		String token = Jwts.builder().subject(username).claim("role", role).issuedAt(java.util.Date.from(agora))
			.expiration(java.util.Date.from(expiracao)).signWith(key).compact();
		return new IssuedToken(token, expiracao);
	}

	public Claims validar(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}

	public record IssuedToken(String value, Instant expiresAt) {}
}
