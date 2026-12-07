package sptech.school.backend.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import sptech.school.backend.config.GerenciadorTokenJwt;
import sptech.school.backend.dto.usuario.FuncionarioRequestDto;
import sptech.school.backend.dto.usuario.LoginRequestDto;
import sptech.school.backend.dto.usuario.UsuarioRequestDto;
import sptech.school.backend.dto.usuario.UsuarioResponseDto;
import sptech.school.backend.dto.usuario.UsuarioTokenDto;
import sptech.school.backend.entity.Usuario;
import sptech.school.backend.exception.UsuarioNaoEncontradoException;
import sptech.school.backend.mapper.UsuarioMapper;
import sptech.school.backend.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final GerenciadorTokenJwt gerenciadorTokenJwt;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            GerenciadorTokenJwt gerenciadorTokenJwt
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.gerenciadorTokenJwt = gerenciadorTokenJwt;
    }

    public List<UsuarioResponseDto> listar() {
        return usuarioRepository.listar()
                .stream()
                .map(UsuarioMapper::toResponse)
                .toList();
    }

    public UsuarioResponseDto buscarPorId(Integer id) {
        Usuario usuario = usuarioRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new UsuarioNaoEncontradoException("Usuário não encontrado")
                );

        return UsuarioMapper.toResponse(usuario);
    }

    public UsuarioResponseDto cadastrar(UsuarioRequestDto dto) {

        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            throw new IllegalArgumentException("Senha é obrigatória");
        }

        if (usuarioRepository.buscarPorEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        Usuario usuario = UsuarioMapper.toEntity(dto);

        // Cadastro público entra como colaborador com acesso aos dois ambientes.
        usuario.setTipoUsuario("USUARIO");
        usuario.setTipoAcesso("AMBOS");
        usuario.setCargo("Colaborador(a)");
        usuario.setAtivo(true);
        usuario.setDtCadastro(LocalDate.now());

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        Integer id = usuarioRepository.cadastrar(usuario);

        usuario.setId(id);

        return UsuarioMapper.toResponse(usuario);
    }

    public UsuarioResponseDto atualizar(Integer id, UsuarioRequestDto dto) {

        Usuario usuarioExistente = usuarioRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new UsuarioNaoEncontradoException("Usuário não encontrado")
                );

        if (usuarioRepository.buscarPorEmail(dto.getEmail())
                .filter(usuario -> !usuario.getId().equals(id))
                .isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        Usuario usuarioAtualizado = UsuarioMapper.toEntity(dto);

        usuarioAtualizado.setId(id);

        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            usuarioAtualizado.setSenha(usuarioExistente.getSenha());
        } else {
            usuarioAtualizado.setSenha(
                    passwordEncoder.encode(dto.getSenha())
            );
        }

        usuarioAtualizado.setAtivo(usuarioExistente.getAtivo());
        usuarioAtualizado.setTipoUsuario(usuarioExistente.getTipoUsuario());
        usuarioAtualizado.setTipoAcesso(usuarioExistente.getTipoAcesso());
        usuarioAtualizado.setCargo(usuarioExistente.getCargo());
        usuarioAtualizado.setDtCadastro(usuarioExistente.getDtCadastro());

        boolean atualizado = usuarioRepository.atualizar(
                id,
                usuarioAtualizado
        );

        if (!atualizado) {
            throw new UsuarioNaoEncontradoException(
                    "Não foi possível atualizar o usuário"
            );
        }

        return UsuarioMapper.toResponse(usuarioAtualizado);
    }

    public void excluir(Integer id) {
        boolean excluido = usuarioRepository.excluir(id);

        if (!excluido) {
            throw new UsuarioNaoEncontradoException(
                    "Usuário não encontrado"
            );
        }
    }

    public UsuarioTokenDto logar(LoginRequestDto dto) {
        UsernamePasswordAuthenticationToken credenciais =
                new UsernamePasswordAuthenticationToken(
                        dto.getEmail(),
                        dto.getSenha()
                );

        Authentication autenticacao =
                authenticationManager.authenticate(credenciais);

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacao);

        Usuario usuario = usuarioRepository.buscarPorEmail(dto.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "E-mail ou senha inválidos"
                        )
                );

        String token = gerenciadorTokenJwt.generateToken(autenticacao);

        UsuarioTokenDto resposta = new UsuarioTokenDto();
        resposta.setUserId(usuario.getId());
        resposta.setNome(usuario.getNome());
        resposta.setEmail(usuario.getEmail());
        resposta.setToken(token);
        resposta.setTipoUsuario(usuario.getTipoUsuario());
        resposta.setTipoAcesso(usuario.getTipoAcesso());
        resposta.setCargo(usuario.getCargo());

        return resposta;
    }

    // ---------- Funcionários (CRUD do painel) ----------

    public List<UsuarioResponseDto> listarFuncionarios() {
        return listar();
    }

    public UsuarioResponseDto cadastrarFuncionario(FuncionarioRequestDto dto) {
        if (usuarioRepository.buscarPorEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória para novos funcionários");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setSobrenome(dto.getSobrenome());
        usuario.setTelefone(dto.getTelefone());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setTipoUsuario("USUARIO");
        usuario.setTipoAcesso(normalizarAcesso(dto.getTipoAcesso()));
        usuario.setCargo(dto.getCargo());
        usuario.setAtivo(dto.getAtivo() == null || dto.getAtivo());
        usuario.setDtCadastro(LocalDate.now());

        Integer id = usuarioRepository.cadastrar(usuario);
        usuario.setId(id);

        return UsuarioMapper.toResponse(usuario);
    }

    public UsuarioResponseDto atualizarFuncionario(Integer id, FuncionarioRequestDto dto) {
        Usuario existente = usuarioRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new UsuarioNaoEncontradoException("Funcionário não encontrado")
                );

        usuarioRepository.buscarPorEmail(dto.getEmail())
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new IllegalArgumentException("Email já cadastrado");
                });

        existente.setNome(dto.getNome());
        existente.setSobrenome(dto.getSobrenome());
        existente.setTelefone(dto.getTelefone());
        existente.setEmail(dto.getEmail());
        existente.setTipoAcesso(normalizarAcesso(dto.getTipoAcesso()));
        existente.setCargo(dto.getCargo());
        existente.setAtivo(dto.getAtivo() == null ? existente.getAtivo() : dto.getAtivo());

        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            existente.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        boolean atualizado = usuarioRepository.atualizar(id, existente);

        if (!atualizado) {
            throw new UsuarioNaoEncontradoException("Não foi possível atualizar o funcionário");
        }

        return UsuarioMapper.toResponse(existente);
    }

    public void excluirFuncionario(Integer id) {
        excluir(id);
    }

    private String normalizarAcesso(String tipoAcesso) {
        if (tipoAcesso == null || tipoAcesso.isBlank()) {
            return "AMBOS";
        }

        String normalizado = tipoAcesso.trim().toUpperCase();
        if (!normalizado.equals("LOJA")
                && !normalizado.equals("BARRACA")
                && !normalizado.equals("AMBOS")) {
            throw new IllegalArgumentException("Tipo de acesso inválido");
        }

        return normalizado;
    }

    // Método de alteração de tipos de usuário
    public void alterarTipoUsuario(Integer id, String tipoUsuario) {

        if (!tipoUsuario.equals("ADMIN") && !tipoUsuario.equals("USUARIO")) {
            throw new IllegalArgumentException("Tipo de usuário inválido");
        }

        if (usuarioRepository.buscarPorId(id).isEmpty()) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado");
        }

        usuarioRepository.atualizarTipoUsuario(id, tipoUsuario);
    }
    public UsuarioResponseDto alterarPermissoes(
            Integer id,
            String tipoUsuario,
            Integer idUsuarioLogado
    ) {
        if (id.equals(idUsuarioLogado) && !tipoUsuario.equals("ADMIN")) {
            throw new IllegalArgumentException(
                    "Você não pode remover sua própria permissão de administrador"
            );
        }

        alterarTipoUsuario(id, tipoUsuario);

        return buscarPorId(id);
    }
}
