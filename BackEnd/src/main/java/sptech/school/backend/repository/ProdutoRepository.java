package sptech.school.backend.repository;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import sptech.school.backend.entity.Produto;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ProdutoRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProdutoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Produto> listar() {
        String sql = "SELECT * FROM produto ORDER BY nome";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Produto.class)
        );
    }

    public Optional<Produto> buscarPorId(Integer id) {
        String sql = "SELECT * FROM produto WHERE id = ?";

        List<Produto> resultado = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Produto.class),
                id
        );

        return resultado.stream().findFirst();
    }

    // Busca por parte do nome, sem diferenciar maiúsculas e minúsculas.
    public List<Produto> buscarPorNome(String nome) {
        String sql = "SELECT * FROM produto WHERE LOWER(nome) LIKE LOWER(?) ORDER BY nome";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Produto.class),
                "%" + nome.trim() + "%"
        );
    }

    // Busca por parte do nome, sem diferenciar maiúsculas e minúsculas.
    public List<Produto> buscarPorNome(String nome) {
        String sql = "SELECT * FROM produto WHERE LOWER(nome) LIKE LOWER(?) ORDER BY nome";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Produto.class),
                "%" + nome.trim() + "%"
        );
    }

    public Integer cadastrar(Produto produto) {
        String sql = """
                INSERT INTO produto
                (nome, preco_venda, categoria, quantidade_estoque, estoque_minimo, tipo_acesso, imagem_url)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, produto.getNome());
            ps.setDouble(2, produto.getPrecoVenda());
            ps.setString(3, produto.getCategoria());
            ps.setInt(4, produto.getQuantidadeEstoque());
            ps.setInt(5, produto.getEstoqueMinimo());
            ps.setString(6, produto.getTipoAcesso());
            ps.setString(7, produto.getImagemUrl());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public boolean atualizar(Produto produto) {
        String sql = """
                UPDATE produto
                SET nome = ?, preco_venda = ?, categoria = ?, quantidade_estoque = ?,
                    estoque_minimo = ?, tipo_acesso = ?, imagem_url = ?
                WHERE id = ?
                """;

        int linhas = jdbcTemplate.update(
                sql,
                produto.getNome(),
                produto.getPrecoVenda(),
                produto.getCategoria(),
                produto.getQuantidadeEstoque(),
                produto.getEstoqueMinimo(),
                produto.getTipoAcesso(),
                produto.getImagemUrl(),
                produto.getId()
        );

        return linhas > 0;
    }

    public boolean possuiVinculos(Integer id) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM estoque WHERE fk_produto = ?
                    UNION ALL
                    SELECT 1 FROM item_venda WHERE fk_produto = ?
                    UNION ALL
                    SELECT 1 FROM movimentacao WHERE fk_produto = ?
                )
                """;

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                id,
                id,
                id
        ));
    }

    /**
     * Mantém o resumo usado pelo painel alinhado ao estoque normalizado por local.
     */
    public void sincronizarEstoque(Integer id) {
        String sql = """
                UPDATE produto
                SET quantidade_estoque = COALESCE(
                        (SELECT SUM(e.quantidade) FROM estoque e WHERE e.fk_produto = produto.id),
                        0
                    ),
                    estoque_minimo = COALESCE(
                        (SELECT MAX(e.quantidade_minima) FROM estoque e WHERE e.fk_produto = produto.id),
                        0
                    )
                WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

    public boolean excluir(Integer id) {
        String sql = "DELETE FROM produto WHERE id = ?";

        int linhas = jdbcTemplate.update(sql, id);

        return linhas > 0;
    }
}
