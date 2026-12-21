package caveira.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import caveira.model.Categoria;
import caveira.repository.ProdutoRepository;
import caveira.service.PedidoService;

/** "Monte seu kit": escolhe carretéis (cores iguais ou diferentes) e vê o desconto por quantidade. */
@Controller
public class KitFilamentoController {

	private final ProdutoRepository produtos;
	private final PedidoService pedidos;

	public KitFilamentoController(ProdutoRepository produtos, PedidoService pedidos) {
		this.produtos = produtos;
		this.pedidos = pedidos;
	}

	@GetMapping("/kit-filamentos")
	public String pagina(Model model) {
		model.addAttribute("filamentos", produtos.findByStatusTrueAndCategoriaAndOutletFalseOrderByNomeAsc(Categoria.FILAMENTO));
		model.addAttribute("faixas", pedidos.faixasKit());
		return "kit-filamentos";
	}
}
