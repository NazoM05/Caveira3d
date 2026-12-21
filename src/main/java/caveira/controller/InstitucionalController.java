package caveira.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import caveira.service.FreteService;
import caveira.service.PedidoService;
import caveira.model.PrazoEntrega;
import caveira.service.PrazoEntregaService;
import caveira.service.PrazoRealService;
import caveira.service.PrazoRealService.PrazoReal;
import caveira.service.ProdutoService;

/** Páginas institucionais do rodapé (públicas). */
@Controller
public class InstitucionalController {

	private final PrazoEntregaService prazoEntregaService;

	private final PrazoRealService prazoRealService;
	private final FreteService freteService;
	private final ProdutoService produtoService;

	/** Linha da tabela/mapa: a estimativa do estado e, quando há entregas suficientes, a média real da loja. */
	public record PrazoEstado(PrazoEntrega base, PrazoReal real) {
		public String uf() { return base.uf(); }
		public String nome() { return base.nome(); }
		public String regiao() { return base.regiao(); }
		public int diasMin() { return base.diasMin(); }
		public int diasMax() { return base.diasMax(); }
		public String descricao() { return base.getDescricao(); }
		public boolean temReal() { return real != null; }
		/** "4,2" (vírgula decimal). */
		public String mediaTexto() { return real == null ? "" : String.valueOf(real.mediaDias()).replace('.', ','); }
		public int entregas() { return real == null ? 0 : real.entregas(); }
	}

	public InstitucionalController(PrazoEntregaService prazoEntregaService, PrazoRealService prazoRealService,
			FreteService freteService, ProdutoService produtoService) {
		this.freteService = freteService;
		this.prazoEntregaService = prazoEntregaService;
		this.prazoRealService = prazoRealService;
		this.produtoService = produtoService;
	}

	// Valores de frete vêm da mesma regra da finalização da compra, então a página nunca fica desatualizada
	@ModelAttribute("freteGratisSul")
	public BigDecimal freteGratisSul() {
		return PedidoService.regrasFrete().gratisSul();
	}

	@ModelAttribute("freteGratisDemais")
	public BigDecimal freteGratisDemais() {
		return PedidoService.regrasFrete().gratisDemais();
	}

	@ModelAttribute("valorFrete")
	public BigDecimal valorFrete() {
		return PedidoService.regrasFrete().valorPadrao();
	}

	@GetMapping("/sobre")
	public String sobre(Model model) {
		model.addAttribute("paginaInstitucional", "sobre");
		model.addAttribute("categoriasPorMarca", produtoService.categoriasPorMarcaAtivas());
		return "institucional/sobre";
	}

	@GetMapping("/frete-e-entrega")
	public String frete(Model model) {
		model.addAttribute("paginaInstitucional", "frete");
		Map<String, PrazoReal> reais = prazoRealService.porEstado();
		List<PrazoEstado> prazos = prazoEntregaService.listar().stream().map(p -> new PrazoEstado(p, reais.get(p.uf()))).toList();
		model.addAttribute("prazos", prazos);
		model.addAttribute("minimoEntregas", PrazoRealService.MINIMO_ENTREGAS);
		model.addAttribute("ufsSul", String.join(",", PedidoService.UFS_SUL));
		model.addAttribute("freteTransportadora", freteService.cotaPorTransportadora());
		return "institucional/frete-e-entrega";
	}

	@GetMapping("/guia-de-filamentos")
	public String guiaFilamentos(Model model) {
		model.addAttribute("paginaInstitucional", "guia");
		model.addAttribute("materiais", caveira.model.Material.values());
		model.addAttribute("filamentos", produtoService.filamentosAtivos());
		return "institucional/guia-de-filamentos";
	}

	@GetMapping("/trocas-e-devolucoes")
	public String trocas(Model model) {
		model.addAttribute("paginaInstitucional", "trocas");
		return "institucional/trocas-e-devolucoes";
	}

	@GetMapping("/politica-de-privacidade")
	public String privacidade(Model model) {
		model.addAttribute("paginaInstitucional", "privacidade");
		return "institucional/politica-de-privacidade";
	}

	@GetMapping("/termos-e-condicoes")
	public String termos(Model model) {
		model.addAttribute("paginaInstitucional", "termos");
		return "institucional/termos-e-condicoes";
	}
}
