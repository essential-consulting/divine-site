package sptech.school.backend.repository;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import sptech.school.backend.entity.Barraca;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class BarracaRepository {

    private final JdbcTemplate jdbcTemplate;

    public BarracaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Barraca> listar() {
        String sql = "SELECT * FROM barraca ORDER BY id";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Barraca.class)
        );
    }

    public Optional<Barraca> buscarPorId(Integer id) {
        String sql = "SELECT * FROM barraca WHERE id = ?";

        List<Barraca> resultado = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Barraca.class),
                id
        );

        return resultado.stream().findFirst();
    }

    public Optional<Barraca> buscarPorNome(String nome) {
        String sql = "SELECT * FROM barraca WHERE LOWER(nome) = LOWER(?)";

        List<Barraca> resultado = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Barraca.class),
                nome
        );

        return resultado.stream().findFirst();
    }

    public Integer cadastrar(Barraca barraca) {
        String sql = """
                INSERT INTO barraca (nome, responsavel, status, observacao)
                VALUES (?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, barraca.getNome());
            ps.setString(2, barraca.getResponsavel());
            ps.setString(3, barraca.getStatus());
            ps.setString(4, barraca.getObservacao());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public boolean atualizar(Barraca barraca) {
        String sql = """
                UPDATE barraca
                SET nome = ?, responsavel = ?, status = ?, observacao = ?
                WHERE id = ?
                """;

        int linhas = jdbcTemplate.update(
                sql,
                barraca.getNome(),
                barraca.getResponsavel(),
                barraca.getStatus(),
                barraca.getObservacao(),
                barraca.getId()
        );

        return linhas > 0;
    }

    public boolean excluir(Integer id) {
        String sql = "DELETE FROM barraca WHERE id = ?";

        return jdbcTemplate.update(sql, id) > 0;
    }
}
