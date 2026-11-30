package com.financaslite.security;

import com.financaslite.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;

    public JwtService(
        @Value("${app.jwt.secret}") String secret,
        @Value("${app.jwt.expiration-ms:86400000}") long expirationMs
    ) {
        try {
            this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        } catch (RuntimeException ex) {
            throw new IllegalStateException("JWT_SECRET deve ser uma chave Base64 válida com pelo menos 32 bytes.", ex);
        }
        this.expirationMs = expirationMs;
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
            .subject(usuario.getId().toString())
            .claim("email", usuario.getEmail())
            .issuedAt(Date.from(agora))
            .expiration(Date.from(agora.plusMillis(expirationMs)))
            .signWith(key)
            .compact();
    }

    public Integer extrairUsuarioId(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).getPayload();
        return Integer.valueOf(claims.getSubject());
    }
}