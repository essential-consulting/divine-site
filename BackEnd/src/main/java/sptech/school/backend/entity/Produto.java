package sptech.school.backend.entity;

public class Produto {

    private Integer id;
    private String nome;
    private Double precoVenda;
    private String categoria;

    public Produto() {
    }

    public Produto(Integer id, String nome, Double precoVenda, String categoria) {
        this.id = id;
        this.nome = nome;
        this.precoVenda = precoVenda;
        this.categoria = categoria;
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

    public Double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(Double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
