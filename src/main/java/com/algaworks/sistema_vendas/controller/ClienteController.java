package com.algaworks.sistema_vendas.controller;

import com.algaworks.sistema_vendas.model.Cliente;
import com.algaworks.sistema_vendas.repository.ClienteRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class ClienteController {

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping("/clientes/novo")
    public String exibirFormulario(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "cliente-form";
    }

    @PostMapping("/clientes/salvar")
    public String salvarCliente(@ModelAttribute("cliente") @Valid Cliente cliente,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "cliente-form";
        }

        clienteRepository.save(cliente);
        return "redirect:/clientes";
    }

    @GetMapping("/clientes")
    public String listarClientes(Model model) {
        List<Cliente> clientes = clienteRepository.findAll();
        model.addAttribute("clientes", clientes);
        return "cliente-lista";
    }

    @GetMapping("/clientes/editar/{id}")
    public String editar(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Cliente inválido: " + id));
        model.addAttribute("cliente", cliente);
        return "cliente-form";
    }

    @GetMapping("/clientes/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        clienteRepository.deleteById(id);
        return "redirect:/clientes";
    }
}
