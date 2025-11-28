package com.auth.security.infrastructure;

import com.auth.security.infrastructure.repository.RevokedTokenRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UserDetailsService uds;
    private final RevokedTokenRepository revoked;

    public JwtAuthFilter(JwtService jwt,
                         UserDetailsService uds,
                         RevokedTokenRepository revoked) {
        this.jwt = jwt;
        this.uds = uds;
        this.revoked = revoked;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        // 1) Leer header Authorization
        String auth = request.getHeader("Authorization");

        if (auth == null || !auth.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        // 2) Extraer token y jti
        String token = auth.substring(7);

        String jti;
        try {
            jti = jwt.extractJti(token);
        } catch (Exception e) {
            // Token inválido → no autenticar
            chain.doFilter(request, response);
            return;
        }

        // 3) BLACKLIST → token revocado
        if (jti != null && revoked.existsByJti(jti)) {
            // Token revocado → no autenticar
            chain.doFilter(request, response);
            return;
        }

        // 4) Extraer username = email
        String username;
        try {
            username = jwt.extractUsername(token);
        } catch (Exception e) {
            chain.doFilter(request, response);
            return;
        }

        // Si el usuario ya está autenticado → seguir
        if (username == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        // 5) Cargar user desde la BD
        UserDetails user;
        try {
            user = uds.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            chain.doFilter(request, response);
            return;
        }

        // 6) Validar token (firma y expiración)
        if (!jwt.isValid(token, user)) {
            chain.doFilter(request, response);
            return;
        }

        // 7) Autenticar en el contexto
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        authToken.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext().setAuthentication(authToken);

        // 8) Continuar el filtro
        chain.doFilter(request, response);
    }
}
