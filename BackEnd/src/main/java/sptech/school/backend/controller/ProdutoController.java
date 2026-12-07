
package sptech.school.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sptech.school.backend.dto.produto.ProdutoEstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;
import sptech.school.backend.service.ProdutoService;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }


    @GetMapping
    public ResponseEntity<List<ProdutoResponseDto>> listar() {
        return ResponseEntity.ok(produtoService.listar());
    }

    @GetMapping(params = "nome")
    public ResponseEntity<List<ProdutoEstoqueResponseDto>> buscarPorNome(
            @RequestParam String nome) {

        return ResponseEntity.ok(produtoService.buscarPorNome(nome));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDto> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDto> cadastrar(
            @RequestBody @Valid ProdutoRequestDto dto) {

        ProdutoResponseDto produto = produtoService.cadastrar(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(produto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDto> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid ProdutoRequestDto dto) {

        ProdutoResponseDto produto = produtoService.atualizar(id, dto);

        return ResponseEntity.ok(produto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {

        produtoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
