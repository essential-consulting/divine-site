package sptech.school.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sptech.school.backend.dto.usuario.FuncionarioRequestDto;
import sptech.school.backend.dto.usuario.UsuarioResponseDto;
import sptech.school.backend.exception.UsuarioNaoEncontradoException;
import sptech.school.backend.service.UsuarioService;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final UsuarioService usuarioService;

    public FuncionarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDto>> listar() {
        return ResponseEntity.ok(usuarioService.listarFuncionarios());
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDto> cadastrar(
            @RequestBody @Valid FuncionarioRequestDto dto
    ) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(usuarioService.cadastrarFuncionario(dto));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid FuncionarioRequestDto dto
    ) {
        try {
            return ResponseEntity.ok(usuarioService.atualizarFuncionario(id, dto));
        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        try {
            usuarioService.excluirFuncionario(id);
            return ResponseEntity.noContent().build();
        } catch (UsuarioNaoEncontradoException exception) {
            return ResponseEntity.notFound().build();
        }
    }
}
