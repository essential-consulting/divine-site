
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;

import sptech.school.backend.dto.venda.TotalPorFuncionarioResponseDto;
import sptech.school.backend.dto.venda.VendaResponseDto;
import sptech.school.backend.entity.ItemVenda;
import sptech.school.backend.entity.Venda;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private VendaRepository vendaRepository;

    private Venda criarVenda() {
        Venda venda = new Venda();
        venda.setValorTotal(new BigDecimal("100.00"));
        venda.setFormaPagamento("PIX");
        venda.setVendidoEm(LocalDateTime.of(2026, 12, 1, 10, 0));
        venda.setFkLocalEstoque(1);
        venda.setDesconto(new BigDecimal("5.00"));
        venda.setFkUsuario(2);
        return venda;
    }

    private ItemVenda criarItemVenda() {
        ItemVenda item = new ItemVenda();
        item.setFkVenda(1);
        item.setFkProduto(2);
        item.setQuantidade(3);
        item.setPrecoVenda(new BigDecimal("20.00"));
        return item;
    }

    private void configurarConsultaTotalPorFuncionario() {
        doAnswer(invocation -> {
            RowMapper<TotalPorFuncionarioResponseDto> mapper =
                    invocation.getArgument(1);

            ResultSet rs = mock(ResultSet.class);

            when(rs.getInt("id_usuario")).thenReturn(1);
            when(rs.getString("nome")).thenReturn("Ana");
            when(rs.getString("sobrenome")).thenReturn("Silva");
            when(rs.getInt("quantidade_vendas")).thenReturn(5);
            when(rs.getBigDecimal("valor_total"))
                    .thenReturn(new BigDecimal("500.00"));

            return List.of(mapper.mapRow(rs, 0));

        }).when(jdbcTemplate).query(
                anyString(),
                Mockito.<RowMapper<TotalPorFuncionarioResponseDto>>any(),
                any(Object[].class)
        );
    }

    private void configurarListagemComErro(ResultSet rs, String colunaComErro)
            throws Exception {

        when(rs.next()).thenReturn(true);
        when(rs.getInt("id")).thenReturn(1);

        doAnswer(invocation -> {
            String coluna = invocation.getArgument(0);

            if (coluna.equals(colunaComErro)) {
                throw new SQLException("Erro simulado");
            }

            switch (coluna) {
                case "id_vendedor":
                    return 2;
                case "nome":
                    return "Ana";
                case "sobrenome":
                    return "Silva";
                case "id_local":
                    return 3;
                case "local":
                    return "Loja";
                default:
                    return null;
            }
        }).when(rs).getObject(anyString());

        lenient().doAnswer(invocation -> {
            String coluna = invocation.getArgument(0);

            if (coluna.equals(colunaComErro)) {
                throw new SQLException("Erro simulado");
            }

            return Timestamp.valueOf(
                    LocalDateTime.of(2026, 12, 1, 10, 0)
            );
        }).when(rs).getTimestamp(anyString());

        lenient().doAnswer(invocation -> {
            String coluna = invocation.getArgument(0);

            if (coluna.equals(colunaComErro)) {
                throw new SQLException("Erro simulado");
            }

            return new BigDecimal("5.00");
        }).when(rs).getBigDecimal(anyString());

        doAnswer(invocation -> {
            ResultSetExtractor<List<VendaResponseDto>> extractor =
                    invocation.getArgument(1);

            return extractor.extractData(rs);

        }).when(jdbcTemplate).query(
                anyString(),
                Mockito.<ResultSetExtractor<List<VendaResponseDto>>>any()
        );
    }

    @Test
    void deveCadastrarVenda() throws Exception {
        Venda venda = criarVenda();

        Connection connection = mock(Connection.class);
        PreparedStatement preparedStatement = mock(PreparedStatement.class);

        when(connection.prepareStatement(
                anyString(),
                eq(Statement.RETURN_GENERATED_KEYS)
        )).thenReturn(preparedStatement);

        doAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder keyHolder = invocation.getArgument(1);

            creator.createPreparedStatement(connection);

            Map<String, Object> chave = new HashMap<>();
            chave.put("id", 1);
            keyHolder.getKeyList().add(chave);

            return 1;
        }).when(jdbcTemplate).update(
                any(PreparedStatementCreator.class),
                any(KeyHolder.class)
        );

        Integer id = vendaRepository.cadastrar(venda);

        assertEquals(1, id);

        verify(preparedStatement).setBigDecimal(1, new BigDecimal("100.00"));
        verify(preparedStatement).setString(2, "PIX");
        verify(preparedStatement).setTimestamp(
                3, Timestamp.valueOf(venda.getVendidoEm())
        );
        verify(preparedStatement).setInt(4, 1);
        verify(preparedStatement).setBigDecimal(5, new BigDecimal("5.00"));
        verify(preparedStatement).setInt(6, 2);
    }

    @Test
    void deveCadastrarItemVenda() throws Exception {
        ItemVenda itemVenda = criarItemVenda();

        Connection connection = mock(Connection.class);
        PreparedStatement preparedStatement = mock(PreparedStatement.class);

        when(connection.prepareStatement(
                anyString(),
                eq(Statement.RETURN_GENERATED_KEYS)
        )).thenReturn(preparedStatement);

        doAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder keyHolder = invocation.getArgument(1);

            creator.createPreparedStatement(connection);

            Map<String, Object> chave = new HashMap<>();
            chave.put("id", 1);
            keyHolder.getKeyList().add(chave);

            return 1;
        }).when(jdbcTemplate).update(
                any(PreparedStatementCreator.class),
                any(KeyHolder.class)
        );

        Integer id = vendaRepository.cadastrarItem(itemVenda);

        assertEquals(1, id);

        verify(preparedStatement).setInt(1, 1);
        verify(preparedStatement).setInt(2, 2);
        verify(preparedStatement).setInt(3, 3);
        verify(preparedStatement).setBigDecimal(4, new BigDecimal("20.00"));
    }

    @Test
    void deveListarVendasComVariosItens() throws Exception {
        ResultSet rs = mock(ResultSet.class);

        when(rs.next()).thenReturn(true, true, false);
        when(rs.getInt("id")).thenReturn(1, 1);

        doAnswer(invocation -> {
            String coluna = invocation.getArgument(0);

            switch (coluna) {
                case "id_vendedor":
                    return 2;
                case "nome":
                    return "Ana";
                case "sobrenome":
                    return "Silva";
                case "id_local":
                    return 3;
                case "local":
                    return "Loja";
                default:
                    return null;
            }
        }).when(rs).getObject(anyString());

        when(rs.getTimestamp("vendido_em"))
                .thenReturn(Timestamp.valueOf(
                        LocalDateTime.of(2026, 12, 1, 10, 0)
                ));

        when(rs.getBigDecimal("desconto"))
                .thenReturn(new BigDecimal("5.00"));
        when(rs.getBigDecimal("valor_total"))
                .thenReturn(new BigDecimal("100.00"));

        when(rs.getInt("quantidade")).thenReturn(2, 3);
        when(rs.getBigDecimal("preco_venda"))
                .thenReturn(new BigDecimal("10.00"), new BigDecimal("20.00"));
        when(rs.getInt("fk_produto")).thenReturn(4, 5);
        when(rs.getString("produto_nome")).thenReturn("Produto A", "Produto B");
        when(rs.getString("categoria")).thenReturn("Alimento", "Bebida");

        doAnswer(invocation -> {
            ResultSetExtractor<List<VendaResponseDto>> extractor =
                    invocation.getArgument(1);

            return extractor.extractData(rs);

        }).when(jdbcTemplate).query(
                anyString(),
                Mockito.<ResultSetExtractor<List<VendaResponseDto>>>any()
        );

        List<VendaResponseDto> resultado = vendaRepository.listar();

        assertEquals(1, resultado.size());
        assertEquals(1, resultado.get(0).getId());
        assertEquals("Ana Silva", resultado.get(0).getVendedor());
        assertEquals(2, resultado.get(0).getItens().size());
        assertEquals(new BigDecimal("105.00"), resultado.get(0).getSubtotal());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremVendas() throws Exception {
        ResultSet rs = mock(ResultSet.class);

        when(rs.next()).thenReturn(false);

        doAnswer(invocation -> {
            ResultSetExtractor<List<VendaResponseDto>> extractor =
                    invocation.getArgument(1);

            return extractor.extractData(rs);

        }).when(jdbcTemplate).query(
                anyString(),
                Mockito.<ResultSetExtractor<List<VendaResponseDto>>>any()
        );

        List<VendaResponseDto> resultado = vendaRepository.listar();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveLancarExcecaoQuandoFalharAoBuscarValorDoResultSet()
            throws Exception {

        ResultSet rs = mock(ResultSet.class);

        configurarListagemComErro(rs, "id_vendedor");

        assertThrows(
                IllegalStateException.class,
                () -> vendaRepository.listar()
        );
    }

    @Test
    void deveLancarExcecaoQuandoFalharAoBuscarDataDoResultSet()
            throws Exception {

        ResultSet rs = mock(ResultSet.class);

        configurarListagemComErro(rs, "vendido_em");

        assertThrows(
                IllegalStateException.class,
                () -> vendaRepository.listar()
        );
    }

    @Test
    void deveLancarExcecaoQuandoFalharAoBuscarDecimalDoResultSet()
            throws Exception {

        ResultSet rs = mock(ResultSet.class);

        configurarListagemComErro(rs, "desconto");

        assertThrows(
                IllegalStateException.class,
                () -> vendaRepository.listar()
        );
    }

    @Test
    void deveListarVendaComSobrenomeNulo() throws Exception {
        ResultSet rs = mock(ResultSet.class);

        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id")).thenReturn(1);

        doAnswer(invocation -> {
            String coluna = invocation.getArgument(0);

            switch (coluna) {
                case "id_vendedor":
                    return 2;
                case "nome":
                    return "Ana";
                case "sobrenome":
                    return null;
                case "id_local":
                    return 3;
                case "local":
                    return "Loja";
                case "forma_pagamento":
                    return "PIX";
                default:
                    return null;
            }
        }).when(rs).getObject(anyString());

        when(rs.getTimestamp("vendido_em"))
                .thenReturn(Timestamp.valueOf(
                        LocalDateTime.of(2026, 12, 1, 10, 0)
                ));

        when(rs.getBigDecimal("desconto"))
                .thenReturn(new BigDecimal("5.00"));

        when(rs.getBigDecimal("valor_total"))
                .thenReturn(new BigDecimal("100.00"));

        when(rs.getInt("quantidade")).thenReturn(2);
        when(rs.getBigDecimal("preco_venda"))
                .thenReturn(new BigDecimal("10.00"));
        when(rs.getInt("fk_produto")).thenReturn(4);
        when(rs.getString("produto_nome")).thenReturn("Produto A");
        when(rs.getString("categoria")).thenReturn("Alimento");

        doAnswer(invocation -> {
            ResultSetExtractor<List<VendaResponseDto>> extractor =
                    invocation.getArgument(1);

            return extractor.extractData(rs);

        }).when(jdbcTemplate).query(
                anyString(),
                Mockito.<ResultSetExtractor<List<VendaResponseDto>>>any()
        );

        List<VendaResponseDto> resultado = vendaRepository.listar();

        assertEquals(1, resultado.size());
        assertEquals("Ana", resultado.get(0).getVendedor());
    }

    @Test
    void deveSomarProdutosVendidos() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 6, 0, 0);

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                any(Object[].class)
        )).thenReturn(10);

        Integer resultado = vendaRepository.somarProdutosVendidos(inicio, fim);

        assertEquals(10, resultado);
    }

    @Test
    void deveContarVendas() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 6, 0, 0);

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                any(Object[].class)
        )).thenReturn(5);

        Integer resultado = vendaRepository.contarVendas(inicio, fim);

        assertEquals(5, resultado);
    }

    @Test
    void deveSomarValorVendido() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 6, 0, 0);

        BigDecimal valorEsperado = new BigDecimal("500.00");

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(BigDecimal.class),
                any(Object[].class)
        )).thenReturn(valorEsperado);

        BigDecimal resultado = vendaRepository.somarValorVendido(inicio, fim);

        assertEquals(valorEsperado, resultado);
    }

    @Test
    void deveBuscarTotalPorFuncionarioComPeriodo() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 6, 0, 0);

        configurarConsultaTotalPorFuncionario();

        List<TotalPorFuncionarioResponseDto> resultado =
                vendaRepository.totalPorFuncionario(inicio, fim);

        assertEquals(1, resultado.size());
        assertNotNull(resultado.get(0));
    }

    @Test
    void deveBuscarTotalPorFuncionarioSemPeriodo() {
        configurarConsultaTotalPorFuncionario();

        List<TotalPorFuncionarioResponseDto> resultado =
                vendaRepository.totalPorFuncionario(null, null);

        assertEquals(1, resultado.size());
        assertNotNull(resultado.get(0));
    }

    @Test
    void deveBuscarTotalPorFuncionarioComApenasDataInicio() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);

        configurarConsultaTotalPorFuncionario();

        List<TotalPorFuncionarioResponseDto> resultado =
                vendaRepository.totalPorFuncionario(inicio, null);

        assertEquals(1, resultado.size());
        assertNotNull(resultado.get(0));
    }
}
