
package sptech.school.backend.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import sptech.school.backend.dto.produto.ProdutoEstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;
import sptech.school.backend.entity.Estoque;
import sptech.school.backend.entity.LocalEstoque;
import sptech.school.backend.entity.Produto;
import sptech.school.backend.exception.EstoqueInsuficienteException;
import sptech.school.backend.exception.LocalEstoqueNaoEncontradoException;
import sptech.school.backend.exception.ProdutoNaoEncontradoException;
import sptech.school.backend.exception.ProdutoVinculadoException;
import sptech.school.backend.repository.ProdutoRepository;
import sptech.school.backend.repository.EstoqueRepository;
import sptech.school.backend.repository.LocalEstoqueRepository;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private LocalEstoqueRepository localEstoqueRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private LocalEstoque criarLocalLoja() {
        LocalEstoque local = new LocalEstoque();
        local.setId(1);
        local.setTipo("LOJA");
        local.setRua("Rua Principal");
        local.setBairro("Centro");
        return local;
    }

    private LocalEstoque criarLocalBarraca() {
        LocalEstoque local = new LocalEstoque();
        local.setId(2);
        local.setTipo("BARRACA");
        local.setRua("Rua Secundária");
        local.setBairro("Centro");
        return local;
    }

    private Produto criarProduto() {
        return new Produto(
                1, "Arroz", 25.90, "Alimento",
                10, 2, "LOJA", null
        );
    }

    private ProdutoRequestDto criarDto() {
        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Arroz Integral");
        dto.setPrecoVenda(30.90);
        dto.setCategoria("Grãos");
        return dto;
    }

    @Test
    void deveExcluirProdutoComSucesso() {
        Integer id = 1;

        Mockito.when(produtoRepository.possuiVinculos(id)).thenReturn(false);
        Mockito.when(produtoRepository.excluir(id)).thenReturn(true);

        Assertions.assertDoesNotThrow(() -> produtoService.excluir(id));

        Mockito.verify(produtoRepository).excluir(id);
    }

    @Test
    void deveLancarExcecaoQuandoProdutoPossuirVinculos() {
        Integer id = 1;

        Mockito.when(produtoRepository.possuiVinculos(id)).thenReturn(true);

        Assertions.assertThrows(
                ProdutoVinculadoException.class,
                () -> produtoService.excluir(id)
        );

        Mockito.verify(produtoRepository, Mockito.never()).excluir(id);
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoExistirAoExcluir() {
        Integer id = 1;

        Mockito.when(produtoRepository.possuiVinculos(id)).thenReturn(false);
        Mockito.when(produtoRepository.excluir(id)).thenReturn(false);

        Assertions.assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.excluir(id)
        );
    }

    @Test
    void deveBuscarProdutoPorIdComSucesso() {
        Integer id = 1;
        Produto produto = criarProduto();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        ProdutoResponseDto resultado = produtoService.buscarPorId(id);

        Assertions.assertEquals(1, resultado.getId());
        Assertions.assertEquals("Arroz", resultado.getNome());
        Assertions.assertEquals(25.90, resultado.getPrecoVenda());
        Assertions.assertEquals("Alimento", resultado.getCategoria());
    }

    @Test
    void deveLancarExcecaoQuandoBuscarProdutoInexistente() {
        Integer id = 99;

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.buscarPorId(id)
        );
    }

    @Test
    void deveCadastrarProdutoComSucesso() {
        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Feijão");
        dto.setPrecoVenda(8.50);
        dto.setCategoria("Alimento");

        LocalEstoque local = criarLocalLoja();

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        Mockito.when(produtoRepository.cadastrar(Mockito.any(Produto.class)))
                .thenReturn(2);

        ProdutoResponseDto resultado = produtoService.cadastrar(dto);

        Assertions.assertEquals(2, resultado.getId());
        Assertions.assertEquals("Feijão", resultado.getNome());
        Assertions.assertEquals(8.50, resultado.getPrecoVenda());
        Assertions.assertEquals("Alimento", resultado.getCategoria());

        Mockito.verify(produtoRepository).cadastrar(Mockito.any(Produto.class));
        Mockito.verify(estoqueRepository).adicionarQuantidade(
                Mockito.eq(1),
                Mockito.eq(2),
                Mockito.anyInt()
        );
        Mockito.verify(estoqueRepository).atualizarQuantidadeMinima(
                Mockito.eq(1),
                Mockito.eq(2),
                Mockito.anyInt()
        );
        Mockito.verify(produtoRepository).sincronizarEstoque(2);
    }

    @Test
    void deveCadastrarProdutoParaBarraca() {
        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Refrigerante");
        dto.setPrecoVenda(6.50);
        dto.setCategoria("Bebida");
        dto.setTipoAcesso("BARRACA");

        LocalEstoque local = criarLocalBarraca();

        Mockito.when(localEstoqueRepository.buscarPorTipo("BARRACA"))
                .thenReturn(Optional.of(local));

        Mockito.when(produtoRepository.cadastrar(Mockito.any(Produto.class)))
                .thenReturn(3);

        produtoService.cadastrar(dto);

        Mockito.verify(localEstoqueRepository).buscarPorTipo("BARRACA");
        Mockito.verify(estoqueRepository).adicionarQuantidade(
                Mockito.eq(2),
                Mockito.eq(3),
                Mockito.anyInt()
        );
    }

    @Test
    void deveLancarExcecaoQuandoLocalNaoExistirAoCadastrar() {
        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Feijão");
        dto.setPrecoVenda(8.50);
        dto.setCategoria("Alimento");

        Mockito.when(produtoRepository.cadastrar(Mockito.any(Produto.class)))
                .thenReturn(2);

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                LocalEstoqueNaoEncontradoException.class,
                () -> produtoService.cadastrar(dto)
        );
    }

    @Test
    void deveAtualizarProdutoAumentandoEstoque() {
        Integer id = 1;
        Produto produto = criarProduto();

        ProdutoRequestDto dto = criarDto();
        dto.setQuantidadeEstoque(15);

        LocalEstoque local = criarLocalLoja();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        ProdutoResponseDto resultado = produtoService.atualizar(id, dto);

        Assertions.assertEquals("Arroz Integral", resultado.getNome());
        Assertions.assertEquals(30.90, resultado.getPrecoVenda());
        Assertions.assertEquals("Grãos", resultado.getCategoria());

        Mockito.verify(estoqueRepository).adicionarQuantidade(1, 1, 5);
        Mockito.verify(estoqueRepository, Mockito.never())
                .removerQuantidade(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt());
        Mockito.verify(estoqueRepository).atualizarQuantidadeMinima(
                1, 1, produto.getEstoqueMinimo()
        );
        Mockito.verify(produtoRepository).sincronizarEstoque(1);
    }

    @Test
    void deveAtualizarProdutoReduzindoEstoque() {
        Integer id = 1;
        Produto produto = criarProduto();

        ProdutoRequestDto dto = criarDto();
        dto.setQuantidadeEstoque(5);

        LocalEstoque local = criarLocalLoja();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        Mockito.when(estoqueRepository.removerQuantidade(1, 1, 5))
                .thenReturn(true);

        produtoService.atualizar(id, dto);

        Mockito.verify(estoqueRepository).removerQuantidade(1, 1, 5);
        Mockito.verify(estoqueRepository).atualizarQuantidadeMinima(
                1, 1, produto.getEstoqueMinimo()
        );
        Mockito.verify(produtoRepository).sincronizarEstoque(1);
    }

    @Test
    void deveLancarExcecaoQuandoNaoHouverEstoqueParaReducao() {
        Integer id = 1;
        Produto produto = criarProduto();

        ProdutoRequestDto dto = criarDto();
        dto.setQuantidadeEstoque(5);

        LocalEstoque local = criarLocalLoja();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        Mockito.when(estoqueRepository.removerQuantidade(1, 1, 5))
                .thenReturn(false);

        Assertions.assertThrows(
                EstoqueInsuficienteException.class,
                () -> produtoService.atualizar(id, dto)
        );

        Mockito.verify(produtoRepository, Mockito.never()).sincronizarEstoque(1);
    }

    @Test
    void deveAtualizarProdutoSemAlterarQuantidadeDoEstoque() {
        Integer id = 1;
        Produto produto = criarProduto();

        ProdutoRequestDto dto = criarDto();
        dto.setQuantidadeEstoque(10);

        LocalEstoque local = criarLocalLoja();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        produtoService.atualizar(id, dto);

        Mockito.verify(estoqueRepository, Mockito.never())
                .adicionarQuantidade(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt());

        Mockito.verify(estoqueRepository, Mockito.never())
                .removerQuantidade(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt());

        Mockito.verify(estoqueRepository).atualizarQuantidadeMinima(
                1, 1, produto.getEstoqueMinimo()
        );
    }

    @Test
    void deveManterDadosQuandoCamposDoDtoForemNulos() {
        Integer id = 1;
        Produto produto = criarProduto();

        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Arroz Atualizado");
        dto.setPrecoVenda(28.00);
        dto.setCategoria("Grãos");

        LocalEstoque local = criarLocalLoja();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        produtoService.atualizar(id, dto);

        Assertions.assertEquals(10, produto.getQuantidadeEstoque());
        Assertions.assertEquals(2, produto.getEstoqueMinimo());
        Assertions.assertEquals("LOJA", produto.getTipoAcesso());

        Mockito.verify(estoqueRepository, Mockito.never())
                .adicionarQuantidade(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt());

        Mockito.verify(estoqueRepository, Mockito.never())
                .removerQuantidade(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    void deveAtualizarCamposOpcionaisQuandoDtoPossuirValores() {
        Integer id = 1;
        Produto produto = criarProduto();

        ProdutoRequestDto dto = criarDto();
        dto.setQuantidadeEstoque(10);
        dto.setEstoqueMinimo(5);
        dto.setTipoAcesso("BARRACA");
        dto.setImagemUrl("imagem.png");

        LocalEstoque local = criarLocalBarraca();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("BARRACA"))
                .thenReturn(Optional.of(local));

        produtoService.atualizar(id, dto);

        Assertions.assertEquals(10, produto.getQuantidadeEstoque());
        Assertions.assertEquals(5, produto.getEstoqueMinimo());
        Assertions.assertEquals("BARRACA", produto.getTipoAcesso());
        Assertions.assertEquals("imagem.png", produto.getImagemUrl());

        Mockito.verify(localEstoqueRepository).buscarPorTipo("BARRACA");
    }

    @Test
    void deveTratarQuantidadeAnteriorNulaComoZero() {
        Integer id = 1;
        Produto produto = new Produto(
                1, "Arroz", 25.90, "Alimento",
                null, 2, "LOJA", null
        );

        ProdutoRequestDto dto = criarDto();
        dto.setQuantidadeEstoque(5);

        LocalEstoque local = criarLocalLoja();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.of(local));

        produtoService.atualizar(id, dto);

        Mockito.verify(estoqueRepository).adicionarQuantidade(1, 1, 5);
    }

    @Test
    void deveLancarExcecaoQuandoAtualizarProdutoInexistente() {
        Integer id = 99;
        ProdutoRequestDto dto = criarDto();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.atualizar(id, dto)
        );

        Mockito.verify(produtoRepository, Mockito.never())
                .atualizar(Mockito.any(Produto.class));
    }

    @Test
    void deveLancarExcecaoQuandoLocalNaoExistirAoAtualizar() {
        Integer id = 1;
        Produto produto = criarProduto();
        ProdutoRequestDto dto = criarDto();

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        Mockito.when(localEstoqueRepository.buscarPorTipo("LOJA"))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                LocalEstoqueNaoEncontradoException.class,
                () -> produtoService.atualizar(id, dto)
        );
    }

    @Test
    void deveListarProdutosComSucesso() {
        List<Produto> produtos = List.of(
                criarProduto(),
                new Produto(2, "Feijão", 8.50, "Alimento", 10, 2, "LOJA", null)
        );

        Mockito.when(produtoRepository.listar()).thenReturn(produtos);

        List<ProdutoResponseDto> resultado = produtoService.listar();

        Assertions.assertEquals(2, resultado.size());
        Assertions.assertEquals("Arroz", resultado.get(0).getNome());
        Assertions.assertEquals("Feijão", resultado.get(1).getNome());

        Mockito.verify(produtoRepository).listar();
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoEncontrarProdutoPorNome() {
        String nome = "Chocolate";

        Mockito.when(localEstoqueRepository.listar())
                .thenReturn(List.of());

        Mockito.when(produtoRepository.buscarPorNome(nome))
                .thenReturn(List.of());

        List<ProdutoEstoqueResponseDto> resultado =
                produtoService.buscarPorNome(nome);

        Assertions.assertTrue(resultado.isEmpty());

        Mockito.verifyNoInteractions(estoqueRepository);
    }

    @Test
    void deveBuscarProdutoPorNomeComEstoque() {
        String nome = "Arroz";
        Produto produto = criarProduto();

        LocalEstoque local = new LocalEstoque();
        local.setId(1);
        local.setTipo("Prateleira");

        Estoque estoque = new Estoque();
        estoque.setId(1);
        estoque.setFkLocal(1);
        estoque.setFkProduto(1);
        estoque.setQuantidade(20);
        estoque.setQuantidadeMinima(5);

        Mockito.when(localEstoqueRepository.listar())
                .thenReturn(List.of(local));

        Mockito.when(produtoRepository.buscarPorNome(nome))
                .thenReturn(List.of(produto));

        Mockito.when(estoqueRepository.listarPorProduto(1))
                .thenReturn(List.of(estoque));

        List<ProdutoEstoqueResponseDto> resultado =
                produtoService.buscarPorNome(nome);

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertEquals("Arroz", resultado.get(0).getNome());
        Assertions.assertEquals(1, resultado.get(0).getEstoques().size());
        Assertions.assertEquals(
                "Prateleira",
                resultado.get(0).getEstoques().get(0).getLocal()
        );
        Assertions.assertEquals(
                20,
                resultado.get(0).getEstoques().get(0).getQuantidade()
        );
    }

    @Test
    void deveBuscarProdutoPorNomeSemEstoque() {
        String nome = "Arroz";
        Produto produto = criarProduto();

        LocalEstoque local = new LocalEstoque();
        local.setId(1);
        local.setTipo("Prateleira");

        Mockito.when(localEstoqueRepository.listar())
                .thenReturn(List.of(local));

        Mockito.when(produtoRepository.buscarPorNome(nome))
                .thenReturn(List.of(produto));

        Mockito.when(estoqueRepository.listarPorProduto(1))
                .thenReturn(List.of());

        List<ProdutoEstoqueResponseDto> resultado =
                produtoService.buscarPorNome(nome);

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertTrue(resultado.get(0).getEstoques().isEmpty());
    }

    @Test
    void deveBuscarProdutoPorNomeComLocalNaoEncontradoNoMapa() {
        String nome = "Arroz";
        Produto produto = criarProduto();

        Estoque estoque = new Estoque();
        estoque.setId(1);
        estoque.setFkLocal(99);
        estoque.setFkProduto(1);
        estoque.setQuantidade(20);
        estoque.setQuantidadeMinima(5);

        Mockito.when(localEstoqueRepository.listar())
                .thenReturn(List.of());

        Mockito.when(produtoRepository.buscarPorNome(nome))
                .thenReturn(List.of(produto));

        Mockito.when(estoqueRepository.listarPorProduto(1))
                .thenReturn(List.of(estoque));

        List<ProdutoEstoqueResponseDto> resultado =
                produtoService.buscarPorNome(nome);

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertNull(resultado.get(0).getEstoques().get(0).getLocal());
    }
}
