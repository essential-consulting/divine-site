
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;
import sptech.school.backend.entity.Movimentacao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimentacaoRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private MovimentacaoRepository movimentacaoRepository;

    private Movimentacao criarMovimentacao() {
        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setTipo("ENTRADA");
        movimentacao.setQuantidade(10);
        movimentacao.setCadastradoEm(
                LocalDateTime.of(2026, 12, 5, 10, 0)
        );
        movimentacao.setFkProduto(1);
        movimentacao.setFkUsuario(2);
        movimentacao.setFkOrigem(null);
        movimentacao.setFkDestino(3);
        movimentacao.setFkVenda(null);
        return movimentacao;
    }

    @Test
    void deveCadastrarMovimentacao() throws Exception {
        Movimentacao movimentacao = criarMovimentacao();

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

        Integer resultado = movimentacaoRepository.cadastrar(movimentacao);

        assertEquals(1, resultado);

        verify(preparedStatement).setString(1, "ENTRADA");
        verify(preparedStatement).setInt(2, 10);
        verify(preparedStatement).setTimestamp(
                3,
                Timestamp.valueOf(movimentacao.getCadastradoEm())
        );
        verify(preparedStatement).setInt(4, 1);
        verify(preparedStatement).setInt(5, 2);
        verify(preparedStatement).setObject(6, null, Types.INTEGER);
        verify(preparedStatement).setObject(7, 3, Types.INTEGER);
        verify(preparedStatement).setObject(8, null, Types.INTEGER);
    }

    @Test
    void deveCadastrarMovimentacaoComTodosOsRelacionamentos() throws Exception {
        Movimentacao movimentacao = criarMovimentacao();
        movimentacao.setFkOrigem(4);
        movimentacao.setFkDestino(5);
        movimentacao.setFkVenda(6);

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
            chave.put("id", 2);
            keyHolder.getKeyList().add(chave);

            return 1;
        }).when(jdbcTemplate).update(
                any(PreparedStatementCreator.class),
                any(KeyHolder.class)
        );

        Integer resultado = movimentacaoRepository.cadastrar(movimentacao);

        assertEquals(2, resultado);

        verify(preparedStatement).setObject(6, 4, Types.INTEGER);
        verify(preparedStatement).setObject(7, 5, Types.INTEGER);
        verify(preparedStatement).setObject(8, 6, Types.INTEGER);
    }
}
