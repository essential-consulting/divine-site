package sptech.school.backend.service;

import java.util.List;
import java.util.Optional;

import sptech.school.backend.dto.produto.ProdutoEstoqueResponseDto;
import sptech.school.backend.dto.produto.ProdutoRequestDto;
import sptech.school.backend.entity.Estoque;
import sptech.school.backend.entity.LocalEstoque;
import sptech.school.backend.entity.Produto;
import sptech.school.backend.dto.produto.ProdutoResponseDto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import sptech.school.backend.exception.ProdutoNaoEncontradoException;
import sptech.school.backend.repository.ProdutoRepository;
import sptech.school.backend.repository.EstoqueRepository;
import sptech.school.backend.repository.LocalEstoqueRepository;

import org.mockito.Mockito;
import org.junit.jupiter.api.Assertions;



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


    @Test
    void deveExcluirProdutoComSucesso() {


        Integer id = 1;

        Mockito.when(produtoRepository.excluir(id))
                .thenReturn(true);


        produtoService.excluir(id);


        Mockito.verify(produtoRepository).excluir(id);
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoExistir() {


        Integer id = 1;

        Mockito.when(produtoRepository.excluir(id))
                .thenReturn(false);


        Assertions.assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.excluir(id)
        );
    }


    @Test
    void deveBuscarProdutoPorIdComSucesso() {


        Integer id = 1;

        Produto produto = new Produto(
                1,
                "Arroz",
                25.90,
                "Alimento"
        );

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));


        ProdutoResponseDto resultado = produtoService.buscarPorId(id);


        Assertions.assertEquals(1, resultado.getId());
        Assertions.assertEquals("Arroz", resultado.getNome());
        Assertions.assertEquals(25.90, resultado.getPrecoVenda());
        Assertions.assertEquals("Alimento", resultado.getCategoria());

        Mockito.verify(produtoRepository).buscarPorId(id);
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

        Mockito.when(produtoRepository.cadastrar(Mockito.any(Produto.class)))
                .thenReturn(2);

        ProdutoResponseDto resultado = produtoService.cadastrar(dto);

        Assertions.assertEquals(2, resultado.getId());
        Assertions.assertEquals("Feijão", resultado.getNome());
        Assertions.assertEquals(8.50, resultado.getPrecoVenda());
        Assertions.assertEquals("Alimento", resultado.getCategoria());

        Mockito.verify(produtoRepository).cadastrar(Mockito.any(Produto.class));
    }

    @Test
    void deveAtualizarProdutoComSucesso() {
        Integer id = 1;
        Produto produto = new Produto(1, "Arroz", 25.90, "Alimento");

        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Arroz Integral");
        dto.setPrecoVenda(30.90);
        dto.setCategoria("Grãos");

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.of(produto));

        ProdutoResponseDto resultado = produtoService.atualizar(id, dto);

        Assertions.assertEquals("Arroz Integral", resultado.getNome());
        Assertions.assertEquals(30.90, resultado.getPrecoVenda());
        Assertions.assertEquals("Grãos", resultado.getCategoria());

        Mockito.verify(produtoRepository).buscarPorId(id);
        Mockito.verify(produtoRepository).atualizar(produto);
    }

    @Test
    void deveLancarExcecaoQuandoAtualizarProdutoInexistente() {
        Integer id = 99;

        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setNome("Arroz Integral");
        dto.setPrecoVenda(30.90);
        dto.setCategoria("Grãos");

        Mockito.when(produtoRepository.buscarPorId(id))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                ProdutoNaoEncontradoException.class,
                () -> produtoService.atualizar(id, dto)
        );

        Mockito.verify(produtoRepository).buscarPorId(id);
        Mockito.verify(produtoRepository, Mockito.never()).atualizar(Mockito.any(Produto.class));
    }

    @Test
    void deveListarProdutosComSucesso() {
        List<Produto> produtos = List.of(
                new Produto(1, "Arroz", 25.90, "Alimento"),
                new Produto(2, "Feijão", 8.50, "Alimento")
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

        Mockito.verify(localEstoqueRepository).listar();
        Mockito.verify(produtoRepository).buscarPorNome(nome);
        Mockito.verifyNoInteractions(estoqueRepository);
    }

    @Test
    void deveBuscarProdutoPorNomeComEstoque() {
        String nome = "Arroz";

        Produto produto = new Produto(1, "Arroz", 25.90, "Alimento");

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

        Mockito.verify(localEstoqueRepository).listar();
        Mockito.verify(produtoRepository).buscarPorNome(nome);
        Mockito.verify(estoqueRepository).listarPorProduto(1);
    }

    @Test
    void deveBuscarProdutoPorNomeSemEstoque() {
        String nome = "Arroz";

        Produto produto = new Produto(1, "Arroz", 25.90, "Alimento");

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
        Assertions.assertEquals("Arroz", resultado.get(0).getNome());
        Assertions.assertTrue(resultado.get(0).getEstoques().isEmpty());

        Mockito.verify(estoqueRepository).listarPorProduto(1);
    }

}



