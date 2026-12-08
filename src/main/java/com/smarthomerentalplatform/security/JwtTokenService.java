package com.smarthomerentalplatform.security;

import com.smarthomerentalplatform.configuration.properties.JwtProperties;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.UnauthorizedException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.repository.RevokedTokenRepository;
import com.smarthomerentalplatform.util.AppConstant;
import com.smarthomerentalplatform.util.TokenHashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final RevokedTokenRepository revokedTokenRepository;
    private final org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;

    public String generateAccessToken(Long userId) {
        return jwtTokenProvider.generateAccessToken(userId);
    }

    public String generateRefreshToken(Long userId) {
        return jwtTokenProvider.generateRefreshToken(userId);
    }

    public Jwt validateAccessToken(String token) {
        return validateToken(token, AppConstant.ACCESS);
    }

    public Jwt validateRefreshToken(String token) {
        return validateToken(token, AppConstant.REFRESH);
    }

    public void revokeToken(String token, Instant expiration) {
        var revokedToken = new com.smarthomerentalplatform.repository.entity.RevokedToken();
        revokedToken.setTokenHash(TokenHashUtil.sha256(token));
        revokedToken.setExpiresAt(expiration);
        revokedTokenRepository.save(revokedToken);
    }

    public void revokeRefreshTokenIfActive(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        try {
            Jwt refreshToken = validateRefreshToken(token);
            revokeToken(token, refreshToken.getExpiresAt());
        } catch (UnauthorizedException ignored) {
        }
    }

    private Jwt validateToken(String token, String expectedType) {
        if (token == null || token.isBlank()) {
            throw invalidToken();
        }
        try {
            Jwt decodedToken = jwtDecoder.decode(token);
            if (revokedTokenRepository.existsById(TokenHashUtil.sha256(token))
                    || !expectedType.equals(decodedToken.getClaimAsString(AppConstant.TYPE))
                    || !jwtProperties.issuer().equals(decodedToken.getIssuer())
                    || decodedToken.getExpiresAt() == null
                    || !decodedToken.getExpiresAt().isAfter(Instant.now())) {
                throw invalidToken();
            }
            return decodedToken;
        } catch (JwtException exception) {
            throw invalidToken();
        }
    }

    private UnauthorizedException invalidToken() {
        return new UnauthorizedException(new ErrorInfo(DomainCode.INVALID_TOKEN));
    }
}
