package com.auth.security.application;

import com.auth.security.web.dto.AuthResponse;
import com.auth.security.web.dto.LoginRequest;
import com.auth.security.web.dto.RegisterRequest;
import com.auth.security.domain.Role;
import com.auth.security.domain.User;
import com.auth.security.infrastructure.JwtService;
import com.auth.security.infrastructure.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository users,
                       PasswordEncoder encoder,
                       JwtService jwt) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        final String email = normalizeEmail(req.email());

        if (users.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email ya registrado");
        }

        Role resolvedRole = Role.USUARIO;
        if (req.role() != null && !req.role().isBlank()) {
            try {
                resolvedRole = Role.valueOf(req.role().toUpperCase());
            } catch (IllegalArgumentException ignored) {
                resolvedRole = Role.USUARIO;
            }
        }

        User u = new User();
        u.setName(req.name().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(req.password()));
        u.setRole(resolvedRole); 

        User saved = users.save(u);

        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(saved.getEmail())
                .password(saved.getPassword())
                .authorities("ROLE_" + saved.getRole().name())
                .build();

        String token = jwt.generate(principal, Map.of("role", saved.getRole().name()));

        return new AuthResponse(
                token,
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getRole().name()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        final String email = normalizeEmail(req.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.password())
        );

        User u = users.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPassword())
                .authorities("ROLE_" + u.getRole().name())
                .build();

        String token = jwt.generate(principal, Map.of("role", u.getRole().name()));

        return new AuthResponse(
                token,
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getRole().name()
        );
    }

    private String normalizeEmail(String email) {
        if (email == null) throw new IllegalArgumentException("Email obligatorio");
        return email.toLowerCase().trim();
    }
}
