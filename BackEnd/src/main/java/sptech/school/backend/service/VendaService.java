package sptech.school.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sptech.school.backend.dto.venda.ItemVendaRequestDto;
import sptech.school.backend.dto.venda.ItemVendaResponseDto;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class VendaService {

    private static final String TIPO_MOVIMENTACAO_VENDA = "SAIDA";

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;
    private final LocalEstoqueRepository localEstoqueRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public VendaService(
            VendaRepository vendaRepository,
            ProdutoRepository produtoRepository,
            EstoqueRepository estoqueRepository,
            LocalEstoqueRepository localEstoqueRepository,
            MovimentacaoRepository movimentacaoRepository
    ) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.estoqueRepository = estoqueRepository;
        this.localEstoqueRepository = localEstoqueRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public VendaResponseDto registrar(VendaRequestDto dto, Usuario vendedor) {

        LocalEstoque local = buscarLocal(dto)
                .orElseThrow(() -> new LocalEstoqueNaoEncontradoException(
                        "Local de estoque não encontrado"
                ));

        List<ItemVendaResponseDto> itens = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (ItemVendaRequestDto itemDto : dto.getItens()) {
            Produto produto = produtoRepository.buscarPorId(itemDto.getFkProduto())
                    .orElseThrow(() -> new ProdutoNaoEncontradoException(
                            "Produto " + itemDto.getFkProduto() + " não encontrado"
                    ));

            BigDecimal precoUnitario = BigDecimal.valueOf(produto.getPrecoVenda())
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal subtotalItem = precoUnitario
                    .multiply(BigDecimal.valueOf(itemDto.getQuantidade()));

            subtotal = subtotal.add(subtotalItem);

            itens.add(new ItemVendaResponseDto(
                    produto.getId(),
                    produto.getNome(),
                    produto.getCategoria(),
                    itemDto.getQuantidade(),
                    precoUnitario,
                    subtotalItem
            ));
        }

        BigDecimal desconto = dto.getDesconto() == null
                ? BigDecimal.ZERO
                : dto.getDesconto().setScale(2, RoundingMode.HALF_UP);

        if (desconto.compareTo(subtotal) > 0) {
            throw new RegraNegocioException(
                    "O desconto não pode ser maior que o valor da venda"
            );
        }

        BigDecimal valorTotal = subtotal.subtract(desconto);
        LocalDateTime agora = LocalDateTime.now();

        Venda venda = new Venda();
        venda.setValorTotal(valorTotal);
        venda.setFormaPagamento(dto.getFormaPagamento());
        venda.setVendidoEm(agora);
        venda.setFkLocalEstoque(local.getId());
        venda.setDesconto(desconto);
        venda.setFkUsuario(vendedor.getId());

        Integer idVenda = vendaRepository.cadastrar(venda);

        for (ItemVendaResponseDto item : itens) {

            boolean baixou = estoqueRepository.removerQuantidade(
                    local.getId(),
                    item.getIdProduto(),
                    item.getQuantidade()
            );

            if (!baixou) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente de '" + item.getNomeProduto()
                                + "' em " + local.getTipo()
                );
            }

            produtoRepository.sincronizarEstoque(item.getIdProduto());

            ItemVenda itemVenda = new ItemVenda();
            itemVenda.setFkVenda(idVenda);
            itemVenda.setFkProduto(item.getIdProduto());
            itemVenda.setQuantidade(item.getQuantidade());
            itemVenda.setPrecoVenda(item.getPrecoUnitario());

            vendaRepository.cadastrarItem(itemVenda);

            Movimentacao movimentacao = new Movimentacao();
            movimentacao.setTipo(TIPO_MOVIMENTACAO_VENDA);
            movimentacao.setQuantidade(item.getQuantidade());
            movimentacao.setCadastradoEm(agora);
            movimentacao.setFkProduto(item.getIdProduto());
            movimentacao.setFkUsuario(vendedor.getId());
            movimentacao.setFkOrigem(local.getId());
            movimentacao.setFkDestino(null);
            movimentacao.setFkVenda(idVenda);

            movimentacaoRepository.cadastrar(movimentacao);
        }

        VendaResponseDto resposta = new VendaResponseDto();
        resposta.setId(idVenda);
        resposta.setIdVendedor(vendedor.getId());
        resposta.setVendedor(vendedor.getNome() + " " + vendedor.getSobrenome());
        resposta.setIdLocalEstoque(local.getId());
        resposta.setLocalEstoque(local.getTipo());
        resposta.setFormaPagamento(dto.getFormaPagamento());
        resposta.setVendidoEm(agora);
        resposta.setSubtotal(subtotal);
        resposta.setDesconto(desconto);
        resposta.setValorTotal(valorTotal);
        resposta.setTipoMovimentacao(TIPO_MOVIMENTACAO_VENDA);
        resposta.setItens(itens);

        return resposta;
    }

    public List<VendaResponseDto> listar() {
        return vendaRepository.listar();
    }

    private java.util.Optional<LocalEstoque> buscarLocal(VendaRequestDto dto) {
        if (dto.getFkLocalEstoque() != null) {
            return localEstoqueRepository.buscarPorId(dto.getFkLocalEstoque());
        }
        if (dto.getTipoLocalEstoque() != null) {
            return localEstoqueRepository.buscarPorTipo(dto.getTipoLocalEstoque());
        }
        return java.util.Optional.empty();
    }

    public TotalMensalResponseDto totalMensal(Integer mes, Integer ano) {
        YearMonth atual = YearMonth.now();

        int mesConsulta = mes == null ? atual.getMonthValue() : mes;
        int anoConsulta = ano == null ? atual.getYear() : ano;

        validarMes(mesConsulta);

        YearMonth periodo = YearMonth.of(anoConsulta, mesConsulta);
        LocalDateTime inicio = periodo.atDay(1).atStartOfDay();
        LocalDateTime fim = periodo.plusMonths(1).atDay(1).atStartOfDay();

        return new TotalMensalResponseDto(
                mesConsulta,
                anoConsulta,
                vendaRepository.somarProdutosVendidos(inicio, fim),
                vendaRepository.contarVendas(inicio, fim),
                vendaRepository.somarValorVendido(inicio, fim)
        );
    }

    public List<TotalPorFuncionarioResponseDto> totalPorFuncionario(Integer mes, Integer ano) {

        if (mes == null && ano == null) {
            return vendaRepository.totalPorFuncionario(null, null);
        }

        int anoConsulta = ano == null ? Year.now().getValue() : ano;

        LocalDateTime inicio;
        LocalDateTime fim;

        if (mes == null) {
            inicio = LocalDate.of(anoConsulta, 1, 1).atStartOfDay();
            fim = inicio.plusYears(1);
        } else {
            validarMes(mes);
            YearMonth periodo = YearMonth.of(anoConsulta, mes);
            inicio = periodo.atDay(1).atStartOfDay();
            fim = periodo.plusMonths(1).atDay(1).atStartOfDay();
        }

        return vendaRepository.totalPorFuncionario(inicio, fim);
    }

    private void validarMes(Integer mes) {
        if (mes < 1 || mes > 12) {
            throw new RegraNegocioException("Mês inválido. Use um valor de 1 a 12");
        }
    }
}
