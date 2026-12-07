package sptech.school.backend.config;

import org.springframework.context.annotation.Profile;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Migração aditiva mínima para instalações criadas antes dos campos usados pelo
 * painel. O uso de metadados mantém a inicialização compatível com H2 e MySQL.
 */
@Profile("!test")
@Component
public class DatabaseMigration {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigration(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void migrate() throws SQLException {
        adicionarColunaSeAusente(
                "usuario",
                "tipo_acesso",
                "VARCHAR(20) NOT NULL DEFAULT 'AMBOS'"
        );
        adicionarColunaSeAusente("usuario", "cargo", "VARCHAR(120)");
        adicionarColunaSeAusente(
                "produto",
                "quantidade_estoque",
                "INT NOT NULL DEFAULT 0"
        );
        adicionarColunaSeAusente(
                "produto",
                "estoque_minimo",
                "INT NOT NULL DEFAULT 0"
        );
        adicionarColunaSeAusente(
                "produto",
                "tipo_acesso",
                "VARCHAR(20) NOT NULL DEFAULT 'AMBOS'"
        );
        adicionarColunaSeAusente("produto", "imagem_url", "VARCHAR(1000)");

        sincronizarProdutosComEstoqueNormalizado();
    }

    private void adicionarColunaSeAusente(
            String tabela,
            String coluna,
            String definicao
    ) throws SQLException {
        if (!colunaExiste(tabela, coluna)) {
            jdbcTemplate.execute(
                    "ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicao
            );
        }
    }

    private boolean colunaExiste(String tabela, String coluna) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             ResultSet colunas = connection.getMetaData().getColumns(
                     connection.getCatalog(),
                     connection.getSchema(),
                     null,
                     null
             )) {
            while (colunas.next()) {
                if (tabela.equalsIgnoreCase(colunas.getString("TABLE_NAME"))
                        && coluna.equalsIgnoreCase(colunas.getString("COLUMN_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private void sincronizarProdutosComEstoqueNormalizado() {
        jdbcTemplate.update("""
                UPDATE produto p
                SET quantidade_estoque = (
                        SELECT COALESCE(SUM(e.quantidade), 0)
                        FROM estoque e
                        WHERE e.fk_produto = p.id
                    ),
                    estoque_minimo = (
                        SELECT COALESCE(MAX(e.quantidade_minima), 0)
                        FROM estoque e
                        WHERE e.fk_produto = p.id
                    )
                WHERE EXISTS (
                    SELECT 1 FROM estoque e WHERE e.fk_produto = p.id
                )
                """);
    }
}
