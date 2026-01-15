package com.tradehub.marketplace.security;

import com.tradehub.marketplace.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:900000}") // 15 minutes default
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration:604800000}") // 7 days default
    private long jwtRefreshExpiration;

    @Value("${jwt.issuer:tradehub}")
    private String issuer;

    // Token blacklist for revoked tokens (in production, use Redis)
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    // Refresh token store (in production, use database)
    private final Map<String, RefreshTokenInfo> refreshTokenStore = new ConcurrentHashMap<>();

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public TokenPair generateTokenPair(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return generateTokenPair(userDetails);
    }

    public TokenPair generateTokenPair(UserDetails userDetails) {
        String accessToken = generateAccessToken(userDetails);
        String refreshToken = generateRefreshToken(userDetails.getUsername());

        return TokenPair.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiresIn(jwtExpiration)
                .refreshTokenExpiresIn(jwtRefreshExpiration)
                .tokenType("Bearer")
                .build();
    }

    public String generateAccessToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "access");
        claims.put("roles", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        if (userDetails instanceof User user) {
            claims.put("userId", user.getId());
            claims.put("companyId", user.getCompany() != null ? user.getCompany().getId() : null);
            claims.put("role", user.getRole().name());
        }

        String tokenId = UUID.randomUUID().toString();

        return Jwts.builder()
                .id(tokenId)
                .subject(userDetails.getUsername())
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiryDate)
                .claims(claims)
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtRefreshExpiration);

        String tokenId = UUID.randomUUID().toString();

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");

        String token = Jwts.builder()
                .id(tokenId)
                .subject(email)
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiryDate)
                .claims(claims)
                .signWith(getSigningKey())
                .compact();

        // Store refresh token info
        refreshTokenStore.put(tokenId, RefreshTokenInfo.builder()
                .email(email)
                .expiryDate(expiryDate)
                .createdAt(now)
                .build());

        return token;
    }

    public String getEmailFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims.getSubject();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims.get("userId", Long.class);
    }

    public Long getCompanyIdFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims.get("companyId", Long.class);
    }

    public String getRoleFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims.get("role", String.class);
    }

    public String getTokenIdFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims.getId();
    }

    public String getTokenType(String token) {
        Claims claims = parseClaims(token);
        return claims.get("type", String.class);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            // Check if token is blacklisted
            String tokenId = getTokenIdFromToken(token);
            if (blacklistedTokens.contains(tokenId)) {
                log.warn("Token is blacklisted: {}", tokenId);
                return false;
            }

            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token);

            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
        } catch (JwtException e) {
            log.warn("JWT validation error: {}", e.getMessage());
        }
        return false;
    }

    public boolean validateRefreshToken(String token) {
        try {
            if (!validateToken(token)) {
                return false;
            }

            String type = getTokenType(token);
            if (!"refresh".equals(type)) {
                log.warn("Token is not a refresh token");
                return false;
            }

            String tokenId = getTokenIdFromToken(token);
            RefreshTokenInfo info = refreshTokenStore.get(tokenId);
            if (info == null) {
                log.warn("Refresh token not found in store: {}", tokenId);
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("Refresh token validation error: {}", e.getMessage());
            return false;
        }
    }

    public void revokeToken(String token) {
        try {
            String tokenId = getTokenIdFromToken(token);
            blacklistedTokens.add(tokenId);

            String type = getTokenType(token);
            if ("refresh".equals(type)) {
                refreshTokenStore.remove(tokenId);
            }

            log.info("Token revoked: {}", tokenId);
        } catch (Exception e) {
            log.error("Error revoking token: {}", e.getMessage());
        }
    }

    public void revokeAllUserTokens(String email) {
        // Remove all refresh tokens for user
        refreshTokenStore.entrySet().removeIf(entry -> entry.getValue().getEmail().equals(email));
        log.info("All tokens revoked for user: {}", email);
    }

    public long getAccessTokenExpirationTime() {
        return jwtExpiration;
    }

    public long getRefreshTokenExpirationTime() {
        return jwtRefreshExpiration;
    }

    public Date getExpirationDate(String token) {
        Claims claims = parseClaims(token);
        return claims.getExpiration();
    }

    public long getExpirationTime() {
        return jwtExpiration;
    }

    public String generateToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return generateAccessToken(userDetails);
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(username)
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    // Cleanup expired tokens (should be called periodically)
    public void cleanupExpiredTokens() {
        Date now = new Date();
        refreshTokenStore.entrySet().removeIf(entry -> entry.getValue().getExpiryDate().before(now));
        log.info("Cleaned up expired refresh tokens");
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TokenPair {
        private String accessToken;
        private String refreshToken;
        private long accessTokenExpiresIn;
        private long refreshTokenExpiresIn;
        private String tokenType;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class RefreshTokenInfo {
        private String email;
        private Date expiryDate;
        private Date createdAt;
    }
}
