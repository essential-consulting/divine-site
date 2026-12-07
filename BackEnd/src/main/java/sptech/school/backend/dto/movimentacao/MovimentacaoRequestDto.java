package sptech.school.backend.dto.movimentacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class MovimentacaoRequestDto {

    @NotBlank
    @Pattern(regexp = "ENTRADA|TRANSFERENCIA")
    private String tipo;

    @NotNull
    private Integer fkProduto;

    @NotNull
    @Positive
    private Integer quantidade;

    private Integer fkOrigem;

    private Integer fkDestino;

    public MovimentacaoRequestDto() {
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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

    public Integer getFkOrigem() {
        return fkOrigem;
    }

    public void setFkOrigem(Integer fkOrigem) {
        this.fkOrigem = fkOrigem;
    }

    public Integer getFkDestino() {
        return fkDestino;
    }

    public void setFkDestino(Integer fkDestino) {
        this.fkDestino = fkDestino;
    }
}
