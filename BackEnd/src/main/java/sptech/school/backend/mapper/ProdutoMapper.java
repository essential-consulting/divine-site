package sptech.school.backend.mapper;

import sptech.school.backend.dto.estoque.EstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoEstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;
import sptech.school.backend.entity.Produto;

import java.util.List;

public class ProdutoMapper {

    public static Produto toEntity(ProdutoRequestDto dto) {
        return new Produto(
                null,
                dto.getNome(),
                dto.getPrecoVenda(),
                dto.getCategoria(),
                dto.getQuantidadeEstoque() == null ? 0 : dto.getQuantidadeEstoque(),
                dto.getEstoqueMinimo() == null ? 0 : dto.getEstoqueMinimo(),
                dto.getTipoAcesso() == null ? "AMBOS" : dto.getTipoAcesso(),
                dto.getImagemUrl()
        );
    }

    public static ProdutoResponseDto toResponse(Produto produto) {
        return new ProdutoResponseDto(
                produto.getId(),
                produto.getNome(),
                produto.getPrecoVenda(),
                produto.getCategoria(),
                produto.getQuantidadeEstoque(),
                produto.getEstoqueMinimo(),
                produto.getTipoAcesso(),
                produto.getImagemUrl()
        );
    }

    public static ProdutoEstoqueResponseDto toEstoqueResponse(
            Produto produto,
            List<EstoqueResponseDto> estoques
    ) {
        ProdutoEstoqueResponseDto dto = new ProdutoEstoqueResponseDto();

        dto.setId(produto.getId());
        dto.setNome(produto.getNome());
        dto.setPrecoVenda(produto.getPrecoVenda());
        dto.setCategoria(produto.getCategoria());
        dto.setEstoques(estoques);
        dto.setQuantidadeTotal(
                estoques.stream()
                        .mapToInt(EstoqueResponseDto::getQuantidade)
                        .sum()
        );

        return dto;
    }
}
