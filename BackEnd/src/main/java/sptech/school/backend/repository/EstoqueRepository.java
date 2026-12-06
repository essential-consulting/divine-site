package sptech.school.backend.repository;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import sptech.school.backend.entity.Estoque;

import java.util.List;

@Repository
public class EstoqueRepository {

    private final JdbcTemplate jdbcTemplate;

    public EstoqueRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Estoque> listarPorProduto(Integer fkProduto) {
        String sql = "SELECT * FROM estoque WHERE fk_produto = ? ORDER BY fk_local";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Estoque.class),
                fkProduto
        );
    }

    // Soma a quantidade no local. Se o produto ainda não tem registro
    // nesse local, cria o registro.
    public void adicionarQuantidade(Integer fkLocal, Integer fkProduto, Integer quantidade) {
        String sqlUpdate = """
                UPDATE estoque
                SET quantidade = quantidade + ?
                WHERE fk_local = ? AND fk_produto = ?
                """;

        int linhas = jdbcTemplate.update(sqlUpdate, quantidade, fkLocal, fkProduto);

        if (linhas == 0) {
            String sqlInsert = """
                    INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
                    VALUES (?, ?, ?, 0)
                    """;

            jdbcTemplate.update(sqlInsert, fkLocal, fkProduto, quantidade);
        }
    }

    public boolean removerQuantidade(Integer fkLocal, Integer fkProduto, Integer quantidade) {
        String sql = """
                UPDATE estoque
                SET quantidade = quantidade - ?
                WHERE fk_local = ? AND fk_produto = ? AND quantidade >= ?
                """;

        int linhas = jdbcTemplate.update(sql, quantidade, fkLocal, fkProduto, quantidade);

        return linhas > 0;
    }

    public void atualizarQuantidadeMinima(
            Integer fkLocal,
            Integer fkProduto,
            Integer quantidadeMinima
    ) {
        jdbcTemplate.update(
                """
                UPDATE estoque
                SET quantidade_minima = ?
                WHERE fk_local = ? AND fk_produto = ?
                """,
                quantidadeMinima,
                fkLocal,
                fkProduto
        );
    }
}
