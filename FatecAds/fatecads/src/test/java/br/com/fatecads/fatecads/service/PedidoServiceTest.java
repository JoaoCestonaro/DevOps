package br.com.fatecads.fatecads.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.fatecads.fatecads.entity.Aluno;
import br.com.fatecads.fatecads.entity.ItemDoPedido;
import br.com.fatecads.fatecads.entity.Pedido;
import br.com.fatecads.fatecads.entity.Produto;
import br.com.fatecads.fatecads.repository.PedidoRepository;
import br.com.fatecads.fatecads.repository.ProdutoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Produto produto;

    @BeforeEach
    void configurarProduto() {
        produto = new Produto();
        produto.setIdProduto(10);
        produto.setDescricaoProduto("Caderno");
        produto.setValorProduto(12.50);
        produto.setQuantidadeDisponivel(8);
    }

    @Test
    void deveAceitarPedidoEAtualizarEstoqueQuandoHaQuantidadeDisponivel() {
        Pedido pedido = pedidoComItens(item(10, 3));
        when(produtoRepository.findByIdForUpdate(10)).thenReturn(Optional.of(produto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Pedido salvo = pedidoService.salvarPedido(pedido);

        assertEquals(5, produto.getQuantidadeDisponivel());
        assertEquals(37.50, salvo.getTotalPedido());
        assertEquals(37.50, salvo.getItens().get(0).getSubtotal());
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void deveRejeitarPedidoQuandoEstoqueForInsuficienteESemPersistir() {
        Pedido pedido = pedidoComItens(item(10, 9));
        when(produtoRepository.findByIdForUpdate(10)).thenReturn(Optional.of(produto));

        assertThrows(IllegalArgumentException.class, () -> pedidoService.salvarPedido(pedido));

        assertEquals(8, produto.getQuantidadeDisponivel());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void deveRejeitarQuantidadeZeroOuNegativa() {
        for (int quantidade : List.of(0, -2)) {
            Pedido pedido = pedidoComItens(item(10, quantidade));

            assertThrows(IllegalArgumentException.class, () -> pedidoService.salvarPedido(pedido));
        }

        verify(produtoRepository, never()).findByIdForUpdate(any());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void deveSomarItensRepetidosDoMesmoProdutoAntesDeValidarEstoque() {
        produto.setQuantidadeDisponivel(7);
        Pedido pedido = pedidoComItens(item(10, 2), item(10, 3));
        when(produtoRepository.findByIdForUpdate(10)).thenReturn(Optional.of(produto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        pedidoService.salvarPedido(pedido);

        assertEquals(2, produto.getQuantidadeDisponivel());
        assertEquals(62.50, pedido.getTotalPedido());
        verify(produtoRepository).findByIdForUpdate(10);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void deveRejeitarProdutoInexistente() {
        Pedido pedido = pedidoComItens(item(99, 1));
        when(produtoRepository.findByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> pedidoService.salvarPedido(pedido));

        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    private Pedido pedidoComItens(ItemDoPedido... itens) {
        Aluno aluno = new Aluno();
        aluno.setIdAluno(1);
        Pedido pedido = new Pedido();
        pedido.setAluno(aluno);
        pedido.setItens(new ArrayList<>(List.of(itens)));
        return pedido;
    }

    private ItemDoPedido item(Integer idProduto, Integer quantidade) {
        Produto referencia = new Produto();
        referencia.setIdProduto(idProduto);
        ItemDoPedido item = new ItemDoPedido();
        item.setProduto(referencia);
        item.setQuantidade(quantidade);
        return item;
    }
}
