package com.algaworks.sistema_vendas.controller;

import com.algaworks.sistema_vendas.model.*;
import com.algaworks.sistema_vendas.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/exportar")
public class ExportacaoController {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ProdutoRepository produtoRepository;
    
    @Autowired
    private ItemPedidoRepository itemPedidoRepository;

    // Exportar vendas (pedidos)
    @GetMapping("/vendas")
    public ResponseEntity<String> exportarVendas() throws IOException {
        List<Pedido> pedidos = pedidoRepository.findAll();

        StringBuilder csv = new StringBuilder("ID;Cliente;Data;ValorTotal\n");
        for (Pedido p : pedidos) {
            csv.append(p.getId()).append(";")
               .append(p.getCliente().getNome()).append(";")
               .append(p.getDataPedido().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append(";")
               .append(p.getValorTotal()).append("\n");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=vendas.csv");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv.toString());
    }

    // Exportar clientes
    @GetMapping("/clientes")
    public ResponseEntity<String> exportarClientes() throws IOException {
        List<Cliente> clientes = clienteRepository.findAll();

        StringBuilder csv = new StringBuilder("ID;Nome;Email;Telefone;DataCadastro\n");
        for (Cliente c : clientes) {
            csv.append(c.getId()).append(";")
               .append(c.getNome()).append(";")
               .append(c.getEmail()).append(";")
               .append(c.getTelefone()).append(";")
               .append(c.getDataCadastro().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=clientes.csv");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv.toString());
    }

    // Exportar produtos
    @GetMapping("/produtos")
    public ResponseEntity<String> exportarProdutos() throws IOException {
        List<Produto> produtos = produtoRepository.findAll();

        StringBuilder csv = new StringBuilder("ID;Nome;Preco;Estoque;Vendidos\n");
        for (Produto p : produtos) {
            csv.append(p.getId()).append(";")
               .append(p.getNome()).append(";")
               .append(p.getPreco()).append(";")
               .append(p.getEstoque()).append(";")
               .append(p.getVendidos()).append("\n");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=produtos.csv");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv.toString());
    }

    // Exportar itens de pedidos (produtos mais vendidos)
    @GetMapping("/itens-pedidos")
    public ResponseEntity<String> exportarItensPedidos() throws IOException {
        List<ItemPedido> itens = itemPedidoRepository.findAll();

        StringBuilder csv = new StringBuilder("ID;PedidoID;Produto;Quantidade;Subtotal\n");
        for (ItemPedido item : itens) {
            csv.append(item.getId()).append(";")
               .append(item.getPedido().getId()).append(";")
               .append(item.getProduto().getNome()).append(";")
               .append(item.getQuantidade()).append(";")
               .append(item.getSubtotal()).append("\n");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=itens_pedidos.csv");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv.toString());
    }

    // Exportar relatório completo (todos os dados)
    @GetMapping("/relatorio-completo")
    public ResponseEntity<String> exportarRelatorioCompleto() throws IOException {
        List<Pedido> pedidos = pedidoRepository.findAll();

        StringBuilder csv = new StringBuilder("PedidoID;Cliente;DataPedido;Produto;Quantidade;PrecoUnitario;Subtotal;ValorTotal\n");
        for (Pedido pedido : pedidos) {
            for (ItemPedido item : pedido.getItens()) {
                csv.append(pedido.getId()).append(";")
                   .append(pedido.getCliente().getNome()).append(";")
                   .append(pedido.getDataPedido().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append(";")
                   .append(item.getProduto().getNome()).append(";")
                   .append(item.getQuantidade()).append(";")
                   .append(item.getProduto().getPreco()).append(";")
                   .append(item.getSubtotal()).append(";")
                   .append(pedido.getValorTotal()).append("\n");
            }
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=relatorio_completo.csv");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv.toString());
    }

    // Endpoint para obter dados em JSON (para Power BI)
    @GetMapping("/vendas/json")
    public ResponseEntity<List<Pedido>> exportarVendasJson() {
        List<Pedido> pedidos = pedidoRepository.findAll();
        return ResponseEntity.ok(pedidos);
    }

    // Endpoint para obter dados de clientes em JSON
    @GetMapping("/clientes/json")
    public ResponseEntity<List<Cliente>> exportarClientesJson() {
        List<Cliente> clientes = clienteRepository.findAll();
        return ResponseEntity.ok(clientes);
    }

    // Endpoint para obter dados de produtos em JSON
    @GetMapping("/produtos/json")
    public ResponseEntity<List<Produto>> exportarProdutosJson() {
        List<Produto> produtos = produtoRepository.findAll();
        return ResponseEntity.ok(produtos);
    }
}
