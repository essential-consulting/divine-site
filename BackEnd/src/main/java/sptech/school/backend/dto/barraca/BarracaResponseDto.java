package sptech.school.backend.dto.barraca;

public class BarracaResponseDto {

    private Integer id;
    private String nome;
    private String responsavel;
    private String status;
    private String observacao;

    public BarracaResponseDto() {
    }

    public BarracaResponseDto(
            Integer id,
            String nome,
            String responsavel,
            String status,
            String observacao
    ) {
        this.id = id;
        this.nome = nome;
        this.responsavel = responsavel;
        this.status = status;
        this.observacao = observacao;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
