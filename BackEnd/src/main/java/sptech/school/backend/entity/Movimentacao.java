package sptech.school.backend.entity;

import java.time.LocalDateTime;

public class Movimentacao {

    private Integer id;
    private String tipo;
    private Integer quantidade;
    private LocalDateTime cadastradoEm;
    private Integer fkProduto;
    private Integer fkUsuario;
    private Integer fkOrigem;
    private Integer fkDestino;
    private Integer fkVenda;

    public Movimentacao() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDateTime getCadastradoEm() {
        return cadastradoEm;
    }

    public void setCadastradoEm(LocalDateTime cadastradoEm) {
        this.cadastradoEm = cadastradoEm;
    }

    public Integer getFkProduto() {
        return fkProduto;
    }

    public void setFkProduto(Integer fkProduto) {
        this.fkProduto = fkProduto;
    }

    public Integer getFkUsuario() {
        return fkUsuario;
    }

    public void setFkUsuario(Integer fkUsuario) {
        this.fkUsuario = fkUsuario;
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

    public Integer getFkVenda() {
        return fkVenda;
    }

    public void setFkVenda(Integer fkVenda) {
        this.fkVenda = fkVenda;
    }
}
