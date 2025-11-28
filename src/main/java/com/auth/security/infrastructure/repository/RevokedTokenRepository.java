package com.auth.security.infrastructure.repository;

import com.auth.security.domain.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, Long> {
    boolean existsByJti(String jti);
    long deleteByExpiresAtBefore(Instant time);
}
