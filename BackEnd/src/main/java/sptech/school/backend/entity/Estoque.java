package sptech.school.backend.entity;

public class Estoque {

    private Integer id;
    private Integer fkLocal;
    private Integer fkProduto;
    private Integer quantidade;
    private Integer quantidadeMinima;

    public Estoque() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFkLocal() {
        return fkLocal;
    }

    public void setFkLocal(Integer fkLocal) {
        this.fkLocal = fkLocal;
    }

    public Integer getFkProduto() {
        return fkProduto;
    }

    public void setFkProduto(Integer fkProduto) {
        this.fkProduto = fkProduto;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Integer getQuantidadeMinima() {
        return quantidadeMinima;
    }

    public void setQuantidadeMinima(Integer quantidadeMinima) {
        this.quantidadeMinima = quantidadeMinima;
    }
}
