
package sptech.school.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sptech.school.backend.dto.estoque.EstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoEstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;
import sptech.school.backend.entity.LocalEstoque;
import sptech.school.backend.entity.Produto;
import sptech.school.backend.exception.ProdutoNaoEncontradoException;
import sptech.school.backend.exception.ProdutoVinculadoException;
import sptech.school.backend.exception.EstoqueInsuficienteException;
import sptech.school.backend.exception.LocalEstoqueNaoEncontradoException;
import sptech.school.backend.mapper.ProdutoMapper;
import sptech.school.backend.repository.EstoqueRepository;
import sptech.school.backend.repository.LocalEstoqueRepository;
import sptech.school.backend.repository.ProdutoRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;
    private final LocalEstoqueRepository localEstoqueRepository;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            EstoqueRepository estoqueRepository,
            LocalEstoqueRepository localEstoqueRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.estoqueRepository = estoqueRepository;
        this.localEstoqueRepository = localEstoqueRepository;
    }


    public List<ProdutoResponseDto> listar() {
        return produtoRepository.listar()
                .stream()
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    public List<ProdutoEstoqueResponseDto> buscarPorNome(String nome) {

        Map<Integer, String> locais = localEstoqueRepository.listar()
                .stream()
                .collect(Collectors.toMap(LocalEstoque::getId, LocalEstoque::getTipo));

        return produtoRepository.buscarPorNome(nome)
                .stream()
                .map(produto -> {
                    List<EstoqueResponseDto> estoques = estoqueRepository
                            .listarPorProduto(produto.getId())
                            .stream()
                            .map(estoque -> new EstoqueResponseDto(
                                    estoque.getFkLocal(),
                                    locais.get(estoque.getFkLocal()),
                                    estoque.getQuantidade(),
                                    estoque.getQuantidadeMinima()
                            ))
                            .toList();

                    return ProdutoMapper.toEstoqueResponse(produto, estoques);
                })
                .toList();
    }

    public ProdutoResponseDto buscarPorId(Integer id) {
        Produto produto = produtoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "Produto não encontrado"
                ));

        return ProdutoMapper.toResponse(produto);
    }


    @Transactional
    public ProdutoResponseDto cadastrar(ProdutoRequestDto dto) {
        Produto produto = ProdutoMapper.toEntity(dto);

        Integer id = produtoRepository.cadastrar(produto);

        produto.setId(id);
        sincronizarEstoqueInicial(produto);

        return ProdutoMapper.toResponse(produto);
    }

    @Transactional
    public ProdutoResponseDto atualizar(Integer id, ProdutoRequestDto dto) {
        Produto produto = produtoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "Produto não encontrado"
                ));

        int quantidadeAnterior = produto.getQuantidadeEstoque() == null
                ? 0
                : produto.getQuantidadeEstoque();

        produto.setNome(dto.getNome());
        produto.setPrecoVenda(dto.getPrecoVenda());
        produto.setCategoria(dto.getCategoria());
        produto.setQuantidadeEstoque(dto.getQuantidadeEstoque() == null
                ? quantidadeAnterior
                : dto.getQuantidadeEstoque());
        produto.setEstoqueMinimo(dto.getEstoqueMinimo() == null
                ? produto.getEstoqueMinimo()
                : dto.getEstoqueMinimo());
        produto.setTipoAcesso(dto.getTipoAcesso() == null
                ? produto.getTipoAcesso()
                : dto.getTipoAcesso());
        produto.setImagemUrl(dto.getImagemUrl() == null
                ? produto.getImagemUrl()
                : dto.getImagemUrl());

        produtoRepository.atualizar(produto);
        sincronizarDiferencaEstoque(produto, quantidadeAnterior);

        return ProdutoMapper.toResponse(produto);
    }

    private void sincronizarEstoqueInicial(Produto produto) {
        LocalEstoque local = buscarLocalPadrao(produto.getTipoAcesso());
        estoqueRepository.adicionarQuantidade(
                local.getId(),
                produto.getId(),
                produto.getQuantidadeEstoque()
        );
        estoqueRepository.atualizarQuantidadeMinima(
                local.getId(),
                produto.getId(),
                produto.getEstoqueMinimo()
        );
        produtoRepository.sincronizarEstoque(produto.getId());
    }

    private void sincronizarDiferencaEstoque(Produto produto, int quantidadeAnterior) {
        LocalEstoque local = buscarLocalPadrao(produto.getTipoAcesso());
        int diferenca = produto.getQuantidadeEstoque() - quantidadeAnterior;

        if (diferenca > 0) {
            estoqueRepository.adicionarQuantidade(local.getId(), produto.getId(), diferenca);
        } else if (diferenca < 0 && !estoqueRepository.removerQuantidade(
                local.getId(),
                produto.getId(),
                Math.abs(diferenca)
        )) {
            throw new EstoqueInsuficienteException(
                    "Não há saldo suficiente no local selecionado para ajustar o produto"
            );
        }

        estoqueRepository.atualizarQuantidadeMinima(
                local.getId(),
                produto.getId(),
                produto.getEstoqueMinimo()
        );
        produtoRepository.sincronizarEstoque(produto.getId());
    }

    private LocalEstoque buscarLocalPadrao(String tipoAcesso) {
        String tipo = "BARRACA".equals(tipoAcesso) ? "BARRACA" : "LOJA";
        return localEstoqueRepository.buscarPorTipo(tipo)
                .orElseThrow(() -> new LocalEstoqueNaoEncontradoException(
                        "Local de estoque " + tipo + " não encontrado"
                ));
    }

    public void excluir(Integer id) {
        if (produtoRepository.possuiVinculos(id)) {
            throw new ProdutoVinculadoException(
                    "Produto possui vínculos e não pode ser excluído"
            );
        }

        boolean excluiu = produtoRepository.excluir(id);

        if (!excluiu) {
            throw new ProdutoNaoEncontradoException("Produto não encontrado");
        }
    }
}
