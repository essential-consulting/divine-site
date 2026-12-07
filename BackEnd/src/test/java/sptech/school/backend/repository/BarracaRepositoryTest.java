
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;
import sptech.school.backend.entity.Barraca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BarracaRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private BarracaRepository barracaRepository;

    private Barraca criarBarraca() {
        Barraca barraca = new Barraca();
        barraca.setId(1);
        barraca.setNome("Barraca de Lanches");
        barraca.setResponsavel("Maria");
        barraca.setStatus("ATIVA");
        barraca.setObservacao("Funcionamento normal");
        return barraca;
    }

    @Test
    void deveListarBarracas() {
        Barraca barraca = criarBarraca();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Barraca>>any()
        )).thenReturn(List.of(barraca));

        List<Barraca> resultado = barracaRepository.listar();

        assertEquals(1, resultado.size());
        assertEquals("Barraca de Lanches", resultado.get(0).getNome());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremBarracas() {
        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Barraca>>any()
        )).thenReturn(List.of());

        List<Barraca> resultado = barracaRepository.listar();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarBarracaPorId() {
        Barraca barraca = criarBarraca();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Barraca>>any(),
                eq(1)
        )).thenReturn(List.of(barraca));

        Optional<Barraca> resultado = barracaRepository.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getId());
    }

    @Test
    void deveRetornarVazioQuandoBarracaNaoExistirPorId() {
        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Barraca>>any(),
                eq(99)
        )).thenReturn(List.of());

        Optional<Barraca> resultado = barracaRepository.buscarPorId(99);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarBarracaPorNome() {
        Barraca barraca = criarBarraca();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Barraca>>any(),
                eq("Barraca de Lanches")
        )).thenReturn(List.of(barraca));

        Optional<Barraca> resultado =
                barracaRepository.buscarPorNome("Barraca de Lanches");

        assertTrue(resultado.isPresent());
        assertEquals("Barraca de Lanches", resultado.get().getNome());
    }

    @Test
    void deveRetornarVazioQuandoBarracaNaoExistirPorNome() {
        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Barraca>>any(),
                eq("Inexistente")
        )).thenReturn(List.of());

        Optional<Barraca> resultado =
                barracaRepository.buscarPorNome("Inexistente");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCadastrarBarraca() throws Exception {
        Barraca barraca = criarBarraca();

        Connection connection = mock(Connection.class);
        PreparedStatement preparedStatement = mock(PreparedStatement.class);

        Mockito.when(connection.prepareStatement(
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

        Integer resultado = barracaRepository.cadastrar(barraca);

        assertEquals(1, resultado);

        verify(preparedStatement).setString(1, "Barraca de Lanches");
        verify(preparedStatement).setString(2, "Maria");
        verify(preparedStatement).setString(3, "ATIVA");
        verify(preparedStatement).setString(4, "Funcionamento normal");
    }

    @Test
    void deveAtualizarBarraca() {
        Barraca barraca = criarBarraca();

        Mockito.when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(1);

        boolean resultado = barracaRepository.atualizar(barraca);

        assertTrue(resultado);
    }

    @Test
    void naoDeveAtualizarBarracaInexistente() {
        Barraca barraca = criarBarraca();

        Mockito.when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(0);

        boolean resultado = barracaRepository.atualizar(barraca);

        assertFalse(resultado);
    }

    @Test
    void deveExcluirBarraca() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt()
        )).thenReturn(1);

        boolean resultado = barracaRepository.excluir(1);

        assertTrue(resultado);
    }

    @Test
    void naoDeveExcluirBarracaInexistente() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt()
        )).thenReturn(0);

        boolean resultado = barracaRepository.excluir(99);

        assertFalse(resultado);
    }
}
