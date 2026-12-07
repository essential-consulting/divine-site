package sptech.school.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Venda {

    private Integer id;
    private BigDecimal valorTotal;
    private String formaPagamento;
    private LocalDateTime vendidoEm;
    private Integer fkLocalEstoque;
    private BigDecimal desconto;
    private Integer fkUsuario;

    public Venda() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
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

    public Integer getFkLocalEstoque() {
        return fkLocalEstoque;
    }

    public void setFkLocalEstoque(Integer fkLocalEstoque) {
        this.fkLocalEstoque = fkLocalEstoque;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        this.desconto = desconto;
    }

    public Integer getFkUsuario() {
        return fkUsuario;
    }

    public void setFkUsuario(Integer fkUsuario) {
        this.fkUsuario = fkUsuario;
    }
}
