package sptech.school.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sptech.school.backend.dto.movimentacao.MovimentacaoRequestDto;
import sptech.school.backend.dto.movimentacao.MovimentacaoResponseDto;
import sptech.school.backend.entity.LocalEstoque;
import sptech.school.backend.entity.Movimentacao;
import sptech.school.backend.entity.Produto;
import sptech.school.backend.entity.Usuario;
import sptech.school.backend.exception.EstoqueInsuficienteException;
import sptech.school.backend.exception.LocalEstoqueNaoEncontradoException;
import sptech.school.backend.exception.ProdutoNaoEncontradoException;
import sptech.school.backend.exception.RegraNegocioException;
import sptech.school.backend.repository.EstoqueRepository;
import sptech.school.backend.repository.LocalEstoqueRepository;
import sptech.school.backend.repository.MovimentacaoRepository;
import sptech.school.backend.repository.ProdutoRepository;

import java.time.LocalDateTime;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final EstoqueRepository estoqueRepository;
    private final LocalEstoqueRepository localEstoqueRepository;
    private final ProdutoRepository produtoRepository;

    public MovimentacaoService(
            MovimentacaoRepository movimentacaoRepository,
            EstoqueRepository estoqueRepository,
            LocalEstoqueRepository localEstoqueRepository,
            ProdutoRepository produtoRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.estoqueRepository = estoqueRepository;
        this.localEstoqueRepository = localEstoqueRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public MovimentacaoResponseDto registrar(MovimentacaoRequestDto dto, Usuario usuario) {

        Produto produto = produtoRepository.buscarPorId(dto.getFkProduto())
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "Produto não encontrado"
                ));

        LocalEstoque origem = null;
        LocalEstoque destino;

        if (dto.getTipo().equals("ENTRADA")) {

            if (dto.getFkDestino() == null) {
                throw new RegraNegocioException(
                        "Para ENTRADA, informe o fkDestino (local onde o produto vai entrar)"
                );
            }

            if (dto.getFkOrigem() != null) {
                throw new RegraNegocioException(
                        "ENTRADA não tem origem. Envie apenas o fkDestino"
                );
            }

            destino = buscarLocal(dto.getFkDestino());

            estoqueRepository.adicionarQuantidade(
                    destino.getId(), produto.getId(), dto.getQuantidade()
            );
            produtoRepository.sincronizarEstoque(produto.getId());

        } else {

            if (dto.getFkOrigem() == null || dto.getFkDestino() == null) {
                throw new RegraNegocioException(
                        "Para TRANSFERENCIA, informe fkOrigem e fkDestino"
                );
            }

            if (dto.getFkOrigem().equals(dto.getFkDestino())) {
                throw new RegraNegocioException(
                        "A origem e o destino da transferência precisam ser diferentes"
                );
            }

            origem = buscarLocal(dto.getFkOrigem());
            destino = buscarLocal(dto.getFkDestino());

            boolean retirou = estoqueRepository.removerQuantidade(
                    origem.getId(), produto.getId(), dto.getQuantidade()
            );

            if (!retirou) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente de '" + produto.getNome()
                                + "' em " + origem.getTipo()
                );
            }

            estoqueRepository.adicionarQuantidade(
                    destino.getId(), produto.getId(), dto.getQuantidade()
            );
            produtoRepository.sincronizarEstoque(produto.getId());
        }

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setTipo(dto.getTipo());
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setCadastradoEm(LocalDateTime.now());
        movimentacao.setFkProduto(produto.getId());
        movimentacao.setFkUsuario(usuario.getId());
        movimentacao.setFkOrigem(origem == null ? null : origem.getId());
        movimentacao.setFkDestino(destino.getId());
        movimentacao.setFkVenda(null);

        Integer id = movimentacaoRepository.cadastrar(movimentacao);

        MovimentacaoResponseDto resposta = new MovimentacaoResponseDto();
        resposta.setId(id);
        resposta.setTipo(movimentacao.getTipo());
        resposta.setIdProduto(produto.getId());
        resposta.setNomeProduto(produto.getNome());
        resposta.setQuantidade(movimentacao.getQuantidade());
        resposta.setOrigem(origem == null ? null : origem.getTipo());
        resposta.setDestino(destino.getTipo());
        resposta.setIdUsuario(usuario.getId());
        resposta.setUsuario(usuario.getNome() + " " + usuario.getSobrenome());
        resposta.setCadastradoEm(movimentacao.getCadastradoEm());

        return resposta;
    }

    private LocalEstoque buscarLocal(Integer id) {
        return localEstoqueRepository.buscarPorId(id)
                .orElseThrow(() -> new LocalEstoqueNaoEncontradoException(
                        "Local de estoque " + id + " não encontrado"
                ));
    }
}
