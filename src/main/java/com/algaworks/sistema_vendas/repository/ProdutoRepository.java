package com.algaworks.sistema_vendas.repository;

import com.algaworks.sistema_vendas.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    @Query("SELECT p.nome, p.estoque FROM Produto p ORDER BY p.nome")
    List<Object[]> obterEstoquePorProduto();
    
    @Query("SELECT p.nome, p.vendidos FROM Produto p ORDER BY p.vendidos DESC")
    List<Object[]> obterMaisVendidos();
    
    @Query("SELECT SUM(p.estoque) FROM Produto p")
    Long sumEstoque();
}
