
package sptech.school.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import sptech.school.backend.config.GerenciadorTokenJwt;
import sptech.school.backend.dto.usuario.FuncionarioRequestDto;
import sptech.school.backend.dto.usuario.LoginRequestDto;
import sptech.school.backend.dto.usuario.UsuarioRequestDto;
import sptech.school.backend.dto.usuario.UsuarioResponseDto;
import sptech.school.backend.dto.usuario.UsuarioTokenDto;
import sptech.school.backend.entity.Usuario;
import sptech.school.backend.exception.UsuarioNaoEncontradoException;
import sptech.school.backend.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @InjectMocks
    private UsuarioService usuarioService;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    private UsuarioRequestDto criarDto(String senha) {
        UsuarioRequestDto dto = new UsuarioRequestDto();
        dto.setNome("Maria");
        dto.setSobrenome("Silva");
        dto.setTelefone("11999999999");
        dto.setEmail("maria@email.com");
        dto.setSenha(senha);
        return dto;
    }

    private FuncionarioRequestDto criarFuncionarioDto(String senha) {
        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setNome("João");
        dto.setSobrenome("Santos");
        dto.setTelefone("11988887777");
        dto.setEmail("joao@email.com");
        dto.setSenha(senha);
        dto.setTipoAcesso("AMBOS");
        dto.setCargo("Vendedor");
        dto.setAtivo(true);
        return dto;
    }

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Maria");
        usuario.setSobrenome("Silva");
        usuario.setTelefone("11999999999");
        usuario.setEmail("maria@email.com");
        usuario.setSenha("senhaCriptografada");
        usuario.setTipoUsuario("ADMIN");
        usuario.setTipoAcesso("AMBOS");
        usuario.setCargo("Gerente");
        usuario.setAtivo(true);
        usuario.setDtCadastro(LocalDate.of(2026, 1, 10));
        return usuario;
    }

    @Test
    void listarDeveRetornarUsuarios() {
        when(usuarioRepository.listar()).thenReturn(List.of(criarUsuario()));

        List<UsuarioResponseDto> resultado = usuarioService.listar();

        assertEquals(1, resultado.size());
        assertEquals(1, resultado.get(0).getId());
        assertEquals("Maria", resultado.get(0).getNome());
        assertEquals("maria@email.com", resultado.get(0).getEmail());

        verify(usuarioRepository).listar();
    }

    @Test
    void listarDeveRetornarListaVazia() {
        when(usuarioRepository.listar()).thenReturn(List.of());

        List<UsuarioResponseDto> resultado = usuarioService.listar();

        assertTrue(resultado.isEmpty());
        verify(usuarioRepository).listar();
    }

    @Test
    void buscarPorIdDeveRetornarUsuario() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));

        UsuarioResponseDto resultado = usuarioService.buscarPorId(1);

        assertEquals(1, resultado.getId());
        assertEquals("Maria", resultado.getNome());
        assertEquals("ADMIN", resultado.getTipoUsuario());

        verify(usuarioRepository).buscarPorId(1);
    }

    @Test
    void buscarPorIdDeveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.buscarPorId(1)
        );

        verify(usuarioRepository).buscarPorId(1);
    }

    @Test
    void cadastrarDeveCriarUsuarioComDadosPadrao() {
        UsuarioRequestDto dto = criarDto("123456");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("senhaCriptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(10);

        UsuarioResponseDto resultado = usuarioService.cadastrar(dto);

        assertEquals(10, resultado.getId());
        assertEquals("Maria", resultado.getNome());
        assertEquals("USUARIO", resultado.getTipoUsuario());
        assertTrue(resultado.getAtivo());
        assertEquals(LocalDate.now(), resultado.getDtCadastro());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).cadastrar(captor.capture());

        Usuario cadastrado = captor.getValue();

        assertEquals("senhaCriptografada", cadastrado.getSenha());
        assertEquals("USUARIO", cadastrado.getTipoUsuario());
        assertEquals("AMBOS", cadastrado.getTipoAcesso());
        assertEquals("Colaborador(a)", cadastrado.getCargo());
        assertTrue(cadastrado.getAtivo());
        assertEquals(LocalDate.now(), cadastrado.getDtCadastro());

        verify(passwordEncoder).encode("123456");
    }

    @Test
    void cadastrarDeveLancarExcecaoQuandoEmailJaExiste() {
        UsuarioRequestDto dto = criarDto("123456");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(criarUsuario()));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto)
        );

        verify(usuarioRepository, never()).cadastrar(any(Usuario.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void cadastrarDeveLancarExcecaoQuandoSenhaForNula() {
        UsuarioRequestDto dto = criarDto(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto)
        );

        verify(usuarioRepository, never()).buscarPorEmail(anyString());
    }

    @Test
    void cadastrarDeveLancarExcecaoQuandoSenhaForVazia() {
        UsuarioRequestDto dto = criarDto("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto)
        );

        verify(usuarioRepository, never()).buscarPorEmail(anyString());
    }

    @Test
    void atualizarDeveAlterarUsuarioECriptografarNovaSenha() {
        UsuarioRequestDto dto = criarDto("novaSenha");
        Usuario existente = criarUsuario();

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("novaSenha"))
                .thenReturn("novaSenhaCriptografada");
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        UsuarioResponseDto resultado = usuarioService.atualizar(1, dto);

        assertEquals(1, resultado.getId());
        assertEquals("Maria", resultado.getNome());
        assertEquals("ADMIN", resultado.getTipoUsuario());
        assertTrue(resultado.getAtivo());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).atualizar(eq(1), captor.capture());

        assertEquals("novaSenhaCriptografada", captor.getValue().getSenha());
        assertEquals(existente.getDtCadastro(), captor.getValue().getDtCadastro());

        verify(passwordEncoder).encode("novaSenha");
    }

    @Test
    void atualizarDeveManterSenhaQuandoSenhaForNula() {
        UsuarioRequestDto dto = criarDto(null);
        Usuario existente = criarUsuario();

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        usuarioService.atualizar(1, dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).atualizar(eq(1), captor.capture());

        assertEquals("senhaCriptografada", captor.getValue().getSenha());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void atualizarDeveManterSenhaQuandoSenhaForVazia() {
        UsuarioRequestDto dto = criarDto("   ");
        Usuario existente = criarUsuario();

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        usuarioService.atualizar(1, dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).atualizar(eq(1), captor.capture());

        assertEquals("senhaCriptografada", captor.getValue().getSenha());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.atualizar(1, criarDto("123456"))
        );

        verify(usuarioRepository, never()).atualizar(eq(1), any(Usuario.class));
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoEmailPertenceAOutroUsuario() {
        UsuarioRequestDto dto = criarDto("123456");

        Usuario outroUsuario = criarUsuario();
        outroUsuario.setId(2);

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(outroUsuario));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(1, dto)
        );

        verify(usuarioRepository, never()).atualizar(eq(1), any(Usuario.class));
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoRepositorioNaoAtualizar() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));
        when(usuarioRepository.buscarPorEmail("maria@email.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("senhaCriptografada");
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(false);

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.atualizar(1, criarDto("123456"))
        );

        verify(usuarioRepository).atualizar(eq(1), any(Usuario.class));
    }

    @Test
    void excluirDeveExcluirUsuario() {
        when(usuarioRepository.excluir(1)).thenReturn(true);

        assertDoesNotThrow(() -> usuarioService.excluir(1));

        verify(usuarioRepository).excluir(1);
    }

    @Test
    void excluirDeveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(usuarioRepository.excluir(1)).thenReturn(false);

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.excluir(1)
        );

        verify(usuarioRepository).excluir(1);
    }

    @Test
    void logarDeveRetornarTokenDoUsuario() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("maria@email.com");
        dto.setSenha("123456");

        Authentication autenticacao = mock(Authentication.class);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(autenticacao);

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(criarUsuario()));

        when(gerenciadorTokenJwt.generateToken(autenticacao))
                .thenReturn("tokenGerado");

        UsuarioTokenDto resultado = usuarioService.logar(dto);

        assertEquals(1, resultado.getUserId());
        assertEquals("Maria", resultado.getNome());
        assertEquals("maria@email.com", resultado.getEmail());
        assertEquals("tokenGerado", resultado.getToken());
        assertEquals("ADMIN", resultado.getTipoUsuario());

        verify(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(gerenciadorTokenJwt).generateToken(autenticacao);
    }

    @Test
    void logarDeveLancarExcecaoQuandoUsuarioNaoExiste() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("inexistente@email.com");
        dto.setSenha("123456");

        Authentication autenticacao = mock(Authentication.class);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(autenticacao);

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.logar(dto)
        );

        verify(gerenciadorTokenJwt, never())
                .generateToken(any(Authentication.class));
    }

    @Test
    void alterarTipoUsuarioDeveAlterarParaAdmin() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));

        usuarioService.alterarTipoUsuario(1, "ADMIN");

        verify(usuarioRepository).atualizarTipoUsuario(1, "ADMIN");
    }

    @Test
    void alterarTipoUsuarioDeveAlterarParaUsuario() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));

        usuarioService.alterarTipoUsuario(1, "USUARIO");

        verify(usuarioRepository).atualizarTipoUsuario(1, "USUARIO");
    }

    @Test
    void alterarTipoUsuarioDeveLancarExcecaoParaTipoInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.alterarTipoUsuario(1, "GERENTE")
        );

        verify(usuarioRepository, never()).buscarPorId(anyInt());
        verify(usuarioRepository, never())
                .atualizarTipoUsuario(anyInt(), anyString());
    }

    @Test
    void alterarTipoUsuarioDeveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.alterarTipoUsuario(1, "ADMIN")
        );

        verify(usuarioRepository, never())
                .atualizarTipoUsuario(anyInt(), anyString());
    }

    @Test
    void alterarPermissoesDevePermitirManterPropriaPermissaoAdmin() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));

        UsuarioResponseDto resultado =
                usuarioService.alterarPermissoes(1, "ADMIN", 1);

        assertEquals(1, resultado.getId());
        assertEquals("Maria", resultado.getNome());

        verify(usuarioRepository).atualizarTipoUsuario(1, "ADMIN");
    }

    @Test
    void alterarPermissoesDeveImpedirUsuarioDeRemoverPropriaPermissaoAdmin() {
        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.alterarPermissoes(1, "USUARIO", 1)
        );

        verify(usuarioRepository, never()).buscarPorId(anyInt());
        verify(usuarioRepository, never())
                .atualizarTipoUsuario(anyInt(), anyString());
    }

    @Test
    void alterarPermissoesDeveAlterarPermissaoDeOutroUsuario() {
        Usuario usuario = criarUsuario();
        usuario.setId(2);

        when(usuarioRepository.buscarPorId(2))
                .thenReturn(Optional.of(usuario));

        UsuarioResponseDto resultado =
                usuarioService.alterarPermissoes(2, "USUARIO", 1);

        assertEquals(2, resultado.getId());
        assertEquals("Maria", resultado.getNome());

        verify(usuarioRepository).atualizarTipoUsuario(2, "USUARIO");
        verify(usuarioRepository, times(2)).buscarPorId(2);
    }

    @Test
    void listarFuncionariosDeveRetornarUsuarios() {
        when(usuarioRepository.listar())
                .thenReturn(List.of(criarUsuario()));

        List<UsuarioResponseDto> resultado = usuarioService.listarFuncionarios();

        assertEquals(1, resultado.size());
        assertEquals("Maria", resultado.get(0).getNome());

        verify(usuarioRepository).listar();
    }

    @Test
    void cadastrarFuncionarioDeveCadastrarComDadosCorretos() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("senhaCriptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(10);

        UsuarioResponseDto resultado = usuarioService.cadastrarFuncionario(dto);

        assertEquals(10, resultado.getId());
        assertEquals("João", resultado.getNome());
        assertEquals("USUARIO", resultado.getTipoUsuario());
        assertTrue(resultado.getAtivo());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).cadastrar(captor.capture());

        Usuario cadastrado = captor.getValue();

        assertEquals("senhaCriptografada", cadastrado.getSenha());
        assertEquals("AMBOS", cadastrado.getTipoAcesso());
        assertEquals("Vendedor", cadastrado.getCargo());
        assertEquals(LocalDate.now(), cadastrado.getDtCadastro());

        verify(passwordEncoder).encode("123456");
    }

    @Test
    void cadastrarFuncionarioDeveLancarExcecaoQuandoEmailExiste() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(criarUsuario()));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrarFuncionario(dto)
        );

        verify(usuarioRepository, never()).cadastrar(any(Usuario.class));
    }

    @Test
    void cadastrarFuncionarioDeveLancarExcecaoQuandoSenhaForNula() {
        FuncionarioRequestDto dto = criarFuncionarioDto(null);

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrarFuncionario(dto)
        );

        verify(usuarioRepository, never()).cadastrar(any(Usuario.class));
    }

    @Test
    void cadastrarFuncionarioDeveLancarExcecaoQuandoSenhaForVazia() {
        FuncionarioRequestDto dto = criarFuncionarioDto("   ");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrarFuncionario(dto)
        );

        verify(usuarioRepository, never()).cadastrar(any(Usuario.class));
    }

    @Test
    void cadastrarFuncionarioDeveUsarAcessoPadraoQuandoAcessoForNulo() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setTipoAcesso(null);

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("criptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(11);

        usuarioService.cadastrarFuncionario(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).cadastrar(captor.capture());

        assertEquals("AMBOS", captor.getValue().getTipoAcesso());
    }

    @Test
    void cadastrarFuncionarioDeveUsarAcessoPadraoQuandoAcessoForVazio() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setTipoAcesso("   ");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("criptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(11);

        usuarioService.cadastrarFuncionario(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).cadastrar(captor.capture());

        assertEquals("AMBOS", captor.getValue().getTipoAcesso());
    }

    @Test
    void cadastrarFuncionarioDeveNormalizarAcessoLoja() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setTipoAcesso(" loja ");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("criptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(11);

        usuarioService.cadastrarFuncionario(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).cadastrar(captor.capture());

        assertEquals("LOJA", captor.getValue().getTipoAcesso());
    }

    @Test
    void cadastrarFuncionarioDeveNormalizarAcessoBarraca() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setTipoAcesso("barraca");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("criptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(11);

        usuarioService.cadastrarFuncionario(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).cadastrar(captor.capture());

        assertEquals("BARRACA", captor.getValue().getTipoAcesso());
    }

    @Test
    void cadastrarFuncionarioDeveLancarExcecaoQuandoAcessoForInvalido() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setTipoAcesso("INVALIDO");

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrarFuncionario(dto)
        );

        verify(usuarioRepository, never()).cadastrar(any(Usuario.class));
    }

    @Test
    void cadastrarFuncionarioDevePermitirAtivoNulo() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setAtivo(null);

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("criptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(11);

        UsuarioResponseDto resultado = usuarioService.cadastrarFuncionario(dto);

        assertTrue(resultado.getAtivo());
    }

    @Test
    void cadastrarFuncionarioDevePermitirFuncionarioInativo() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");
        dto.setAtivo(false);

        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456"))
                .thenReturn("criptografada");
        when(usuarioRepository.cadastrar(any(Usuario.class)))
                .thenReturn(11);

        UsuarioResponseDto resultado = usuarioService.cadastrarFuncionario(dto);

        assertFalse(resultado.getAtivo());
    }

    @Test
    void atualizarFuncionarioDeveAtualizarDados() {
        FuncionarioRequestDto dto = criarFuncionarioDto("novaSenha");
        Usuario existente = criarUsuario();

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("novaSenha"))
                .thenReturn("senhaNovaCriptografada");
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        UsuarioResponseDto resultado = usuarioService.atualizarFuncionario(1, dto);

        assertEquals("João", resultado.getNome());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).atualizar(eq(1), captor.capture());

        assertEquals("senhaNovaCriptografada", captor.getValue().getSenha());
        assertEquals("Vendedor", captor.getValue().getCargo());
        assertEquals("AMBOS", captor.getValue().getTipoAcesso());

        verify(passwordEncoder).encode("novaSenha");
    }

    @Test
    void atualizarFuncionarioDeveLancarExcecaoQuandoNaoExiste() {
        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.atualizarFuncionario(
                        1,
                        criarFuncionarioDto("123456")
                )
        );

        verify(usuarioRepository, never()).atualizar(eq(1), any(Usuario.class));
    }

    @Test
    void atualizarFuncionarioDeveLancarExcecaoQuandoEmailPertenceAOutro() {
        FuncionarioRequestDto dto = criarFuncionarioDto("123456");

        Usuario outro = criarUsuario();
        outro.setId(2);

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(outro));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizarFuncionario(1, dto)
        );

        verify(usuarioRepository, never()).atualizar(eq(1), any(Usuario.class));
    }

    @Test
    void atualizarFuncionarioDeveManterSenhaQuandoSenhaForNula() {
        FuncionarioRequestDto dto = criarFuncionarioDto(null);
        Usuario existente = criarUsuario();

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        usuarioService.atualizarFuncionario(1, dto);

        assertEquals("senhaCriptografada", existente.getSenha());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void atualizarFuncionarioDeveManterSenhaQuandoSenhaForVazia() {
        FuncionarioRequestDto dto = criarFuncionarioDto("   ");
        Usuario existente = criarUsuario();

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        usuarioService.atualizarFuncionario(1, dto);

        assertEquals("senhaCriptografada", existente.getSenha());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void atualizarFuncionarioDevePreservarAtivoQuandoAtivoForNulo() {
        FuncionarioRequestDto dto = criarFuncionarioDto(null);
        dto.setAtivo(null);

        Usuario existente = criarUsuario();
        existente.setAtivo(false);

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.of(existente));
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(true);

        UsuarioResponseDto resultado = usuarioService.atualizarFuncionario(1, dto);

        assertFalse(resultado.getAtivo());
    }

    @Test
    void atualizarFuncionarioDeveLancarExcecaoQuandoRepositorioFalhar() {
        FuncionarioRequestDto dto = criarFuncionarioDto(null);

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());
        when(usuarioRepository.atualizar(eq(1), any(Usuario.class)))
                .thenReturn(false);

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.atualizarFuncionario(1, dto)
        );
    }

    @Test
    void atualizarFuncionarioDeveLancarExcecaoQuandoAcessoForInvalido() {
        FuncionarioRequestDto dto = criarFuncionarioDto(null);
        dto.setTipoAcesso("INVALIDO");

        when(usuarioRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarUsuario()));
        when(usuarioRepository.buscarPorEmail(dto.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizarFuncionario(1, dto)
        );
    }

    @Test
    void excluirFuncionarioDeveExcluirUsuario() {
        when(usuarioRepository.excluir(1)).thenReturn(true);

        assertDoesNotThrow(() -> usuarioService.excluirFuncionario(1));

        verify(usuarioRepository).excluir(1);
    }

    @Test
    void excluirFuncionarioDeveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(usuarioRepository.excluir(1)).thenReturn(false);

        assertThrows(
                UsuarioNaoEncontradoException.class,
                () -> usuarioService.excluirFuncionario(1)
        );

        verify(usuarioRepository).excluir(1);
    }
}
