package com.algaworks.sistema_vendas.repository;

import com.algaworks.sistema_vendas.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("SELECT EXTRACT(MONTH FROM c.dataCadastro) AS mes, COUNT(c) AS total " +
           "FROM Cliente c WHERE EXTRACT(YEAR FROM c.dataCadastro) = :ano " +
           "GROUP BY EXTRACT(MONTH FROM c.dataCadastro) ORDER BY mes")
    List<Object[]> contarPorMes(int ano);

    @Query("SELECT SUBSTRING(c.telefone, 2, 2) AS ddd, COUNT(c) AS total " +
           "FROM Cliente c GROUP BY SUBSTRING(c.telefone, 2, 2) ORDER BY total DESC")
    List<Object[]> contarPorDDD();

}
