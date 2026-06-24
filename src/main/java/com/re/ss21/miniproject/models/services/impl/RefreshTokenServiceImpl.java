package com.re.ss21.miniproject.models.services.impl;

import com.re.ss21.miniproject.exceptions.TokenRefreshException;
import com.re.ss21.miniproject.models.entities.RefreshToken;
import com.re.ss21.miniproject.models.entities.User;
import com.re.ss21.miniproject.models.repositories.IUserRepository;
import com.re.ss21.miniproject.models.repositories.RefreshTokenRepository;
import com.re.ss21.miniproject.models.services.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final IUserRepository userRepository;

    @Override
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .expiryDate(new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000))
                .revoked(false)
                .user(user)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getRevoked() || token.getExpiryDate().before(new Date())) {
            refreshTokenRepository.delete(token);
            throw new TokenRefreshException("Refresh token was expired or revoked");
        }
        return token;
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    public void revokeAllByUser(Long userId) {
        refreshTokenRepository.deleteByUser_Id(userId);
    }
}
