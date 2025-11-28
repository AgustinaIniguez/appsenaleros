package com.auth.security.application;

import com.auth.security.domain.RevokedToken;
import com.auth.security.infrastructure.JwtService;
import com.auth.security.infrastructure.repository.RevokedTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class LogoutService {

    private final JwtService jwt;
    private final RevokedTokenRepository revoked;

    public LogoutService(JwtService jwt, RevokedTokenRepository revoked) {
        this.jwt = jwt;
        this.revoked = revoked;
    }

}