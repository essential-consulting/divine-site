
package sptech.school.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import sptech.school.backend.dto.venda.ItemVendaRequestDto;
import sptech.school.backend.dto.venda.TotalMensalResponseDto;
import sptech.school.backend.dto.venda.TotalPorFuncionarioResponseDto;
import sptech.school.backend.dto.venda.VendaRequestDto;
import sptech.school.backend.dto.venda.VendaResponseDto;
import sptech.school.backend.entity.ItemVenda;
import sptech.school.backend.entity.LocalEstoque;
import sptech.school.backend.entity.Movimentacao;
import sptech.school.backend.entity.Produto;
import sptech.school.backend.entity.Usuario;
import sptech.school.backend.entity.Venda;
import sptech.school.backend.exception.EstoqueInsuficienteException;
import sptech.school.backend.exception.LocalEstoqueNaoEncontradoException;
import sptech.school.backend.exception.ProdutoNaoEncontradoException;
import sptech.school.backend.exception.RegraNegocioException;
import sptech.school.backend.repository.EstoqueRepository;
import sptech.school.backend.repository.LocalEstoqueRepository;
import sptech.school.backend.repository.MovimentacaoRepository;
import sptech.school.backend.repository.ProdutoRepository;
import sptech.school.backend.repository.VendaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private LocalEstoqueRepository localEstoqueRepository;

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @InjectMocks
    private VendaService vendaService;

    private LocalEstoque criarLocal() {
        LocalEstoque local = new LocalEstoque();
        local.setId(1);
        local.setTipo("LOJA");
        local.setRua("Rua A");
        local.setBairro("Centro");
        return local;
    }

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(10);
        usuario.setNome("Ana");
        usuario.setSobrenome("Silva");
        return usuario;
    }

    private Produto criarProduto(Integer id, String nome, Double preco) {
        return new Produto(
                id,
                nome,
                preco,
                "ROUPAS",
                10,
                2,
                "LOJA",
                null
        );
    }

    private ItemVendaRequestDto criarItem(Integer idProduto, Integer quantidade) {
        ItemVendaRequestDto item = new ItemVendaRequestDto();
        item.setFkProduto(idProduto);
        item.setQuantidade(quantidade);
        return item;
    }

    private VendaRequestDto criarVendaRequest(
            Integer idLocal,
            String formaPagamento,
            BigDecimal desconto,
            List<ItemVendaRequestDto> itens
    ) {
        VendaRequestDto dto = new VendaRequestDto();
        dto.setFkLocalEstoque(idLocal);
        dto.setFormaPagamento(formaPagamento);
        dto.setDesconto(desconto);
        dto.setItens(itens);
        return dto;
    }

    @Test
    void registrarDeveLancarExcecaoQuandoLocalNaoExistir() {
        VendaRequestDto dto = criarVendaRequest(
                1, "PIX", null, List.of(criarItem(1, 2))
        );

        when(localEstoqueRepository.buscarPorId(1)).thenReturn(Optional.empty());

        assertThrows(
                LocalEstoqueNaoEncontradoException.class,
                () -> vendaService.registrar(dto, criarUsuario())
        );

        verifyNoInteractions(produtoRepository);
        verifyNoInteractions(vendaRepository);
    }

    @Test
    void registrarDeveLancarExcecaoQuandoProdutoNaoExistir() {
        VendaRequestDto dto = criarVendaRequest(
                1, "PIX", null, List.of(criarItem(99, 2))
        );

        when(localEstoqueRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarLocal()));
        when(produtoRepository.buscarPorId(99)).thenReturn(Optional.empty());

        assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> vendaService.registrar(dto, criarUsuario())
        );

        verifyNoInteractions(vendaRepository);
        verifyNoInteractions(estoqueRepository);
    }

    @Test
    void registrarDeveLancarExcecaoQuandoDescontoForMaiorQueSubtotal() {
        VendaRequestDto dto = criarVendaRequest(
                1,
                "PIX",
                new BigDecimal("30.00"),
                List.of(criarItem(1, 2))
        );

        when(localEstoqueRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarLocal()));
        when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto(1, "Camisa", 10.0)));

        assertThrows(
                RegraNegocioException.class,
                () -> vendaService.registrar(dto, criarUsuario())
        );

        verifyNoInteractions(vendaRepository);
        verifyNoInteractions(estoqueRepository);
    }

    @Test
    void registrarDeveLancarExcecaoQuandoEstoqueForInsuficiente() {
        VendaRequestDto dto = criarVendaRequest(
                1, "PIX", null, List.of(criarItem(1, 2))
        );

        when(localEstoqueRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarLocal()));
        when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto(1, "Camisa", 10.0)));
        when(vendaRepository.cadastrar(any(Venda.class))).thenReturn(50);
        when(estoqueRepository.removerQuantidade(1, 1, 2)).thenReturn(false);

        assertThrows(
                EstoqueInsuficienteException.class,
                () -> vendaService.registrar(dto, criarUsuario())
        );

        verify(vendaRepository).cadastrar(any(Venda.class));
        verify(vendaRepository, never()).cadastrarItem(any(ItemVenda.class));
        verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void registrarDeveCadastrarVendaComDescontoNulo() {
        VendaRequestDto dto = criarVendaRequest(
                1, "DINHEIRO", null, List.of(criarItem(1, 2))
        );

        when(localEstoqueRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarLocal()));
        when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto(1, "Camisa", 10.0)));
        when(vendaRepository.cadastrar(any(Venda.class))).thenReturn(50);
        when(estoqueRepository.removerQuantidade(1, 1, 2)).thenReturn(true);

        VendaResponseDto resposta = vendaService.registrar(dto, criarUsuario());

        assertEquals(50, resposta.getId());
        assertEquals("Ana Silva", resposta.getVendedor());
        assertEquals(new BigDecimal("20.00"), resposta.getSubtotal());
        assertEquals(BigDecimal.ZERO, resposta.getDesconto());
        assertEquals(new BigDecimal("20.00"), resposta.getValorTotal());
        assertEquals("SAIDA", resposta.getTipoMovimentacao());
        assertEquals(1, resposta.getItens().size());

        verify(vendaRepository).cadastrar(any(Venda.class));
        verify(vendaRepository).cadastrarItem(any(ItemVenda.class));
        verify(movimentacaoRepository).cadastrar(any(Movimentacao.class));
    }

    @Test
    void registrarDeveCalcularValoresEArredondarPrecoCorretamente() {
        VendaRequestDto dto = criarVendaRequest(
                1,
                "CARTAO_CREDITO",
                new BigDecimal("2.00"),
                List.of(
                        criarItem(1, 2),
                        criarItem(2, 3)
                )
        );

        when(localEstoqueRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarLocal()));
        when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto(1, "Camisa", 10.005)));
        when(produtoRepository.buscarPorId(2))
                .thenReturn(Optional.of(criarProduto(2, "Calça", 5.0)));
        when(vendaRepository.cadastrar(any(Venda.class))).thenReturn(50);
        when(estoqueRepository.removerQuantidade(1, 1, 2)).thenReturn(true);
        when(estoqueRepository.removerQuantidade(1, 2, 3)).thenReturn(true);

        VendaResponseDto resposta = vendaService.registrar(dto, criarUsuario());

        assertEquals(new BigDecimal("35.02"), resposta.getSubtotal());
        assertEquals(new BigDecimal("2.00"), resposta.getDesconto());
        assertEquals(new BigDecimal("33.02"), resposta.getValorTotal());
        assertEquals(2, resposta.getItens().size());
        assertEquals(new BigDecimal("10.01"), resposta.getItens().get(0).getPrecoUnitario());

        ArgumentCaptor<Venda> vendaCaptor = ArgumentCaptor.forClass(Venda.class);
        verify(vendaRepository).cadastrar(vendaCaptor.capture());

        assertEquals(new BigDecimal("33.02"), vendaCaptor.getValue().getValorTotal());
        assertEquals(new BigDecimal("2.00"), vendaCaptor.getValue().getDesconto());
        assertEquals(1, vendaCaptor.getValue().getFkLocalEstoque());
        assertEquals(10, vendaCaptor.getValue().getFkUsuario());

        ArgumentCaptor<ItemVenda> itemCaptor = ArgumentCaptor.forClass(ItemVenda.class);
        verify(vendaRepository, times(2)).cadastrarItem(itemCaptor.capture());

        List<ItemVenda> itensCadastrados = itemCaptor.getAllValues();

        assertEquals(50, itensCadastrados.get(0).getFkVenda());
        assertEquals(1, itensCadastrados.get(0).getFkProduto());
        assertEquals(2, itensCadastrados.get(0).getQuantidade());
        assertEquals(new BigDecimal("10.01"), itensCadastrados.get(0).getPrecoVenda());

        ArgumentCaptor<Movimentacao> movimentacaoCaptor =
                ArgumentCaptor.forClass(Movimentacao.class);

        verify(movimentacaoRepository, times(2))
                .cadastrar(movimentacaoCaptor.capture());

        Movimentacao movimentacao = movimentacaoCaptor.getAllValues().get(0);

        assertEquals("SAIDA", movimentacao.getTipo());
        assertEquals(2, movimentacao.getQuantidade());
        assertEquals(1, movimentacao.getFkProduto());
        assertEquals(10, movimentacao.getFkUsuario());
        assertEquals(1, movimentacao.getFkOrigem());
        assertNull(movimentacao.getFkDestino());
        assertEquals(50, movimentacao.getFkVenda());
    }

    @Test
    void totalMensalDeveUsarMesEAnoAtuaisQuandoForemNulos() {
        YearMonth atual = YearMonth.now();
        LocalDateTime inicio = atual.atDay(1).atStartOfDay();
        LocalDateTime fim = atual.plusMonths(1).atDay(1).atStartOfDay();

        when(vendaRepository.somarProdutosVendidos(inicio, fim)).thenReturn(10);
        when(vendaRepository.contarVendas(inicio, fim)).thenReturn(5);
        when(vendaRepository.somarValorVendido(inicio, fim))
                .thenReturn(new BigDecimal("500.00"));

        TotalMensalResponseDto resposta = vendaService.totalMensal(null, null);

        assertEquals(atual.getMonthValue(), resposta.getMes());
        assertEquals(atual.getYear(), resposta.getAno());
        assertEquals(10, resposta.getQuantidadeProdutosVendidos());
        assertEquals(5, resposta.getQuantidadeVendas());
        assertEquals(new BigDecimal("500.00"), resposta.getValorTotal());

        verify(vendaRepository).somarProdutosVendidos(inicio, fim);
        verify(vendaRepository).contarVendas(inicio, fim);
        verify(vendaRepository).somarValorVendido(inicio, fim);
    }

    @Test
    void totalMensalDeveUsarAnoAtualQuandoAnoForNulo() {
        int anoAtual = Year.now().getValue();
        YearMonth periodo = YearMonth.of(anoAtual, 3);
        LocalDateTime inicio = periodo.atDay(1).atStartOfDay();
        LocalDateTime fim = periodo.plusMonths(1).atDay(1).atStartOfDay();

        when(vendaRepository.somarProdutosVendidos(inicio, fim)).thenReturn(4);
        when(vendaRepository.contarVendas(inicio, fim)).thenReturn(2);
        when(vendaRepository.somarValorVendido(inicio, fim))
                .thenReturn(new BigDecimal("100.00"));

        TotalMensalResponseDto resposta = vendaService.totalMensal(3, null);

        assertEquals(3, resposta.getMes());
        assertEquals(anoAtual, resposta.getAno());
    }


    @Test
    void totalMensalDeveUsarMesAtualQuandoMesForNulo() {
        YearMonth atual = YearMonth.now();
        int anoAtual = atual.getYear();

        YearMonth periodo = YearMonth.of(anoAtual, atual.getMonthValue());
        LocalDateTime inicio = periodo.atDay(1).atStartOfDay();
        LocalDateTime fim = periodo.plusMonths(1).atDay(1).atStartOfDay();

        when(vendaRepository.somarProdutosVendidos(inicio, fim)).thenReturn(4);
        when(vendaRepository.contarVendas(inicio, fim)).thenReturn(2);
        when(vendaRepository.somarValorVendido(inicio, fim))
                .thenReturn(new BigDecimal("100.00"));

        TotalMensalResponseDto resposta = vendaService.totalMensal(null, anoAtual);

        assertEquals(atual.getMonthValue(), resposta.getMes());
        assertEquals(anoAtual, resposta.getAno());

        verify(vendaRepository).somarProdutosVendidos(inicio, fim);
        verify(vendaRepository).contarVendas(inicio, fim);
        verify(vendaRepository).somarValorVendido(inicio, fim);
    }


    @Test
    void totalMensalDeveUsarMesEAnoInformados() {
        YearMonth periodo = YearMonth.of(2025, 6);
        LocalDateTime inicio = periodo.atDay(1).atStartOfDay();
        LocalDateTime fim = periodo.plusMonths(1).atDay(1).atStartOfDay();

        when(vendaRepository.somarProdutosVendidos(inicio, fim)).thenReturn(8);
        when(vendaRepository.contarVendas(inicio, fim)).thenReturn(3);
        when(vendaRepository.somarValorVendido(inicio, fim))
                .thenReturn(new BigDecimal("250.00"));

        TotalMensalResponseDto resposta = vendaService.totalMensal(6, 2025);

        assertEquals(6, resposta.getMes());
        assertEquals(2025, resposta.getAno());
        assertEquals(8, resposta.getQuantidadeProdutosVendidos());
    }

    @Test
    void totalMensalDeveLancarExcecaoQuandoMesForMenorQueUm() {
        assertThrows(
                RegraNegocioException.class,
                () -> vendaService.totalMensal(0, 2025)
        );

        verifyNoInteractions(vendaRepository);
    }

    @Test
    void totalMensalDeveLancarExcecaoQuandoMesForMaiorQueDoze() {
        assertThrows(
                RegraNegocioException.class,
                () -> vendaService.totalMensal(13, 2025)
        );

        verifyNoInteractions(vendaRepository);
    }

    @Test
    void totalPorFuncionarioDeveBuscarTodosQuandoMesEAnoForemNulos() {
        List<TotalPorFuncionarioResponseDto> resultado = List.of(
                new TotalPorFuncionarioResponseDto(
                        1, "Ana Silva", 5, new BigDecimal("500.00")
                )
        );

        when(vendaRepository.totalPorFuncionario(null, null)).thenReturn(resultado);

        List<TotalPorFuncionarioResponseDto> resposta =
                vendaService.totalPorFuncionario(null, null);

        assertSame(resultado, resposta);
        verify(vendaRepository).totalPorFuncionario(null, null);
    }

    @Test
    void totalPorFuncionarioDeveBuscarAnoInteiroQuandoMesForNulo() {
        LocalDateTime inicio = LocalDate.of(2025, 1, 1).atStartOfDay();
        LocalDateTime fim = inicio.plusYears(1);

        List<TotalPorFuncionarioResponseDto> resultado = List.of();

        when(vendaRepository.totalPorFuncionario(inicio, fim)).thenReturn(resultado);

        List<TotalPorFuncionarioResponseDto> resposta =
                vendaService.totalPorFuncionario(null, 2025);

        assertSame(resultado, resposta);
        verify(vendaRepository).totalPorFuncionario(inicio, fim);
    }

    @Test
    void totalPorFuncionarioDeveUsarAnoAtualQuandoAnoForNulo() {
        int anoAtual = Year.now().getValue();
        YearMonth periodo = YearMonth.of(anoAtual, 5);
        LocalDateTime inicio = periodo.atDay(1).atStartOfDay();
        LocalDateTime fim = periodo.plusMonths(1).atDay(1).atStartOfDay();

        List<TotalPorFuncionarioResponseDto> resultado = List.of();

        when(vendaRepository.totalPorFuncionario(inicio, fim)).thenReturn(resultado);

        List<TotalPorFuncionarioResponseDto> resposta =
                vendaService.totalPorFuncionario(5, null);

        assertSame(resultado, resposta);
        verify(vendaRepository).totalPorFuncionario(inicio, fim);
    }

    @Test
    void totalPorFuncionarioDeveUsarMesEAnoInformados() {
        YearMonth periodo = YearMonth.of(2024, 8);
        LocalDateTime inicio = periodo.atDay(1).atStartOfDay();
        LocalDateTime fim = periodo.plusMonths(1).atDay(1).atStartOfDay();

        List<TotalPorFuncionarioResponseDto> resultado = List.of();

        when(vendaRepository.totalPorFuncionario(inicio, fim)).thenReturn(resultado);

        List<TotalPorFuncionarioResponseDto> resposta =
                vendaService.totalPorFuncionario(8, 2024);

        assertSame(resultado, resposta);
        verify(vendaRepository).totalPorFuncionario(inicio, fim);
    }

    @Test
    void totalPorFuncionarioDeveLancarExcecaoQuandoMesForMenorQueUm() {
        assertThrows(
                RegraNegocioException.class,
                () -> vendaService.totalPorFuncionario(0, 2025)
        );

        verifyNoInteractions(vendaRepository);
    }

    @Test
    void totalPorFuncionarioDeveLancarExcecaoQuandoMesForMaiorQueDoze() {
        assertThrows(
                RegraNegocioException.class,
                () -> vendaService.totalPorFuncionario(13, 2025)
        );

        verifyNoInteractions(vendaRepository);
    }
}

