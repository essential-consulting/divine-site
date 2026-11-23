
package sptech.school.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import sptech.school.backend.entity.Usuario;
import sptech.school.backend.repository.UsuarioRepository;
import sptech.school.backend.dto.usuario.UsuarioDetalhesDto;

import java.util.Optional;

@Service
public class AutenticacaoService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Optional<Usuario> usuarioOpt =
                usuarioRepository.buscarPorEmail(username);

        if (usuarioOpt.isEmpty()) {
            throw new UsernameNotFoundException(
                    String.format("usuário: %s não encontrado", username)
            );
        }

        return new UsuarioDetalhesDto(usuarioOpt.get());
    }
}
