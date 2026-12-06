package sptech.school.backend.dto.venda;

import java.math.BigDecimal;

public class ItemVendaResponseDto {

    private Integer idProduto;
    private String nomeProduto;
    private String categoria;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;

    public ItemVendaResponseDto() {
    }

    public ItemVendaResponseDto(Integer idProduto, String nomeProduto, Integer quantidade,
                                 BigDecimal precoUnitario, BigDecimal subtotal) {
        this(idProduto, nomeProduto, null, quantidade, precoUnitario, subtotal);
    }

    public ItemVendaResponseDto(Integer idProduto, String nomeProduto, String categoria,
                                Integer quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {
        this.idProduto = idProduto;
        this.nomeProduto = nomeProduto;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.subtotal = subtotal;
    }

    public Integer getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Integer idProduto) {
        this.idProduto = idProduto;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
