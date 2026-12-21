package caveira.config;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import caveira.model.Aparencia;
import caveira.model.Campanha;
import caveira.model.Recursos;
import caveira.service.AparenciaService;
import caveira.service.CampanhaService;
import caveira.service.PedidoService;
import caveira.service.TextosDinamicos;
import caveira.service.RecursosService;
import caveira.service.PersonalizacaoService;
import caveira.repository.ConfiguracaoCashbackRepository;

/**
 * Disponibiliza em todos os templates:
 *   site               identidade visual (cor e logo)
 *   txt                textos do site (personalizados ou padrão), por chave: ${txt['pg.login.h2']}
 *   anuncios           avisos da barra do topo que não estão em branco
 *   colecoesMenu       coleções no ar (menu lateral e rodapé), na ordem de Configurações › Campanhas
 *   redes, whatsappLink  links do rodapé validados (só https e wa.me)
 * Os textos já chegam com {freteSul}, {freteDemais}, {freteFixo} e {parcelas} trocados (ver TextosDinamicos).
 *   personalizacaoCss  cores personalizadas de cada item e de cada página
 */
@ControllerAdvice
public class AparenciaAdvice {

	private final AparenciaService aparenciaService;
	private final PersonalizacaoService personalizacaoService;
	private final ConfiguracaoCashbackRepository cashbackRepository;
	private final RecursosService recursosService;
	private final CampanhaService campanhaService;

	public AparenciaAdvice(AparenciaService aparenciaService, PersonalizacaoService personalizacaoService, ConfiguracaoCashbackRepository cashbackRepository,
			RecursosService recursosService, CampanhaService campanhaService) {
		this.recursosService = recursosService;
		this.campanhaService = campanhaService;
		this.aparenciaService = aparenciaService;
		this.personalizacaoService = personalizacaoService;
		this.cashbackRepository = cashbackRepository;
	}

	/** Endereço público do site (https no Render), para links absolutos das prévias de compartilhamento. */
	@ModelAttribute("siteBaseUrl")
	public String siteBaseUrl() {
		try {
			return org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
		} catch (IllegalStateException semRequisicao) {
			return "";
		}
	}

	@ModelAttribute("site")
	public Aparencia site() {
		return aparenciaService.obter();
	}

	@ModelAttribute("txt")
	public Map<String, String> txt() {
		return TextosDinamicos.aplicar(personalizacaoService.textos(), PedidoService.regrasFrete(),
				recursosService.obter().parcelas());
	}

	@ModelAttribute("anuncios")
	public List<String> anuncios() {
		return TextosDinamicos.anuncios(personalizacaoService.anuncios(), PedidoService.regrasFrete(),
				recursosService.obter().parcelas());
	}

	/** Coleções que aparecem no menu lateral e no rodapé: as campanhas no ar (nome e link vêm da campanha). */
	@ModelAttribute("colecoesMenu")
	public List<Campanha> colecoesMenu() {
		java.time.LocalDate hoje = CampanhaService.hoje();
		var regras = PedidoService.regrasFrete();
		int parcelas = recursosService.obter().parcelas();
		return campanhaService.todas().stream().filter(c -> c.noAr(hoje)).map(c -> TextosDinamicos.aplicar(c, regras, parcelas)).toList();
	}

	@org.springframework.beans.factory.annotation.Autowired(required = false)
	private caveira.repository.ProdutoRepository produtoRepository;

	/** Menu "Filamentos": material → marcas à venda; o link abre a vitrine filtrada por categoria e busca "PLA FusionX". */
	@ModelAttribute("filamentosMenu")
	public Map<String, List<String>> filamentosMenu() {
		Map<String, List<String>> menu = new java.util.LinkedHashMap<>();
		if (produtoRepository == null) return menu;
		for (Object[] l : produtoRepository.materiaisEMarcasDeFilamento()) {
			menu.computeIfAbsent((String) l[0], k -> new java.util.ArrayList<>()).add((String) l[1]);
		}
		return menu;
	}

	/** Menu "Impressoras": marcas das impressoras à venda (link abre a vitrine de impressoras com a busca da marca). */
	@ModelAttribute("impressorasMenu")
	public List<String> impressorasMenu() {
		return produtoRepository == null ? List.of() : produtoRepository.marcasDeImpressora();
	}

	/** Redes sociais do rodapé: só os endereços https preenchidos em Configurações › Textos do site. */
	@ModelAttribute("redes")
	public Map<String, String> redes() {
		Map<String, String> r = new java.util.LinkedHashMap<>();
		for (String rede : List.of("Facebook", "Instagram", "Tiktok", "Youtube")) {
			String link = TextosDinamicos.linkRede(personalizacaoService.texto("geral.rede" + rede));
			if (link != null) {
				r.put(rede, link);
			}
		}
		return r;
	}

	@ModelAttribute("whatsappLink")
	public String whatsappLink() {
		return TextosDinamicos.linkWhatsapp(personalizacaoService.texto("geral.whatsappNumero"));
	}

	@ModelAttribute("cashbackAtivo")
	public boolean cashbackAtivo() {
		return cashbackRepository.findById(1L).map(c -> c.isAtivo()).orElse(false);
	}

	@ModelAttribute("personalizacaoCss")
	public String personalizacaoCss() {
		return personalizacaoService.css(aparenciaService.obter());
	}

	/** Recursos ligados/desligados e opções de acessibilidade (ver Configurações > Recursos e acessibilidade). */
	@ModelAttribute("recursos")
	public Recursos recursos() {
		return recursosService.obter();
	}

	/** Banners do carrossel da home: campanhas no ar. */
	@ModelAttribute("campanhasHome")
	public List<Campanha> campanhasHome() {
		// {parcelas}, {freteSul}... no texto e no botão do banner acompanham as Configurações
		var regras = PedidoService.regrasFrete();
		int parcelas = recursosService.obter().parcelas();
		return campanhaService.noCarrossel().stream().map(c -> TextosDinamicos.aplicar(c, regras, parcelas)).toList();
	}

	/** Cor de destaque de cada campanha (CSS gerado só com valores validados). */
	@ModelAttribute("campanhasCss")
	public String campanhasCss() {
		return campanhaService.cssAcentos();
	}
}
