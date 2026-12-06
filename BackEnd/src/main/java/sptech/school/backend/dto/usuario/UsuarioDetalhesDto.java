package sptech.school.backend.dto.usuario;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import sptech.school.backend.entity.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public class UsuarioDetalhesDto implements UserDetails {

    private final Usuario usuario;

    public UsuarioDetalhesDto(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String tipoUsuario = usuario.getTipoUsuario();

        if (tipoUsuario == null || tipoUsuario.isBlank()) {
            return List.of();
        }

        return List.of(new SimpleGrantedAuthority(tipoUsuario));
    }

    @Override
    public String getPassword() {
        return usuario.getSenha();
    }

    @Override
    public String getUsername() {
        return usuario.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(usuario.getAtivo());
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
