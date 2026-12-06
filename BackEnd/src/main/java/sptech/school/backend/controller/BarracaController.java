package sptech.school.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sptech.school.backend.dto.barraca.BarracaRequestDto;
import sptech.school.backend.dto.barraca.BarracaResponseDto;
import sptech.school.backend.exception.BarracaNaoEncontradaException;
import sptech.school.backend.service.BarracaService;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/barracas")
public class BarracaController {

    private final BarracaService barracaService;

    public BarracaController(BarracaService barracaService) {
        this.barracaService = barracaService;
    }

    @GetMapping
    public ResponseEntity<List<BarracaResponseDto>> listar() {
        return ResponseEntity.ok(barracaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BarracaResponseDto> buscarPorId(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(barracaService.buscarPorId(id));
        } catch (BarracaNaoEncontradaException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<BarracaResponseDto> cadastrar(
            @RequestBody @Valid BarracaRequestDto dto
    ) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(barracaService.cadastrar(dto));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<BarracaResponseDto> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid BarracaRequestDto dto
    ) {
        try {
            return ResponseEntity.ok(barracaService.atualizar(id, dto));
        } catch (BarracaNaoEncontradaException exception) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        try {
            barracaService.excluir(id);
            return ResponseEntity.noContent().build();
        } catch (BarracaNaoEncontradaException exception) {
            return ResponseEntity.notFound().build();
        }
    }
}
