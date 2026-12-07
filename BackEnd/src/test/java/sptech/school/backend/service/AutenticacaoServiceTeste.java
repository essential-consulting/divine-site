
package sptech.school.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import sptech.school.backend.dto.usuario.UsuarioDetalhesDto;
import sptech.school.backend.entity.Usuario;
import sptech.school.backend.repository.UsuarioRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AutenticacaoService autenticacaoService;

    @Test
    void deveRetornarUsuarioQuandoEmailExistir() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Ana");
        usuario.setSobrenome("Silva");
        usuario.setEmail("ana@email.com");
        usuario.setSenha("123456");
        usuario.setTipoUsuario("ADMIN");
        usuario.setAtivo(true);

        Mockito.when(usuarioRepository.buscarPorEmail("ana@email.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado =
                autenticacaoService.loadUserByUsername("ana@email.com");

        assertNotNull(resultado);
        assertInstanceOf(UsuarioDetalhesDto.class, resultado);
        assertEquals("ana@email.com", resultado.getUsername());
        assertEquals("123456", resultado.getPassword());
        assertEquals("ADMIN", resultado.getAuthorities()
                .iterator().next().getAuthority());
        assertTrue(resultado.isEnabled());

        Mockito.verify(usuarioRepository).buscarPorEmail("ana@email.com");
    }

    @Test
    void deveLancarExcecaoQuandoEmailNaoExistir() {
        Mockito.when(usuarioRepository.buscarPorEmail("inexistente@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> autenticacaoService.loadUserByUsername("inexistente@email.com")
        );

        Mockito.verify(usuarioRepository)
                .buscarPorEmail("inexistente@email.com");
    }
}
