package com.algaworks.sistema_vendas.repository;

import com.algaworks.sistema_vendas.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    
    @Query("SELECT MONTH(p.dataPedido), SUM(p.valorTotal) FROM Pedido p GROUP BY MONTH(p.dataPedido)")
    List<Object[]> totalVendasPorMes();
    
    @Query("SELECT p.cliente.nome, SUM(p.valorTotal) FROM Pedido p GROUP BY p.cliente.nome ORDER BY SUM(p.valorTotal) DESC")
    List<Object[]> totalVendasPorCliente();
    
    @Query("SELECT SUM(p.valorTotal) FROM Pedido p")
    BigDecimal totalFaturado();
}