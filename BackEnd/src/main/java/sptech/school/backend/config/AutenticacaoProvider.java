package sptech.school.backend.config;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import sptech.school.backend.service.AutenticacaoService;

@Component
public class AutenticacaoProvider implements AuthenticationProvider {

    private final AutenticacaoService autenticacaoService;
    private final PasswordEncoder passwordEncoder;

    public AutenticacaoProvider(
            AutenticacaoService autenticacaoService,
            PasswordEncoder passwordEncoder
    ) {
        this.autenticacaoService = autenticacaoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String email = authentication.getName();
        String senha = authentication.getCredentials().toString();

        UserDetails usuario;

        try {
            usuario = autenticacaoService.loadUserByUsername(email);
        } catch (UsernameNotFoundException exception) {
            throw new BadCredentialsException("E-mail ou senha inválidos");
        }

        if (!passwordEncoder.matches(senha, usuario.getPassword())) {
            throw new BadCredentialsException("E-mail ou senha inválidos");
        }

        if (!usuario.isEnabled()) {
            throw new BadCredentialsException("Usuário inativo");
        }

        return new UsernamePasswordAuthenticationToken(
                usuario,
                null,
                usuario.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class
                .isAssignableFrom(authentication);
    }
}
