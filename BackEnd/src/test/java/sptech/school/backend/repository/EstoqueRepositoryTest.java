
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sptech.school.backend.entity.Estoque;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class EstoqueRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private EstoqueRepository estoqueRepository;

    private Estoque criarEstoque() {
        Estoque estoque = new Estoque();
        estoque.setFkLocal(1);
        estoque.setFkProduto(2);
        estoque.setQuantidade(10);
        estoque.setQuantidadeMinima(2);
        return estoque;
    }

    @Test
    void deveListarEstoquePorProduto() {
        Estoque estoque = criarEstoque();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<Estoque>>any(),
                eq(2)
        )).thenReturn(List.of(estoque));

        List<Estoque> resultado = estoqueRepository.listarPorProduto(2);

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getFkProduto());
        assertEquals(10, resultado.get(0).getQuantidade());
    }

    @Test
    void deveAdicionarQuantidadeQuandoEstoqueJaExiste() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt()
        )).thenReturn(1);

        assertDoesNotThrow(() ->
                estoqueRepository.adicionarQuantidade(1, 2, 5)
        );

        Mockito.verify(jdbcTemplate, Mockito.times(1)).update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt()
        );
    }

    @Test
    void deveCadastrarEstoqueQuandoRegistroNaoExiste() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt()
        )).thenReturn(0);

        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt()
        )).thenReturn(0);

        assertDoesNotThrow(() ->
                estoqueRepository.adicionarQuantidade(1, 2, 5)
        );

        Mockito.verify(jdbcTemplate, Mockito.times(2)).update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt()
        );
    }

    @Test
    void deveRemoverQuantidade() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                anyInt()
        )).thenReturn(1);

        boolean resultado =
                estoqueRepository.removerQuantidade(1, 2, 5);

        assertTrue(resultado);
    }

    @Test
    void naoDeveRemoverQuantidadeQuandoEstoqueInsuficiente() {
        Mockito.when(jdbcTemplate.update(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                anyInt()
        )).thenReturn(0);

        boolean resultado =
                estoqueRepository.removerQuantidade(1, 2, 15);

        assertFalse(resultado);
    }
}
