
package sptech.school.backend.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sptech.school.backend.entity.LocalEstoque;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LocalEstoqueRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private LocalEstoqueRepository localEstoqueRepository;

    private LocalEstoque criarLocalEstoque() {
        LocalEstoque local = new LocalEstoque();
        local.setId(1);
        local.setTipo("LOJA");
        local.setRua("Rua das Flores");
        local.setBairro("Centro");
        return local;
    }

    @Test
    void deveListarLocaisEstoque() {
        LocalEstoque local = criarLocalEstoque();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<LocalEstoque>>any()
        )).thenReturn(List.of(local));

        List<LocalEstoque> resultado = localEstoqueRepository.listar();

        assertEquals(1, resultado.size());
        assertEquals(1, resultado.get(0).getId());
        assertEquals("LOJA", resultado.get(0).getTipo());
        assertEquals("Rua das Flores", resultado.get(0).getRua());
        assertEquals("Centro", resultado.get(0).getBairro());
    }

    @Test
    void deveBuscarLocalEstoquePorId() {
        LocalEstoque local = criarLocalEstoque();

        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<LocalEstoque>>any(),
                eq(1)
        )).thenReturn(List.of(local));

        Optional<LocalEstoque> resultado =
                localEstoqueRepository.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getId());
        assertEquals("LOJA", resultado.get().getTipo());
        assertEquals("Rua das Flores", resultado.get().getRua());
        assertEquals("Centro", resultado.get().getBairro());
    }

    @Test
    void deveRetornarVazioQuandoLocalEstoqueNaoExistir() {
        Mockito.when(jdbcTemplate.query(
                anyString(),
                Mockito.<RowMapper<LocalEstoque>>any(),
                eq(99)
        )).thenReturn(List.of());

        Optional<LocalEstoque> resultado =
                localEstoqueRepository.buscarPorId(99);

        assertTrue(resultado.isEmpty());
    }
}
