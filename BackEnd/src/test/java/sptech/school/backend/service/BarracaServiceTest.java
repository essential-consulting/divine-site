
package sptech.school.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import sptech.school.backend.dto.barraca.BarracaRequestDto;
import sptech.school.backend.dto.barraca.BarracaResponseDto;
import sptech.school.backend.entity.Barraca;
import sptech.school.backend.exception.BarracaNaoEncontradaException;
import sptech.school.backend.repository.BarracaRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BarracaServiceTest {

    @Mock
    private BarracaRepository barracaRepository;

    @InjectMocks
    private BarracaService barracaService;

    private Barraca criarBarraca() {
        return new Barraca(
                1,
                "Barraca Central",
                "João",
                "ATIVA",
                "Observação"
        );
    }

    private BarracaRequestDto criarDto() {
        BarracaRequestDto dto = new BarracaRequestDto();
        dto.setNome("Barraca Central");
        dto.setResponsavel("João");
        dto.setStatus("ATIVA");
        dto.setObservacao("Observação");
        return dto;
    }

    @Test
    void deveListarBarracas() {
        when(barracaRepository.listar()).thenReturn(List.of(criarBarraca()));

        List<BarracaResponseDto> resultado = barracaService.listar();

        assertEquals(1, resultado.size());
        assertEquals("Barraca Central", resultado.get(0).getNome());
        verify(barracaRepository).listar();
    }

    @Test
    void deveRetornarListaVazia() {
        when(barracaRepository.listar()).thenReturn(List.of());

        List<BarracaResponseDto> resultado = barracaService.listar();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarBarracaPorId() {
        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarBarraca()));

        BarracaResponseDto resultado = barracaService.buscarPorId(1);

        assertEquals(1, resultado.getId());
        assertEquals("Barraca Central", resultado.getNome());
    }

    @Test
    void deveLancarExcecaoQuandoBarracaNaoForEncontradaNaBusca() {
        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                BarracaNaoEncontradaException.class,
                () -> barracaService.buscarPorId(1)
        );
    }

    @Test
    void deveCadastrarBarraca() {
        BarracaRequestDto dto = criarDto();

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.empty());

        when(barracaRepository.cadastrar(any(Barraca.class)))
                .thenReturn(10);

        BarracaResponseDto resultado = barracaService.cadastrar(dto);

        assertEquals(10, resultado.getId());
        assertEquals("Barraca Central", resultado.getNome());
        assertEquals("João", resultado.getResponsavel());
        assertEquals("ATIVA", resultado.getStatus());

        verify(barracaRepository).cadastrar(any(Barraca.class));
    }

    @Test
    void deveCadastrarBarracaComStatusNuloComoAtiva() {
        BarracaRequestDto dto = criarDto();
        dto.setStatus(null);

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.empty());

        when(barracaRepository.cadastrar(any(Barraca.class)))
                .thenReturn(2);

        BarracaResponseDto resultado = barracaService.cadastrar(dto);

        assertEquals("ATIVA", resultado.getStatus());
    }

    @Test
    void deveCadastrarBarracaComStatusVazioComoAtiva() {
        BarracaRequestDto dto = criarDto();
        dto.setStatus("   ");

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.empty());

        when(barracaRepository.cadastrar(any(Barraca.class)))
                .thenReturn(3);

        BarracaResponseDto resultado = barracaService.cadastrar(dto);

        assertEquals("ATIVA", resultado.getStatus());
    }

    @Test
    void deveNormalizarStatusParaMaiusculo() {
        BarracaRequestDto dto = criarDto();
        dto.setStatus(" inativa ");

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.empty());

        when(barracaRepository.cadastrar(any(Barraca.class)))
                .thenReturn(4);

        BarracaResponseDto resultado = barracaService.cadastrar(dto);

        assertEquals("INATIVA", resultado.getStatus());
    }

    @Test
    void deveLancarExcecaoQuandoNomeJaEstiverCadastrado() {
        BarracaRequestDto dto = criarDto();

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.of(criarBarraca()));

        assertThrows(
                IllegalArgumentException.class,
                () -> barracaService.cadastrar(dto)
        );

        verify(barracaRepository, never()).cadastrar(any(Barraca.class));
    }

    @Test
    void deveLancarExcecaoQuandoStatusForInvalido() {
        BarracaRequestDto dto = criarDto();
        dto.setStatus("PENDENTE");

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> barracaService.cadastrar(dto)
        );

        verify(barracaRepository, never()).cadastrar(any(Barraca.class));
    }

    @Test
    void deveAtualizarBarraca() {
        Barraca existente = criarBarraca();
        BarracaRequestDto dto = criarDto();
        dto.setNome("Barraca Nova");
        dto.setResponsavel("Maria");
        dto.setStatus("INATIVA");

        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.of(existente));

        when(barracaRepository.buscarPorNome("Barraca Nova"))
                .thenReturn(Optional.empty());

        when(barracaRepository.atualizar(any(Barraca.class)))
                .thenReturn(true);

        BarracaResponseDto resultado = barracaService.atualizar(1, dto);

        assertEquals("Barraca Nova", resultado.getNome());
        assertEquals("Maria", resultado.getResponsavel());
        assertEquals("INATIVA", resultado.getStatus());

        verify(barracaRepository).atualizar(any(Barraca.class));
    }

    @Test
    void devePermitirManterMesmoNomeAoAtualizar() {
        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarBarraca()));

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.of(criarBarraca()));

        when(barracaRepository.atualizar(any(Barraca.class)))
                .thenReturn(true);

        BarracaResponseDto resultado =
                barracaService.atualizar(1, criarDto());

        assertEquals("Barraca Central", resultado.getNome());
    }

    @Test
    void deveLancarExcecaoQuandoBarracaNaoExistirNaAtualizacao() {
        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                BarracaNaoEncontradaException.class,
                () -> barracaService.atualizar(1, criarDto())
        );

        verify(barracaRepository, never()).atualizar(any(Barraca.class));
    }

    @Test
    void deveLancarExcecaoQuandoNomeJaPertencerAOutraBarraca() {
        Barraca outra = new Barraca(
                2,
                "Barraca Central",
                "Maria",
                "ATIVA",
                null
        );

        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarBarraca()));

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.of(outra));

        assertThrows(
                IllegalArgumentException.class,
                () -> barracaService.atualizar(1, criarDto())
        );

        verify(barracaRepository, never()).atualizar(any(Barraca.class));
    }

    @Test
    void deveLancarExcecaoQuandoAtualizacaoFalhar() {
        when(barracaRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarBarraca()));

        when(barracaRepository.buscarPorNome("Barraca Central"))
                .thenReturn(Optional.empty());

        when(barracaRepository.atualizar(any(Barraca.class)))
                .thenReturn(false);

        assertThrows(
                BarracaNaoEncontradaException.class,
                () -> barracaService.atualizar(1, criarDto())
        );
    }

    @Test
    void deveExcluirBarraca() {
        when(barracaRepository.excluir(1)).thenReturn(true);

        assertDoesNotThrow(() -> barracaService.excluir(1));

        verify(barracaRepository).excluir(1);
    }

    @Test
    void deveLancarExcecaoQuandoBarracaNaoExistirNaExclusao() {
        when(barracaRepository.excluir(1)).thenReturn(false);

        assertThrows(
                BarracaNaoEncontradaException.class,
                () -> barracaService.excluir(1)
        );
    }
}

