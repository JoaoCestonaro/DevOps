package br.com.fatecads.fatecads.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.ModelMap;
import br.com.fatecads.fatecads.service.ProdutoService;

@Controller
public class HomeClienteController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping("/homecliente")
    public String homeCliente(Model model) {
        model.addAttribute("produtos", produtoService.findAll());
        return "homecliente";
    }

    @PostMapping("/homecliente/erro-pedido")
    public String erroPedido(@RequestParam String mensagem, ModelMap model) {
        model.addAttribute("produtos", produtoService.findAll());
        model.addAttribute("pedidoErro", mensagem);
        return "homecliente";
    }
}
