package sptech.school.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import sptech.school.backend.dto.movimentacao.MovimentacaoRequestDto;
import sptech.school.backend.dto.movimentacao.MovimentacaoResponseDto;
import sptech.school.backend.dto.usuario.UsuarioDetalhesDto;
import sptech.school.backend.service.MovimentacaoService;

@RestController
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponseDto> registrar(
            @RequestBody @Valid MovimentacaoRequestDto dto,
            @AuthenticationPrincipal UsuarioDetalhesDto usuarioLogado) {

        MovimentacaoResponseDto movimentacao =
                movimentacaoService.registrar(dto, usuarioLogado.getUsuario());

        return ResponseEntity.status(HttpStatus.CREATED).body(movimentacao);
    }
}
