package sptech.school.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import sptech.school.backend.dto.usuario.UsuarioDetalhesDto;
import sptech.school.backend.dto.venda.TotalMensalResponseDto;
import sptech.school.backend.dto.venda.TotalPorFuncionarioResponseDto;
import sptech.school.backend.dto.venda.VendaRequestDto;
import sptech.school.backend.dto.venda.VendaResponseDto;
import sptech.school.backend.service.VendaService;

import java.util.List;

@RestController
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @GetMapping
    public ResponseEntity<List<VendaResponseDto>> listar() {
        return ResponseEntity.ok(vendaService.listar());
    }

    @PostMapping
    public ResponseEntity<VendaResponseDto> registrar(
            @RequestBody @Valid VendaRequestDto dto,
            @AuthenticationPrincipal UsuarioDetalhesDto usuarioLogado) {

        VendaResponseDto venda = vendaService.registrar(dto, usuarioLogado.getUsuario());

        return ResponseEntity.status(HttpStatus.CREATED).body(venda);
    }

    @GetMapping("/total-mensal")
    public ResponseEntity<TotalMensalResponseDto> totalMensal(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {

        return ResponseEntity.ok(vendaService.totalMensal(mes, ano));
    }

    @GetMapping("/total-por-funcionario")
    public ResponseEntity<List<TotalPorFuncionarioResponseDto>> totalPorFuncionario(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {

        return ResponseEntity.ok(vendaService.totalPorFuncionario(mes, ano));
    }
}
