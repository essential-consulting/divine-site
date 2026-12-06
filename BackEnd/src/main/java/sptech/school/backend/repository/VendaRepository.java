package sptech.school.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import sptech.school.backend.dto.venda.TotalPorFuncionarioResponseDto;
import sptech.school.backend.entity.ItemVenda;
import sptech.school.backend.entity.Venda;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class VendaRepository {

    private final JdbcTemplate jdbcTemplate;

    public VendaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer cadastrar(Venda venda) {
        String sql = """
                INSERT INTO venda
                (valor_total, forma_pagamento, vendido_em, fk_local_estoque, desconto, fk_usuario)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setBigDecimal(1, venda.getValorTotal());
            ps.setString(2, venda.getFormaPagamento());
            ps.setTimestamp(3, Timestamp.valueOf(venda.getVendidoEm()));
            ps.setInt(4, venda.getFkLocalEstoque());
            ps.setBigDecimal(5, venda.getDesconto());
            ps.setInt(6, venda.getFkUsuario());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public Integer cadastrarItem(ItemVenda item) {
        String sql = """
                INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
                VALUES (?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setInt(1, item.getFkVenda());
            ps.setInt(2, item.getFkProduto());
            ps.setInt(3, item.getQuantidade());
            ps.setBigDecimal(4, item.getPrecoVenda());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }


    public Integer somarProdutosVendidos(LocalDateTime inicio, LocalDateTime fim) {
        String sql = """
                SELECT COALESCE(SUM(iv.quantidade), 0)
                FROM item_venda iv
                JOIN venda v ON v.id = iv.fk_venda
                WHERE v.vendido_em >= ? AND v.vendido_em < ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Timestamp.valueOf(inicio),
                Timestamp.valueOf(fim)
        );
    }

    public Integer contarVendas(LocalDateTime inicio, LocalDateTime fim) {
        String sql = """
                SELECT COUNT(*)
                FROM venda
                WHERE vendido_em >= ? AND vendido_em < ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Timestamp.valueOf(inicio),
                Timestamp.valueOf(fim)
        );
    }

    public BigDecimal somarValorVendido(LocalDateTime inicio, LocalDateTime fim) {
        String sql = """
                SELECT COALESCE(SUM(valor_total), 0)
                FROM venda
                WHERE vendido_em >= ? AND vendido_em < ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                BigDecimal.class,
                Timestamp.valueOf(inicio),
                Timestamp.valueOf(fim)
        );
    }

    public List<TotalPorFuncionarioResponseDto> totalPorFuncionario(
            LocalDateTime inicio,
            LocalDateTime fim
    ) {
        StringBuilder sql = new StringBuilder("""
                SELECT u.id AS id_usuario,
                       u.nome AS nome,
                       u.sobrenome AS sobrenome,
                       COUNT(v.id) AS quantidade_vendas,
                       COALESCE(SUM(v.valor_total), 0) AS valor_total
                FROM venda v
                JOIN usuario u ON u.id = v.fk_usuario
                """);

        List<Object> parametros = new ArrayList<>();

        if (inicio != null && fim != null) {
            sql.append(" WHERE v.vendido_em >= ? AND v.vendido_em < ? ");
            parametros.add(Timestamp.valueOf(inicio));
            parametros.add(Timestamp.valueOf(fim));
        }

        sql.append("""
                 GROUP BY u.id, u.nome, u.sobrenome
                 ORDER BY COALESCE(SUM(v.valor_total), 0) DESC
                """);

        return jdbcTemplate.query(
                sql.toString(),
                (rs, rowNum) -> new TotalPorFuncionarioResponseDto(
                        rs.getInt("id_usuario"),
                        rs.getString("nome") + " " + rs.getString("sobrenome"),
                        rs.getInt("quantidade_vendas"),
                        rs.getBigDecimal("valor_total")
                ),
                parametros.toArray()
        );
    }
}
