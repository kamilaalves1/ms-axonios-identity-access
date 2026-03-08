package ai.axonios.identity.security;

import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.domain.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private final JwtProperties jwtProperties;

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(jwtProperties.getAccessTokenValidity());
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("displayName", user.getDisplayName())
                .claim("avatarUrl", user.getAvatarUrl())
                .claim("tenantId", user.getTenant().getId().toString())
                .claim("role", user.getRole().name())
                .claim("type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(jwtProperties.getRefreshTokenValidity());
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("tenantId", user.getTenant().getId().toString())
                .claim("type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSigningKey())
                .compact();
    }

    public JwtClaims parseAccessToken(String token) {
        Claims claims = parseToken(token);
        if (!"access".equals(claims.get("type", String.class))) {
            throw new JwtException("Invalid token type");
        }
        return JwtClaims.builder()
                .userId(UUID.fromString(claims.getSubject()))
                .email(claims.get("email", String.class))
                .displayName(claims.get("displayName", String.class))
                .avatarUrl(claims.get("avatarUrl", String.class))
                .tenantId(UUID.fromString(claims.get("tenantId", String.class)))
                .role(AppRole.valueOf(claims.get("role", String.class)))
                .build();
    }

    public JwtClaims parseRefreshToken(String token) {
        Claims claims = parseToken(token);
        if (!"refresh".equals(claims.get("type", String.class))) {
            throw new JwtException("Invalid token type");
        }
        return JwtClaims.builder()
                .userId(UUID.fromString(claims.getSubject()))
                .tenantId(UUID.fromString(claims.get("tenantId", String.class)))
                .build();
    }

    public long getAccessTokenValiditySeconds() {
        return jwtProperties.getAccessTokenValidity();
    }

    public long getRefreshTokenValiditySeconds() {
        return jwtProperties.getRefreshTokenValidity();
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 256 bits");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @lombok.Data
    @lombok.Builder
    public static class JwtClaims {
        private UUID userId;
        private String email;
        private String displayName;
        private String avatarUrl;
        private UUID tenantId;
        private AppRole role;
    }
}
