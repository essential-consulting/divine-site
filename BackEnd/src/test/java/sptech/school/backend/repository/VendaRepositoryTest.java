
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.KeyHolder;

import sptech.school.backend.dto.venda.TotalPorFuncionarioResponseDto;
import sptech.school.backend.entity.ItemVenda;
import sptech.school.backend.entity.Venda;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private VendaRepository vendaRepository;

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

    @Test
    void deveCadastrarVenda() {
        Venda venda = new Venda();

        when(jdbcTemplate.update(
                any(org.springframework.jdbc.core.PreparedStatementCreator.class),
                any(KeyHolder.class)
        )).thenAnswer(invocation -> {
            KeyHolder keyHolder = invocation.getArgument(1);
            keyHolder.getKeyList().add(
                    java.util.Map.of("GENERATED_KEY", 1)
            );
            return 1;
        });

        Integer id = vendaRepository.cadastrar(venda);

        assertNotNull(id);
        assertEquals(1, id);
    }

    @Test
    void deveCadastrarItemVenda() {
        ItemVenda itemVenda = new ItemVenda();

        when(jdbcTemplate.update(
                any(org.springframework.jdbc.core.PreparedStatementCreator.class),
                any(KeyHolder.class)
        )).thenAnswer(invocation -> {
            KeyHolder keyHolder = invocation.getArgument(1);
            keyHolder.getKeyList().add(
                    java.util.Map.of("GENERATED_KEY", 1)
            );
            return 1;
        });

        Integer id = vendaRepository.cadastrarItem(itemVenda);

        assertNotNull(id);
        assertEquals(1, id);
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
