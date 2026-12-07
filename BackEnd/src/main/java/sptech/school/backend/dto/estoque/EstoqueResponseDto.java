package sptech.school.backend.dto.estoque;

public class EstoqueResponseDto {

    private Integer idLocal;
    private String local;
    private Integer quantidade;
    private Integer quantidadeMinima;

    public EstoqueResponseDto() {
    }

    public EstoqueResponseDto(Integer idLocal, String local, Integer quantidade, Integer quantidadeMinima) {
        this.idLocal = idLocal;
        this.local = local;
        this.quantidade = quantidade;
        this.quantidadeMinima = quantidadeMinima;
    }

    public Integer getIdLocal() {
        return idLocal;
    }

    public void setIdLocal(Integer idLocal) {
        this.idLocal = idLocal;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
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
