package br.com.fatecads.fatecads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import br.com.fatecads.fatecads.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.idProduto = :id")
    java.util.Optional<Produto> findByIdForUpdate(@Param("id") Integer id);
    
}
