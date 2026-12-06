package sptech.school.backend.entity;

public class Produto {

    private Integer id;
    private String nome;
    private Double precoVenda;
    private String categoria;
    private Integer quantidadeEstoque;
    private Integer estoqueMinimo;

    // LOJA | BARRACA | AMBOS
    private String tipoAcesso;
    private String imagemUrl;

    public Produto() {
    }

    public Produto(
            Integer id,
            String nome,
            Double precoVenda,
            String categoria,
            Integer quantidadeEstoque,
            Integer estoqueMinimo,
            String tipoAcesso,
            String imagemUrl
    ) {
        this.id = id;
        this.nome = nome;
        this.precoVenda = precoVenda;
        this.categoria = categoria;
        this.quantidadeEstoque = quantidadeEstoque;
        this.estoqueMinimo = estoqueMinimo;
        this.tipoAcesso = tipoAcesso;
        this.imagemUrl = imagemUrl;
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

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public Integer getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(Integer estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public String getTipoAcesso() {
        return tipoAcesso;
    }

    public void setTipoAcesso(String tipoAcesso) {
        this.tipoAcesso = tipoAcesso;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }
}
