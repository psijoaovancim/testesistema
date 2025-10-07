package com.algaworks.sistema_vendas.controller;

import com.algaworks.sistema_vendas.model.Produto;
import com.algaworks.sistema_vendas.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoRepository produtoRepository;

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/src/main/resources/static/uploads/";

    @GetMapping
    public String listar(Model model) {
        List<Produto> produtos = produtoRepository.findAll();
        model.addAttribute("produtos", produtos);
        return "produto-lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("produto", new Produto());
        return "produto-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Produto produto,
                         @RequestParam("imagemFile") MultipartFile imagemFile) throws IOException {

        if (!imagemFile.isEmpty()) {
            try {
                // Criar diretório se não existir
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Gerar nome único para o arquivo
                String nomeOriginal = imagemFile.getOriginalFilename();
                String nomeUnico;
                
                if (nomeOriginal != null && nomeOriginal.contains(".")) {
                    String extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
                    nomeUnico = UUID.randomUUID().toString() + extensao;
                } else {
                    // Se não conseguir obter extensão, usar .jpg como padrão
                    nomeUnico = UUID.randomUUID().toString() + ".jpg";
                }
                
                // Salvar arquivo
                Path destino = uploadPath.resolve(nomeUnico);
                imagemFile.transferTo(destino.toFile());
                
                // Definir caminho da imagem
                produto.setImagem("/uploads/" + nomeUnico);
            } catch (IOException e) {
                System.err.println("Erro ao salvar imagem: " + e.getMessage());
                // Continuar sem imagem se houver erro
            }
        }

        produtoRepository.save(produto);
        return "redirect:/produtos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Produto produto = produtoRepository.findById(id).orElseThrow();
        model.addAttribute("produto", produto);
        return "produto-form";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        produtoRepository.deleteById(id);
        return "redirect:/produtos";
    }
}
