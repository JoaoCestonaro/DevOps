package br.com.fatecads.fatecads.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import br.com.fatecads.fatecads.entity.Aluno;
import br.com.fatecads.fatecads.entity.Pedido;
import br.com.fatecads.fatecads.entity.Produto;
import br.com.fatecads.fatecads.entity.Usuario;
import br.com.fatecads.fatecads.repository.UsuarioRepository;
import br.com.fatecads.fatecads.repository.AlunoRepository;
import br.com.fatecads.fatecads.service.AlunoService;
import br.com.fatecads.fatecads.service.PedidoService;
import br.com.fatecads.fatecads.service.ProdutoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PathVariable;


@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @PostMapping
    @ResponseBody
    public java.util.Map<String, Object> salvarPedido(@RequestBody Pedido pedido) {
        org.springframework.security.core.Authentication autenticacao =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao != null && autenticacao.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER"))) {
            Usuario usuario = usuarioRepository.findByLoginUsuario(autenticacao.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Usuário autenticado não encontrado."));
            Aluno aluno = alunoService.findByEmail(usuario.getEmailUsuario());
            if (aluno == null) {
                throw new IllegalArgumentException("Não existe aluno vinculado ao e-mail deste usuário.");
            }
            pedido.setAluno(aluno);
        } else {
            Integer alunoId = pedido.getAluno() == null ? null : pedido.getAluno().getIdAluno();
            if (alunoId == null) {
                throw new IllegalArgumentException("Selecione um aluno para o pedido.");
            }
            pedido.setAluno(alunoRepository.findById(alunoId)
                    .orElseThrow(() -> new IllegalArgumentException("Aluno não encontrado.")));
        }
        Pedido pedidoSalvo = pedidoService.salvarPedido(pedido);
        return java.util.Map.of(
                "idPedido", pedidoSalvo.getIdPedido(),
                "dataPedido", pedidoSalvo.getDataPedido(),
                "totalPedido", pedidoSalvo.getTotalPedido());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public java.util.Map<String, String> tratarErroDeValidacao(IllegalArgumentException erro) {
        return java.util.Map.of("erro", erro.getMessage());
    }

    // Método para abrir a tela de cadastro de pedidos
    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("pedido", new Pedido());
        
        // Alunos
        boolean cliente = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER"));
        if (!cliente) {
            List<Aluno> alunos = alunoService.findAll();
            model.addAttribute("alunos", alunos);
        }

        // Produtos
        List<Produto> produtos = produtoService.findAll();
        model.addAttribute("produtos", produtos);
        return cliente ? "redirect:/homecliente" : "pedido/formularioPedido";
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidoService.findAll());
        return "pedido/listarPedido";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id) {
        pedidoService.deleteById(id);
        return "redirect:/pedidos/listar";
    }
    
}
