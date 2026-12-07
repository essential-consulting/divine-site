
package sptech.school.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private LocalEstoqueRepository localEstoqueRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private MovimentacaoService movimentacaoService;

    private Produto criarProduto() {
        return new Produto(1, "Arroz", 25.90, "Alimento", 10, 2, "LOJA", null);
    }

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(3);
        usuario.setNome("Ana");
        usuario.setSobrenome("Silva");
        return usuario;
    }

    private LocalEstoque criarLocal(Integer id, String tipo) {
        LocalEstoque local = new LocalEstoque();
        local.setId(id);
        local.setTipo(tipo);
        return local;
    }

    private MovimentacaoRequestDto criarEntrada() {
        MovimentacaoRequestDto dto = new MovimentacaoRequestDto();
        dto.setTipo("ENTRADA");
        dto.setFkProduto(1);
        dto.setQuantidade(10);
        dto.setFkDestino(2);
        return dto;
    }

    private MovimentacaoRequestDto criarTransferencia() {
        MovimentacaoRequestDto dto = new MovimentacaoRequestDto();
        dto.setTipo("TRANSFERENCIA");
        dto.setFkProduto(1);
        dto.setQuantidade(5);
        dto.setFkOrigem(2);
        dto.setFkDestino(3);
        return dto;
    }

    @Test
    void deveRegistrarEntradaComSucesso() {
        MovimentacaoRequestDto dto = criarEntrada();
        Produto produto = criarProduto();
        Usuario usuario = criarUsuario();
        LocalEstoque destino = criarLocal(2, "Prateleira");

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorId(2))
                .thenReturn(Optional.of(destino));

        Mockito.when(movimentacaoRepository.cadastrar(any(Movimentacao.class)))
                .thenReturn(5);

        MovimentacaoResponseDto resultado =
                movimentacaoService.registrar(dto, usuario);

        assertEquals(5, resultado.getId());
        assertEquals("ENTRADA", resultado.getTipo());
        assertEquals(1, resultado.getIdProduto());
        assertEquals("Arroz", resultado.getNomeProduto());
        assertEquals(10, resultado.getQuantidade());
        assertNull(resultado.getOrigem());
        assertEquals("Prateleira", resultado.getDestino());
        assertEquals(3, resultado.getIdUsuario());
        assertEquals("Ana Silva", resultado.getUsuario());
        assertNotNull(resultado.getCadastradoEm());

        Mockito.verify(estoqueRepository)
                .adicionarQuantidade(2, 1, 10);

        Mockito.verify(movimentacaoRepository)
                .cadastrar(any(Movimentacao.class));
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoExistir() {
        MovimentacaoRequestDto dto = criarEntrada();

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(localEstoqueRepository);
        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoEntradaNaoPossuirDestino() {
        MovimentacaoRequestDto dto = criarEntrada();
        dto.setFkDestino(null);

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(localEstoqueRepository);
        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoEntradaPossuirOrigem() {
        MovimentacaoRequestDto dto = criarEntrada();
        dto.setFkOrigem(4);

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(localEstoqueRepository);
        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoDestinoNaoExistirNaEntrada() {
        MovimentacaoRequestDto dto = criarEntrada();

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        Mockito.when(localEstoqueRepository.buscarPorId(2))
                .thenReturn(Optional.empty());

        assertThrows(
                LocalEstoqueNaoEncontradoException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoTransferenciaNaoPossuirOrigemOuDestino() {
        MovimentacaoRequestDto dto = criarTransferencia();
        dto.setFkOrigem(null);

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(localEstoqueRepository);
        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoOrigemEDestinoForemIguais() {
        MovimentacaoRequestDto dto = criarTransferencia();
        dto.setFkDestino(2);

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(localEstoqueRepository);
        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoOrigemNaoExistirNaTransferencia() {
        MovimentacaoRequestDto dto = criarTransferencia();

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        Mockito.when(localEstoqueRepository.buscarPorId(2))
                .thenReturn(Optional.empty());

        assertThrows(
                LocalEstoqueNaoEncontradoException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verify(estoqueRepository, Mockito.never())
                .removerQuantidade(2, 1, 5);

        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoTransferenciaNaoPossuirDestino() {
        MovimentacaoRequestDto dto = criarTransferencia();
        dto.setFkDestino(null);

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verifyNoInteractions(localEstoqueRepository);
        Mockito.verifyNoInteractions(estoqueRepository);
        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoDestinoNaoExistirNaTransferencia() {
        MovimentacaoRequestDto dto = criarTransferencia();

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        Mockito.when(localEstoqueRepository.buscarPorId(2))
                .thenReturn(Optional.of(criarLocal(2, "Prateleira")));

        Mockito.when(localEstoqueRepository.buscarPorId(3))
                .thenReturn(Optional.empty());

        assertThrows(
                LocalEstoqueNaoEncontradoException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verify(estoqueRepository, Mockito.never())
                .removerQuantidade(2, 1, 5);

        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoEstoqueForInsuficiente() {
        MovimentacaoRequestDto dto = criarTransferencia();

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        Mockito.when(localEstoqueRepository.buscarPorId(2))
                .thenReturn(Optional.of(criarLocal(2, "Prateleira")));

        Mockito.when(localEstoqueRepository.buscarPorId(3))
                .thenReturn(Optional.of(criarLocal(3, "Depósito")));

        Mockito.when(estoqueRepository.removerQuantidade(2, 1, 5))
                .thenReturn(false);

        assertThrows(
                EstoqueInsuficienteException.class,
                () -> movimentacaoService.registrar(dto, criarUsuario())
        );

        Mockito.verify(estoqueRepository)
                .removerQuantidade(2, 1, 5);

        Mockito.verify(estoqueRepository, Mockito.never())
                .adicionarQuantidade(3, 1, 5);

        Mockito.verifyNoInteractions(movimentacaoRepository);
    }

    @Test
    void deveRegistrarTransferenciaComSucesso() {
        MovimentacaoRequestDto dto = criarTransferencia();

        Mockito.when(produtoRepository.buscarPorId(1))
                .thenReturn(Optional.of(criarProduto()));

        Mockito.when(localEstoqueRepository.buscarPorId(2))
                .thenReturn(Optional.of(criarLocal(2, "Prateleira")));

        Mockito.when(localEstoqueRepository.buscarPorId(3))
                .thenReturn(Optional.of(criarLocal(3, "Depósito")));

        Mockito.when(estoqueRepository.removerQuantidade(2, 1, 5))
                .thenReturn(true);

        Mockito.when(movimentacaoRepository.cadastrar(any(Movimentacao.class)))
                .thenReturn(6);

        MovimentacaoResponseDto resultado =
                movimentacaoService.registrar(dto, criarUsuario());

        assertEquals(6, resultado.getId());
        assertEquals("TRANSFERENCIA", resultado.getTipo());
        assertEquals(1, resultado.getIdProduto());
        assertEquals("Arroz", resultado.getNomeProduto());
        assertEquals(5, resultado.getQuantidade());
        assertEquals("Prateleira", resultado.getOrigem());
        assertEquals("Depósito", resultado.getDestino());
        assertEquals(3, resultado.getIdUsuario());
        assertEquals("Ana Silva", resultado.getUsuario());
        assertNotNull(resultado.getCadastradoEm());

        Mockito.verify(estoqueRepository)
                .removerQuantidade(2, 1, 5);

        Mockito.verify(estoqueRepository)
                .adicionarQuantidade(3, 1, 5);

        Mockito.verify(movimentacaoRepository)
                .cadastrar(any(Movimentacao.class));
    }
}
