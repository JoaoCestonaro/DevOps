package br.com.fatecads.fatecads.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fatecads.fatecads.entity.ItemDoPedido;
import br.com.fatecads.fatecads.entity.Pedido;
import br.com.fatecads.fatecads.entity.Produto;
import br.com.fatecads.fatecads.repository.PedidoRepository;
import br.com.fatecads.fatecads.repository.ProdutoRepository;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public java.util.List<Pedido> findAll() {
        java.util.List<Pedido> pedidos = pedidoRepository.findAllComItens();
        for (Pedido pedido : pedidos) {
            if (pedido.getItens() == null) {
                continue;
            }
            for (ItemDoPedido item : pedido.getItens()) {
                Produto produto = item.getProduto();
                if (produto != null) {
                    produto.getImagemProduto();
                }
            }
        }
        return pedidos;
    }

    public void deleteById(Integer id) {
        pedidoRepository.deleteById(id);
    }

    // Método para criar um pedido
    @Transactional
    public Pedido salvarPedido(Pedido pedido) {
        if (pedido.getAluno() == null || pedido.getAluno().getIdAluno() == null) {
            throw new IllegalArgumentException("Aluno associado ao pedido é obrigatório.");
        }
        if (pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido deve conter ao menos um produto.");
        }

        Map<Integer, Integer> quantidadesPorProduto = new HashMap<>();
        for (ItemDoPedido item : pedido.getItens()) {
            if (item == null || item.getProduto() == null || item.getProduto().getIdProduto() == null
                    || item.getQuantidade() == null || item.getQuantidade() <= 0) {
                throw new IllegalArgumentException("Produto e quantidade válida são obrigatórios.");
            }
            try {
                quantidadesPorProduto.merge(item.getProduto().getIdProduto(), item.getQuantidade(), Math::addExact);
            } catch (ArithmeticException erro) {
                throw new IllegalArgumentException("Quantidade solicitada inválida.");
            }
        }

        Map<Integer, Produto> produtosReservados = new HashMap<>();
        for (Integer idProduto : new java.util.TreeSet<>(quantidadesPorProduto.keySet())) {
            Map.Entry<Integer, Integer> entrada = Map.entry(idProduto, quantidadesPorProduto.get(idProduto));
            Produto produto = produtoRepository.findByIdForUpdate(entrada.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            if (produto.getQuantidadeDisponivel() == null || produto.getQuantidadeDisponivel() < entrada.getValue()) {
                throw new IllegalArgumentException("Estoque insuficiente para o produto: " + produto.getDescricaoProduto());
            }
            produtosReservados.put(entrada.getKey(), produto);
        }

        pedido.setDataPedido(LocalDate.now());
        for (ItemDoPedido item : pedido.getItens()) {
            Produto produto = produtosReservados.get(item.getProduto().getIdProduto());

            item.setProduto(produto);
            item.setPreco(produto.getValorProduto());
            item.atualizarSubtotal();
            item.setPedido(pedido);
        }
        produtosReservados.forEach((id, produto) ->
                produto.setQuantidadeDisponivel(produto.getQuantidadeDisponivel() - quantidadesPorProduto.get(id)));
        pedido.atualizarTotal();
        return pedidoRepository.save(pedido);
    }
}
