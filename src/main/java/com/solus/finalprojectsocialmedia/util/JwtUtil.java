package com.solus.finalprojectsocialmedia.util;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.request.TokenPairDto;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.model.RefreshToken;
import com.solus.finalprojectsocialmedia.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@RequiredArgsConstructor
@Component
public class JwtUtil {
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.secret}")
    private String SECRET_KEY;

    private static final long JWT_TOKEN_VALIDITY = 1000 * 60 * 60 * 10; // 10 saat
    private static final long JWT_REFLESH_VALIDITY = 5;


    public String generateToken(MyUserDetails myUserDetails) {
        Map<String, Object> claims = new HashMap<>();

        claims.put("roles", myUserDetails.getAuthorities());
        claims.put("userId", myUserDetails.getUserId());

        return createToken(claims, myUserDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private RefreshToken createRefreshToken(String username) {
        refreshTokenRepository.markAllUsedByUsername(username);


        String refleshTokenValue = UUID.randomUUID() + "_" + System.currentTimeMillis();
        LocalDateTime expiryTime = LocalDateTime.now().plusDays(JWT_REFLESH_VALIDITY);
        RefreshToken refreshToken = RefreshToken.builder()
                .token(refleshTokenValue)
                .username(username)
                .expiryDate(expiryTime)
                .createAt(LocalDateTime.now())
                .build();

        refreshTokenRepository.save(refreshToken);
        return refreshToken;

    }

    public TokenPairDto generatePairToken(MyUserDetails myUserDetails) {
        String token = generateToken(myUserDetails);
        RefreshToken refreshToken = createRefreshToken(myUserDetails.getUsername());

        TokenPairDto tokenPairDto = TokenPairDto.builder()
                .refreshToken(refreshToken.getToken())
                .jwtToken(token)
                .build();

        return tokenPairDto;
    }

    public String refreshAccessToken(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue).orElseThrow(() -> new NotFoundException("reflesh token tapilmadi"));
        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new JwtException("refresh tokenin muddeti dolub");
        }
        if (refreshToken.isUsed()) {
            throw new JwtException("refresh token istifade edilib");
        }

        refreshToken.setUsed(true);
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getUsername();

    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Long extractUserId(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        Long userId = claims.get("userId", Long.class);
        return userId;
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, MyUserDetails myUserDetails) {
        final String username = extractUsername(token);

        return (username.equals(myUserDetails.getUsername()) && !isTokenExpired(token));
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean isTokenExpiredIgnoreException(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getExpiration().before(new Date());
        } catch (JwtException e) {
            return true;
        }
    }

    public void deleteRefleshTokenByUser(String username) {
        refreshTokenRepository.deleteAllByUsername(username);
    }
}