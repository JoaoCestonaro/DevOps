package br.com.fatecads.fatecads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import br.com.fatecads.fatecads.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    @Query("select distinct p from Pedido p left join fetch p.aluno left join fetch p.itens i left join fetch i.produto")
    List<Pedido> findAllComItens();
    
}
