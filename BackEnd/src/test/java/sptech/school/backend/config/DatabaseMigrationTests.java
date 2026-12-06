package sptech.school.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseMigrationTests {

    @Test
    void migraSchemaAnteriorSemPerderEstoque() throws Exception {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:migration_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "sa",
                ""
        );
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        jdbcTemplate.execute("""
                CREATE TABLE usuario (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(255) NOT NULL
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE produto (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(255) NOT NULL,
                    preco_venda DOUBLE NOT NULL,
                    categoria VARCHAR(255) NOT NULL
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE estoque (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    fk_local INT NOT NULL,
                    fk_produto INT NOT NULL,
                    quantidade INT NOT NULL,
                    quantidade_minima INT NOT NULL
                )
                """);
        jdbcTemplate.update(
                "INSERT INTO produto (nome, preco_venda, categoria) VALUES (?, ?, ?)",
                "Produto legado",
                10.0,
                "Teste"
        );
        jdbcTemplate.update(
                """
                INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
                VALUES (1, 1, 7, 2)
                """
        );

        DatabaseMigration migration = new DatabaseMigration(dataSource, jdbcTemplate);
        migration.migrate();
        migration.migrate();

        assertEquals(
                7,
                jdbcTemplate.queryForObject(
                        "SELECT quantidade_estoque FROM produto WHERE id = 1",
                        Integer.class
                )
        );
        assertEquals(
                2,
                jdbcTemplate.queryForObject(
                        "SELECT estoque_minimo FROM produto WHERE id = 1",
                        Integer.class
                )
        );
        assertEquals(
                "AMBOS",
                jdbcTemplate.queryForObject(
                        "SELECT tipo_acesso FROM produto WHERE id = 1",
                        String.class
                )
        );
    }
}
