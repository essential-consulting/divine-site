
package sptech.school.backend.service;

import org.springframework.stereotype.Service;

import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;
import sptech.school.backend.entity.Produto;
import sptech.school.backend.exception.ProdutoNaoEncontradoException;
import sptech.school.backend.mapper.ProdutoMapper;
import sptech.school.backend.repository.ProdutoRepository;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }


    public List<ProdutoResponseDto> listar() {
        return produtoRepository.listar()
                .stream()
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    public ProdutoResponseDto buscarPorId(Integer id) {
        Produto produto = produtoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "Produto não encontrado"
                ));

        return ProdutoMapper.toResponse(produto);
    }


    public ProdutoResponseDto cadastrar(ProdutoRequestDto dto) {
        Produto produto = ProdutoMapper.toEntity(dto);

        Integer id = produtoRepository.cadastrar(produto);

        produto.setId(id);

        return ProdutoMapper.toResponse(produto);
    }

    public ProdutoResponseDto atualizar(Integer id, ProdutoRequestDto dto) {
        Produto produto = produtoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "Produto não encontrado"
                ));

        produto.setNome(dto.getNome());
        produto.setPrecoVenda(dto.getPrecoVenda());
        produto.setCategoria(dto.getCategoria());

        produtoRepository.atualizar(produto);

        return ProdutoMapper.toResponse(produto);
    }

    public void excluir(Integer id) {
        boolean excluiu = produtoRepository.excluir(id);

        if (!excluiu) {
            throw new ProdutoNaoEncontradoException("Produto não encontrado");
        }
    }
}
