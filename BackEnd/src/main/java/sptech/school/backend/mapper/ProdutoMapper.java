
package sptech.school.backend.mapper;

import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;
import sptech.school.backend.entity.Produto;

public class ProdutoMapper {

    public static Produto toEntity(ProdutoRequestDto dto) {
        return new Produto(
                null,
                dto.getNome(),
                dto.getPrecoVenda(),
                dto.getCategoria()
        );
    }

    public static ProdutoResponseDto toResponse(Produto produto) {
        return new ProdutoResponseDto(
                produto.getId(),
                produto.getNome(),
                produto.getPrecoVenda(),
                produto.getCategoria()
        );
    }
}
