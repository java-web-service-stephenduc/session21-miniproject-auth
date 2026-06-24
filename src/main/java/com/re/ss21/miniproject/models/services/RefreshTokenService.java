package com.re.ss21.miniproject.models.services;

import com.re.ss21.miniproject.models.entities.RefreshToken;

import java.util.Optional;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(Long userId);

    RefreshToken verifyExpiration(RefreshToken token);

    Optional<RefreshToken> findByToken(String token);

    void revokeAllByUser(Long userId);
}
