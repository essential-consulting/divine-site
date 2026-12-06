package sptech.school.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import sptech.school.backend.entity.Movimentacao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

@Repository
public class MovimentacaoRepository {

    private final JdbcTemplate jdbcTemplate;

    public MovimentacaoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer cadastrar(Movimentacao movimentacao) {
        String sql = """
                INSERT INTO movimentacao
                (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, movimentacao.getTipo());
            ps.setInt(2, movimentacao.getQuantidade());
            ps.setTimestamp(3, Timestamp.valueOf(movimentacao.getCadastradoEm()));
            ps.setInt(4, movimentacao.getFkProduto());
            ps.setInt(5, movimentacao.getFkUsuario());

            // Esses três podem ser nulos (ex.: ENTRADA não tem origem)
            ps.setObject(6, movimentacao.getFkOrigem(), Types.INTEGER);
            ps.setObject(7, movimentacao.getFkDestino(), Types.INTEGER);
            ps.setObject(8, movimentacao.getFkVenda(), Types.INTEGER);

            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }
}
