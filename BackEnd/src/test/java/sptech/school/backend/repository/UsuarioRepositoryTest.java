
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sptech.school.backend.entity.Usuario;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private UsuarioRepository usuarioRepository;

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Ana");
        usuario.setSobrenome("Silva");
        usuario.setTelefone("11999999999");
        usuario.setEmail("ana@email.com");
        usuario.setSenha("123456");
        usuario.setAtivo(true);
        usuario.setTipoUsuario("ADMIN");
        return usuario;
    }

    @Test
    void deveListarUsuarios() {
        Usuario usuario = criarUsuario();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Usuario>>any()
        )).thenReturn(List.of(usuario));

        List<Usuario> resultado = usuarioRepository.listar();

        assertEquals(1, resultado.size());
        assertEquals("Ana", resultado.get(0).getNome());
    }

    @Test
    void deveBuscarUsuarioPorId() {
        Usuario usuario = criarUsuario();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Usuario>>any(),
                eq(1)
        )).thenReturn(List.of(usuario));

        Optional<Usuario> resultado = usuarioRepository.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getId());
    }

    @Test
    void deveRetornarVazioQuandoIdNaoExistir() {
        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Usuario>>any(),
                eq(99)
        )).thenReturn(List.of());

        Optional<Usuario> resultado = usuarioRepository.buscarPorId(99);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarUsuarioPorEmail() {
        Usuario usuario = criarUsuario();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Usuario>>any(),
                eq("ana@email.com")
        )).thenReturn(List.of(usuario));

        Optional<Usuario> resultado =
                usuarioRepository.buscarPorEmail("ana@email.com");

        assertTrue(resultado.isPresent());
        assertEquals("ana@email.com", resultado.get().getEmail());
    }

    @Test
    void deveRetornarVazioQuandoEmailNaoExistir() {
        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Usuario>>any(),
                eq("inexistente@email.com")
        )).thenReturn(List.of());

        Optional<Usuario> resultado =
                usuarioRepository.buscarPorEmail("inexistente@email.com");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCadastrarUsuario() {
        Usuario usuario = criarUsuario();

        Mockito.when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(1);

        Mockito.when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq("ana@email.com")
        )).thenReturn(1);

        Integer resultado = usuarioRepository.cadastrar(usuario);

        assertEquals(1, resultado);
    }

    @Test
    void deveAtualizarUsuario() {
        Usuario usuario = criarUsuario();

        Mockito.when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(1);

        boolean resultado = usuarioRepository.atualizar(1, usuario);

        assertTrue(resultado);
    }

    @Test
    void naoDeveAtualizarUsuarioInexistente() {
        Usuario usuario = criarUsuario();

        Mockito.when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(0);

        boolean resultado = usuarioRepository.atualizar(99, usuario);

        assertFalse(resultado);
    }

    @Test
    void deveExcluirUsuario() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt()
        )).thenReturn(1);

        boolean resultado = usuarioRepository.excluir(1);

        assertTrue(resultado);
    }

    @Test
    void naoDeveExcluirUsuarioInexistente() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt()
        )).thenReturn(0);

        boolean resultado = usuarioRepository.excluir(99);

        assertFalse(resultado);
    }

    @Test
    void deveAtualizarTipoUsuario() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyString(),
                anyInt()
        )).thenReturn(1);

        boolean resultado =
                usuarioRepository.atualizarTipoUsuario(1, "FUNCIONARIO");

        assertTrue(resultado);
    }

    @Test
    void naoDeveAtualizarTipoUsuarioInexistente() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyString(),
                anyInt()
        )).thenReturn(0);

        boolean resultado =
                usuarioRepository.atualizarTipoUsuario(99, "FUNCIONARIO");

        assertFalse(resultado);
    }
}
