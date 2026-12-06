package sptech.school.backend.dto.venda;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;

public class VendaRequestDto {

    private Integer fkLocalEstoque;

    @Pattern(regexp = "LOJA|BARRACA", message = "Tipo de local inválido")
    private String tipoLocalEstoque;

    @NotBlank
    @Pattern(regexp = "DINHEIRO|PIX|CARTAO_CREDITO|CARTAO_DEBITO")
    private String formaPagamento;

    @PositiveOrZero
    private BigDecimal desconto;

    @NotEmpty
    @Valid
    private List<ItemVendaRequestDto> itens;

    public VendaRequestDto() {
    }

    public Integer getFkLocalEstoque() {
        return fkLocalEstoque;
    }

    public void setFkLocalEstoque(Integer fkLocalEstoque) {
        this.fkLocalEstoque = fkLocalEstoque;
    }

    public String getTipoLocalEstoque() {
        return tipoLocalEstoque;
    }

    public void setTipoLocalEstoque(String tipoLocalEstoque) {
        this.tipoLocalEstoque = tipoLocalEstoque;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        this.desconto = desconto;
    }

    public List<ItemVendaRequestDto> getItens() {
        return itens;
    }

    public void setItens(List<ItemVendaRequestDto> itens) {
        this.itens = itens;
    }
}
