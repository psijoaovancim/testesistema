package com.algaworks.sistema_vendas.controller;

import com.algaworks.sistema_vendas.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {

    @Autowired
    private PedidoRepository pedidoRepository;

    @GetMapping
    public String relatorios(Model model) {
        // Busca o último pedido para exibir no link
        model.addAttribute("ultimoPedido", pedidoRepository.findAll().stream().findFirst().orElse(null));
        return "relatorios";
    }

    @GetMapping("/gerar")
    public String gerarRelatorio() {
        // Funcionalidade em desenvolvimento
        return "redirect:/relatorios";
    }
}