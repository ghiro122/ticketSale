package com.demo.ticketSale.security;

import com.demo.ticketSale.config.AppProperties;
import com.demo.ticketSale.entity.AppUser;
import com.demo.ticketSale.entity.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtService {

    private static final String ROLE_CLAIM = "role";
    private static final String THEATRE_CLAIM = "theatreId";

    private final SecretKey key;
    private final Duration expiration;

    public JwtService(AppProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.getJwtSecret().getBytes(StandardCharsets.UTF_8));
        this.expiration = Duration.ofMinutes(properties.getJwtExpirationMinutes());
    }

    // Emette un token HS256 con sub = id utente e i claim role e theatreId
    public JwtToken generateToken(AppUser user) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(expiration);
        Long theatreId = user.getTheatre() == null ? null : user.getTheatre().getId();
        String token = Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(ROLE_CLAIM, user.getRole().name())
                .claim(THEATRE_CLAIM, theatreId)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        return new JwtToken(token, expiresAt);
    }

    // Verifica firma e scadenza; lancia JwtException se il token non è valido
    public AuthenticatedUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        Number theatreId = claims.get(THEATRE_CLAIM, Number.class);
        return new AuthenticatedUser(
                Long.valueOf(claims.getSubject()),
                Role.valueOf(claims.get(ROLE_CLAIM, String.class)),
                theatreId == null ? null : theatreId.longValue());
    }
}
