package sptech.school.backend.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SecurityException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import sptech.school.backend.service.AutenticacaoService;

import java.io.IOException;

public class AutenticacaoFilter extends OncePerRequestFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AutenticacaoFilter.class);

    private final AutenticacaoService autenticacaoService;
    private final GerenciadorTokenJwt jwtTokenManager;

    public AutenticacaoFilter(
            AutenticacaoService autenticacaoService,
            GerenciadorTokenJwt jwtTokenManager
    ) {
        this.autenticacaoService = autenticacaoService;
        this.jwtTokenManager = jwtTokenManager;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String jwtToken = extrairToken(request);
        String username = null;

        if (jwtToken != null) {
            try {
                username = jwtTokenManager.getUsernameFromToken(jwtToken);

            } catch (ExpiredJwtException e) {
                LOGGER.warn("[AUTENTICACAO] Token expirado.");

            } catch (MalformedJwtException e) {
                LOGGER.warn("[AUTENTICACAO] Token com formato inválido.");

            } catch (UnsupportedJwtException e) {
                LOGGER.warn("[AUTENTICACAO] Token não suportado.");

            } catch (SecurityException e) {
                LOGGER.warn("[AUTENTICACAO] Assinatura do token inválida.");

            } catch (IllegalArgumentException e) {
                LOGGER.warn("[AUTENTICACAO] Token vazio ou inválido.");
            }
        }

        if (username != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            try {
                registrarAutenticacaoNoContexto(
                        request, username, jwtToken
                );
            } catch (UsernameNotFoundException e) {
                // Token antigo de um usuário que não existe mais: segue sem autenticar,
                // e a rota protegida responde 401 em vez de 500.
                LOGGER.warn("[AUTENTICACAO] Usuário do token não encontrado.");
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extrairToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }

    private void registrarAutenticacaoNoContexto(
            HttpServletRequest request,
            String username,
            String jwtToken
    ) {
        UserDetails userDetails =
                autenticacaoService.loadUserByUsername(username);

        if (jwtTokenManager.validateToken(jwtToken, userDetails)) {
            UsernamePasswordAuthenticationToken autenticacao =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            autenticacao.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            SecurityContextHolder.getContext()
                    .setAuthentication(autenticacao);
        }
    }
}
