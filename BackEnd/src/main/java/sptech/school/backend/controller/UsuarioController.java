package sptech.school.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import sptech.school.backend.dto.usuario.*;
import sptech.school.backend.exception.UsuarioNaoEncontradoException;
import sptech.school.backend.service.UsuarioService;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDto>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> buscarPorId(
            @PathVariable Integer id
    ) {
        try {
            return ResponseEntity.ok(usuarioService.buscarPorId(id));
        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDto> cadastrar(
            @Valid @RequestBody UsuarioRequestDto dto
    ) {
        try {
            UsuarioResponseDto usuario = usuarioService.cadastrar(dto);
            return ResponseEntity.status(201).body(usuario);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioRequestDto dto
    ) {
        try {
            return ResponseEntity.ok(
                    usuarioService.atualizar(id, dto)
            );
        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id
    ) {
        try {
            usuarioService.excluir(id);
            return ResponseEntity.noContent().build();
        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioTokenDto> logar(
            @Valid @RequestBody LoginRequestDto dto
    ) {
        try {
            return ResponseEntity.ok(
                    usuarioService.logar(dto)
            );
        } catch (AuthenticationException | IllegalArgumentException exception) {
            return ResponseEntity.status(401).build();
        }
    }

    @PatchMapping("/{id}/tipo")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> alterarTipoUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody TipoUsuarioRequestDto dto
    ) {
        try {
            usuarioService.alterarTipoUsuario(id, dto.getTipoUsuario());
            return ResponseEntity.noContent().build();

        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/permissoes")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UsuarioResponseDto> alterarPermissoes(
            @PathVariable Integer id,
            @Valid @RequestBody TipoUsuarioRequestDto dto,
            @AuthenticationPrincipal UsuarioDetalhesDto usuarioLogado
    ) {
        try {
            UsuarioResponseDto usuario = usuarioService.alterarPermissoes(
                    id,
                    dto.getTipoUsuario(),
                    usuarioLogado.getUsuario().getId()
            );

            return ResponseEntity.ok(usuario);

        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

}
