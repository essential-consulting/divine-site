package sptech.school.backend.dto.venda;

import java.math.BigDecimal;

public class TotalPorFuncionarioResponseDto {

    private Integer idUsuario;
    private String nome;
    private Integer quantidadeVendas;
    private BigDecimal valorTotal;

    public TotalPorFuncionarioResponseDto() {
    }

    public TotalPorFuncionarioResponseDto(Integer idUsuario, String nome,
                                          Integer quantidadeVendas, BigDecimal valorTotal) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.quantidadeVendas = quantidadeVendas;
        this.valorTotal = valorTotal;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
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
