package sptech.school.backend.repository;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import sptech.school.backend.entity.LocalEstoque;

import java.util.List;
import java.util.Optional;

@Repository
public class LocalEstoqueRepository {

    private final JdbcTemplate jdbcTemplate;

    public LocalEstoqueRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<LocalEstoque> listar() {
        String sql = "SELECT * FROM local_estoque";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(LocalEstoque.class)
        );
    }

    public Optional<LocalEstoque> buscarPorId(Integer id) {
        String sql = "SELECT * FROM local_estoque WHERE id = ?";

        List<LocalEstoque> resultado = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(LocalEstoque.class),
                id
        );

        return resultado.stream().findFirst();
    }

    public Optional<LocalEstoque> buscarPorTipo(String tipo) {
        String sql = "SELECT * FROM local_estoque WHERE UPPER(tipo) = UPPER(?) ORDER BY id";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(LocalEstoque.class),
                tipo
        ).stream().findFirst();
    }
}
