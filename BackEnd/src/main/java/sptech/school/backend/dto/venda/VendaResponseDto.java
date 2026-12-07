package sptech.school.backend.dto.venda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VendaResponseDto {

    private Integer id;
    private Integer idVendedor;
    private String vendedor;
    private Integer idLocalEstoque;
    private String localEstoque;
    private String formaPagamento;
    private LocalDateTime vendidoEm;
    private BigDecimal subtotal;
    private BigDecimal desconto;
    private BigDecimal valorTotal;

    private String tipoMovimentacao;

    private List<ItemVendaResponseDto> itens;

    public VendaResponseDto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdVendedor() {
        return idVendedor;
    }

    public void setIdVendedor(Integer idVendedor) {
        this.idVendedor = idVendedor;
    }

    public String getVendedor() {
        return vendedor;
    }

    public void setVendedor(String vendedor) {
        this.vendedor = vendedor;
    }

    public Integer getIdLocalEstoque() {
        return idLocalEstoque;
    }

    public void setIdLocalEstoque(Integer idLocalEstoque) {
        this.idLocalEstoque = idLocalEstoque;
    }

    public String getLocalEstoque() {
        return localEstoque;
    }

    public void setLocalEstoque(String localEstoque) {
        this.localEstoque = localEstoque;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public LocalDateTime getVendidoEm() {
        return vendidoEm;
    }

    public void setVendidoEm(LocalDateTime vendidoEm) {
        this.vendidoEm = vendidoEm;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        this.desconto = desconto;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getTipoMovimentacao() {
        return tipoMovimentacao;
    }

    public void setTipoMovimentacao(String tipoMovimentacao) {
        this.tipoMovimentacao = tipoMovimentacao;
    }

    public List<ItemVendaResponseDto> getItens() {
        return itens;
    }

    public void setItens(List<ItemVendaResponseDto> itens) {
        this.itens = itens;
    }
}
