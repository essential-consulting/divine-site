package sptech.school.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import sptech.school.backend.dto.venda.TotalPorFuncionarioResponseDto;
import sptech.school.backend.dto.venda.ItemVendaResponseDto;
import sptech.school.backend.dto.venda.VendaResponseDto;
import sptech.school.backend.entity.ItemVenda;
import sptech.school.backend.entity.Venda;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public List<VendaResponseDto> listar() {
        String sql = """
                SELECT v.id, v.valor_total, v.forma_pagamento, v.vendido_em, v.desconto,
                       u.id AS id_vendedor, u.nome, u.sobrenome,
                       le.id AS id_local, le.tipo AS local,
                       iv.fk_produto, iv.quantidade, iv.preco_venda,
                       p.nome AS produto_nome, p.categoria
                FROM venda v
                JOIN usuario u ON u.id = v.fk_usuario
                JOIN local_estoque le ON le.id = v.fk_local_estoque
                JOIN item_venda iv ON iv.fk_venda = v.id
                JOIN produto p ON p.id = iv.fk_produto
                ORDER BY v.vendido_em DESC, v.id DESC, iv.id
                """;

        return jdbcTemplate.query(sql, resultSet -> {
            Map<Integer, VendaResponseDto> vendas = new LinkedHashMap<>();

            while (resultSet.next()) {
                int idVenda = resultSet.getInt("id");
                VendaResponseDto venda = vendas.computeIfAbsent(idVenda, id -> {
                    VendaResponseDto dto = new VendaResponseDto();
                    dto.setId(id);
                    dto.setIdVendedor(resultSetValue(resultSet, "id_vendedor"));
                    dto.setVendedor(nomeCompleto(resultSetValue(resultSet, "nome"),
                            resultSetValue(resultSet, "sobrenome")));
                    dto.setIdLocalEstoque(resultSetValue(resultSet, "id_local"));
                    dto.setLocalEstoque(resultSetValue(resultSet, "local"));
                    dto.setFormaPagamento(resultSetValue(resultSet, "forma_pagamento"));
                    dto.setVendidoEm(resultSetTimestamp(resultSet, "vendido_em"));
                    dto.setDesconto(resultSetDecimal(resultSet, "desconto"));
                    dto.setValorTotal(resultSetDecimal(resultSet, "valor_total"));
                    dto.setSubtotal(dto.getValorTotal().add(dto.getDesconto()));
                    dto.setTipoMovimentacao("SAIDA");
                    dto.setItens(new ArrayList<>());
                    return dto;
                });

                int quantidade = resultSet.getInt("quantidade");
                BigDecimal preco = resultSet.getBigDecimal("preco_venda");
                venda.getItens().add(new ItemVendaResponseDto(
                        resultSet.getInt("fk_produto"),
                        resultSet.getString("produto_nome"),
                        resultSet.getString("categoria"),
                        quantidade,
                        preco,
                        preco.multiply(BigDecimal.valueOf(quantidade))
                ));
            }

            return new ArrayList<>(vendas.values());
        });
    }

    private static <T> T resultSetValue(java.sql.ResultSet resultSet, String coluna) {
        try {
            @SuppressWarnings("unchecked")
            T valor = (T) resultSet.getObject(coluna);
            return valor;
        } catch (java.sql.SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static LocalDateTime resultSetTimestamp(java.sql.ResultSet resultSet, String coluna) {
        try {
            return resultSet.getTimestamp(coluna).toLocalDateTime();
        } catch (java.sql.SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static BigDecimal resultSetDecimal(java.sql.ResultSet resultSet, String coluna) {
        try {
            return resultSet.getBigDecimal(coluna);
        } catch (java.sql.SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static String nomeCompleto(String nome, String sobrenome) {
        return (nome + " " + (sobrenome == null ? "" : sobrenome)).trim();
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
