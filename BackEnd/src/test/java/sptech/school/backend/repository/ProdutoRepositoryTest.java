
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

import sptech.school.backend.entity.Produto;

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
class ProdutoRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private ProdutoRepository produtoRepository;

    private Produto criarProduto() {
        Produto produto = new Produto();
        produto.setId(1);
        produto.setNome("Caderno");
        produto.setPrecoVenda(25.50);
        produto.setCategoria("Papelaria");
        produto.setQuantidadeEstoque(10);
        produto.setEstoqueMinimo(2);
        produto.setTipoAcesso("LOJA");
        produto.setImagemUrl(null);
        return produto;
    }

    @Test
    void deveListarProdutos() {
        Produto produto = criarProduto();

        when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Produto>>any()
        )).thenReturn(List.of(produto));

        List<Produto> resultado = produtoRepository.listar();

        assertEquals(1, resultado.size());
        assertEquals("Caderno", resultado.get(0).getNome());
    }

    @Test
    void deveBuscarProdutoPorId() {
        Produto produto = criarProduto();

        when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Produto>>any(),
                eq(1)
        )).thenReturn(List.of(produto));

        Optional<Produto> resultado = produtoRepository.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getId());
    }

    @Test
    void deveRetornarVazioQuandoProdutoNaoExistir() {
        when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Produto>>any(),
                eq(99)
        )).thenReturn(List.of());

        Optional<Produto> resultado = produtoRepository.buscarPorId(99);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarProdutoPorNome() {
        Produto produto = criarProduto();

        when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Produto>>any(),
                eq("%caderno%")
        )).thenReturn(List.of(produto));

        List<Produto> resultado =
                produtoRepository.buscarPorNome(" caderno ");

        assertEquals(1, resultado.size());
        assertEquals("Caderno", resultado.get(0).getNome());
    }

    @Test
    void deveRetornarListaVaziaQuandoNomeNaoExistir() {
        when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Produto>>any(),
                eq("%inexistente%")
        )).thenReturn(List.of());

        List<Produto> resultado =
                produtoRepository.buscarPorNome("inexistente");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCadastrarProduto() throws Exception {
        Produto produto = criarProduto();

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

        Integer resultado = produtoRepository.cadastrar(produto);

        assertEquals(1, resultado);

        verify(preparedStatement).setString(1, "Caderno");
        verify(preparedStatement).setDouble(2, 25.50);
        verify(preparedStatement).setString(3, "Papelaria");
        verify(preparedStatement).setInt(4, 10);
        verify(preparedStatement).setInt(5, 2);
        verify(preparedStatement).setString(6, "LOJA");
        verify(preparedStatement).setString(7, null);
    }

    @Test
    void deveAtualizarProduto() {
        Produto produto = criarProduto();

        when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(1);

        boolean resultado = produtoRepository.atualizar(produto);

        assertTrue(resultado);
    }

    @Test
    void naoDeveAtualizarProdutoInexistente() {
        Produto produto = criarProduto();

        when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(0);

        boolean resultado = produtoRepository.atualizar(produto);

        assertFalse(resultado);
    }

    @Test
    void deveVerificarQueProdutoPossuiVinculos() {
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Boolean.class),
                eq(1),
                eq(1),
                eq(1)
        )).thenReturn(true);

        boolean resultado = produtoRepository.possuiVinculos(1);

        assertTrue(resultado);
    }

    @Test
    void deveVerificarQueProdutoNaoPossuiVinculos() {
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Boolean.class),
                eq(99),
                eq(99),
                eq(99)
        )).thenReturn(false);

        boolean resultado = produtoRepository.possuiVinculos(99);

        assertFalse(resultado);
    }

    @Test
    void deveRetornarFalsoQuandoConsultaDeVinculosRetornarNulo() {
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Boolean.class),
                eq(99),
                eq(99),
                eq(99)
        )).thenReturn(null);

        boolean resultado = produtoRepository.possuiVinculos(99);

        assertFalse(resultado);
    }

    @Test
    void deveSincronizarEstoqueDoProduto() {
        when(jdbcTemplate.update(anyString(), eq(1))).thenReturn(1);

        assertDoesNotThrow(() -> produtoRepository.sincronizarEstoque(1));

        verify(jdbcTemplate).update(anyString(), eq(1));
    }

    @Test
    void deveExcluirProduto() {
        when(jdbcTemplate.update(anyString(), anyInt())).thenReturn(1);

        boolean resultado = produtoRepository.excluir(1);

        assertTrue(resultado);
    }

    @Test
    void naoDeveExcluirProdutoInexistente() {
        when(jdbcTemplate.update(anyString(), anyInt())).thenReturn(0);

        boolean resultado = produtoRepository.excluir(99);

        assertFalse(resultado);
    }
}
