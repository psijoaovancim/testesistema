package com.algaworks.sistema_vendas.controller;

import com.algaworks.sistema_vendas.repository.ClienteRepository;
import com.algaworks.sistema_vendas.repository.ProdutoRepository;
import com.algaworks.sistema_vendas.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("totalProdutos", produtoRepository.count());
        model.addAttribute("totalEstoque", produtoRepository.sumEstoque() != null ? produtoRepository.sumEstoque() : 0L);
        model.addAttribute("totalPedidos", pedidoRepository.count());
        model.addAttribute("totalFaturado", pedidoRepository.totalFaturado() != null ? pedidoRepository.totalFaturado() : BigDecimal.ZERO);
        model.addAttribute("ultimoPedido", pedidoRepository.findAll().stream().findFirst().orElse(null));
        model.addAttribute("anoAtual", Calendar.getInstance().get(Calendar.YEAR));
        return "dashboard";
    }

    // Gráfico de barras - cadastros por mês
    @GetMapping("/dados-clientes/{ano}")
    @ResponseBody
    public Map<String, Object> dadosClientesPorAno(@PathVariable int ano) {
        List<Object[]> resultado = clienteRepository.contarPorMes(ano);

        List<String> meses = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        String[] nomesMeses = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};
        for (Object[] row : resultado) {
            int mes = ((Number) row[0]).intValue();
            meses.add(nomesMeses[mes - 1]);
            valores.add(((Number) row[1]).longValue());
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("labels", meses);
        dados.put("valores", valores);
        return dados;
    }

    // Gráfico de pizza - DDDs
    @GetMapping("/dados-ddd")
    @ResponseBody
    public Map<String, Object> dadosDDD() {
        List<Object[]> resultado = clienteRepository.contarPorDDD();

        List<String> ddds = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Object[] row : resultado) {
            ddds.add((String) row[0]);
            valores.add(((Number) row[1]).longValue());
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("labels", ddds);
        dados.put("valores", valores);
        return dados;
    }

    // Gráfico de estoque por produto
    @GetMapping("/dados-produtos/estoque")
    @ResponseBody
    public Map<String, Object> dadosEstoque() {
        List<Object[]> resultado = produtoRepository.obterEstoquePorProduto();
        List<String> nomes = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Object[] row : resultado) {
            nomes.add((String) row[0]);
            valores.add(((Number) row[1]).longValue());
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("labels", nomes);
        dados.put("valores", valores);
        return dados;
    }

    // Gráfico de produtos mais vendidos
    @GetMapping("/dados-produtos/vendidos")
    @ResponseBody
    public Map<String, Object> dadosVendidos() {
        List<Object[]> resultado = produtoRepository.obterMaisVendidos();
        List<String> nomes = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Object[] row : resultado) {
            nomes.add((String) row[0]);
            valores.add(((Number) row[1]).longValue());
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("labels", nomes);
        dados.put("valores", valores);
        return dados;
    }

    // Gráfico de vendas mensais
    @GetMapping("/dados-vendas/mensal")
    @ResponseBody
    public Map<String, Object> vendasMensais() {
        List<Object[]> resultado = pedidoRepository.totalVendasPorMes();
        List<String> meses = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();

        String[] nomesMeses = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};

        for (Object[] row : resultado) {
            int mes = ((Number) row[0]).intValue();
            meses.add(nomesMeses[mes - 1]);
            valores.add((BigDecimal) row[1]);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("labels", meses);
        data.put("valores", valores);
        return data;
    }

    // Gráfico de vendas por cliente
    @GetMapping("/dados-vendas/cliente")
    @ResponseBody
    public Map<String, Object> vendasPorCliente() {
        List<Object[]> resultado = pedidoRepository.totalVendasPorCliente();
        List<String> clientes = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();

        for (Object[] row : resultado) {
            clientes.add((String) row[0]);
            valores.add((BigDecimal) row[1]);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("labels", clientes);
        data.put("valores", valores);
        return data;
    }

}
