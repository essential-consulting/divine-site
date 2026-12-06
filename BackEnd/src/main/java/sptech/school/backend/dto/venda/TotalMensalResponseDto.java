package sptech.school.backend.dto.venda;

import java.math.BigDecimal;

public class TotalMensalResponseDto {

    private Integer mes;
    private Integer ano;
    private Integer quantidadeProdutosVendidos;
    private Integer quantidadeVendas;
    private BigDecimal valorTotal;

    public TotalMensalResponseDto() {
    }

    public TotalMensalResponseDto(Integer mes, Integer ano, Integer quantidadeProdutosVendidos,
                                  Integer quantidadeVendas, BigDecimal valorTotal) {
        this.mes = mes;
        this.ano = ano;
        this.quantidadeProdutosVendidos = quantidadeProdutosVendidos;
        this.quantidadeVendas = quantidadeVendas;
        this.valorTotal = valorTotal;
    }

    public Integer getMes() {
        return mes;
    }

    public void setMes(Integer mes) {
        this.mes = mes;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public Integer getQuantidadeProdutosVendidos() {
        return quantidadeProdutosVendidos;
    }

    public void setQuantidadeProdutosVendidos(Integer quantidadeProdutosVendidos) {
        this.quantidadeProdutosVendidos = quantidadeProdutosVendidos;
    }

    public Integer getQuantidadeVendas() {
        return quantidadeVendas;
    }

    public void setQuantidadeVendas(Integer quantidadeVendas) {
        this.quantidadeVendas = quantidadeVendas;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }
}
