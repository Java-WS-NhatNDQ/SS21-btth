package com.re.btth.security;

import com.re.btth.entity.RevokedToken;
import com.re.btth.enums.TokenType;
import com.re.btth.repository.RevokedTokenRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;
    private final RevokedTokenRepository revokedTokenRepository;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration,
            RevokedTokenRepository revokedTokenRepository) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(
                java.util.Base64.getEncoder().encodeToString(secret.getBytes())));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
        this.revokedTokenRepository = revokedTokenRepository;
    }

    public String generateAccessToken(Long userId, String username, String role) {
        String jti = UUID.randomUUID().toString();
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenExpiration);

        String token = Jwts.builder()
                .id(jti)
                .subject(userId.toString())
                .claim("username", username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();

        log.info("Access token generated for user: {} (jti: {})", username, jti);
        return token;
    }

    public String generateRefreshToken(Long userId, String username, String role) {
        String jti = UUID.randomUUID().toString();
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenExpiration);

        String token = Jwts.builder()
                .id(jti)
                .subject(userId.toString())
                .claim("username", username)
                .claim("role", role)
                .claim("token_type", TokenType.REFRESH.name())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();

        log.info("Refresh token generated for user: {} (jti: {})", username, jti);
        return token;
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            String jti = claims.getId();
            if (revokedTokenRepository.existsByJti(jti)) {
                log.warn("Token has been revoked (jti: {})", jti);
                return false;
            }
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token expired: {}", e.getMessage());
            throw e;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Invalid token: {}", e.getMessage());
            return false;
        }
    }

    public void revokeToken(String token) {
        try {
            Claims claims = parseToken(token);
            String jti = claims.getId();
            Date expiration = claims.getExpiration();
            String tokenTypeStr = claims.get("token_type", String.class);
            TokenType tokenType = tokenTypeStr != null ? TokenType.valueOf(tokenTypeStr) : TokenType.ACCESS;

            if (!revokedTokenRepository.existsByJti(jti)) {
                RevokedToken revokedToken = RevokedToken.builder()
                        .jti(jti)
                        .tokenType(tokenType)
                        .revokedAt(LocalDateTime.now())
                        .expiresAt(new java.sql.Timestamp(expiration.getTime()).toLocalDateTime())
                        .build();
                revokedTokenRepository.save(revokedToken);
                log.info("Token revoked successfully (jti: {}, type: {})", jti, tokenType);
            }
        } catch (Exception e) {
            log.error("Failed to revoke token: {}", e.getMessage());
        }
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    public String getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }
}
