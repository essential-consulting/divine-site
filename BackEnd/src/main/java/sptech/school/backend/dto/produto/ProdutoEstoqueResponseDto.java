package sptech.school.backend.dto.produto;

import sptech.school.backend.dto.estoque.EstoqueResponseDto;

import java.util.List;

public class ProdutoEstoqueResponseDto {

    private Integer id;
    private String nome;
    private Double precoVenda;
    private String categoria;
    private Integer quantidadeTotal;
    private List<EstoqueResponseDto> estoques;

    public ProdutoEstoqueResponseDto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(Double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Integer getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public void setQuantidadeTotal(Integer quantidadeTotal) {
        this.quantidadeTotal = quantidadeTotal;
    }

    public List<EstoqueResponseDto> getEstoques() {
        return estoques;
    }

    public void setEstoques(List<EstoqueResponseDto> estoques) {
        this.estoques = estoques;
    }
}
