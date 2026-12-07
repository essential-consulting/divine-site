package sptech.school.backend.entity;

import java.math.BigDecimal;

public class ItemVenda {

    private Integer id;
    private Integer fkVenda;
    private Integer fkProduto;
    private Integer quantidade;
    private BigDecimal precoVenda;

    public ItemVenda() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFkVenda() {
        return fkVenda;
    }

    public void setFkVenda(Integer fkVenda) {
        this.fkVenda = fkVenda;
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

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }
}
