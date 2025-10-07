package com.algaworks.sistema_vendas.controller;

import com.algaworks.sistema_vendas.model.*;
import com.algaworks.sistema_vendas.repository.*;
import com.algaworks.sistema_vendas.service.report.RelatorioPedidoService;
import com.itextpdf.text.DocumentException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private RelatorioPedidoService relatorioPedidoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidoRepository.findAll());
        return "pedido-lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("pedido", new Pedido());
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("produtos", produtoRepository.findAll());
        return "pedido-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Pedido pedido,
                         @RequestParam("produtoId") List<Long> produtosIds,
                         @RequestParam("quantidade") List<Integer> quantidades,
                         RedirectAttributes redirect) {

        BigDecimal total = BigDecimal.ZERO;
        
        // Inicializar lista de itens se for null
        if (pedido.getItens() == null) {
            pedido.setItens(new java.util.ArrayList<>());
        }

        for (int i = 0; i < produtosIds.size(); i++) {
            Produto produto = produtoRepository.findById(produtosIds.get(i)).orElseThrow();
            Integer qtd = quantidades.get(i);
            BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(qtd));

            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(qtd);
            item.setSubtotal(subtotal);

            produto.setEstoque(produto.getEstoque() - qtd); // atualiza estoque
            produtoRepository.save(produto);

            total = total.add(subtotal);
            pedido.getItens().add(item);
        }

        pedido.setValorTotal(total);
        pedidoRepository.save(pedido);

        redirect.addFlashAttribute("sucesso", "Pedido registrado com sucesso!");
        return "redirect:/pedidos";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        pedidoRepository.deleteById(id);
        return "redirect:/pedidos";
    }

    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> gerarPDF(@PathVariable Long id) throws DocumentException, IOException {
        Pedido pedido = pedidoRepository.findById(id).orElseThrow();
        ByteArrayInputStream bis = relatorioPedidoService.gerarPDF(pedido);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pedido_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bis.readAllBytes());
    }

    @GetMapping("/excel/{id}")
    public ResponseEntity<byte[]> gerarExcel(@PathVariable Long id) throws IOException {
        Pedido pedido = pedidoRepository.findById(id).orElseThrow();
        ByteArrayInputStream bis = relatorioPedidoService.gerarExcel(pedido);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pedido_" + id + ".xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bis.readAllBytes());
    }
}