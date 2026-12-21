package caveira.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import caveira.repository.ProdutoRepository;

/** robots.txt e sitemap.xml para buscadores: só páginas públicas e produtos ativos; conta, carrinho e admin ficam de fora. */
@RestController
public class SeoController {

	static final List<String> PAGINAS = List.of("/", "/colecao/impressoras", "/colecao/filamentos", "/colecao/pecas-3d", "/outlet",
			"/orcamento", "/kit-filamentos", "/guia-de-filamentos", "/sobre", "/frete-e-entrega", "/trocas-e-devolucoes", "/politica-de-privacidade", "/termos-e-condicoes");

	private final ProdutoRepository produtos;

	public SeoController(ProdutoRepository produtos) {
		this.produtos = produtos;
	}

	private static String base() {
		return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
	}

	@GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
	public String robots() {
		return """
				User-agent: *
				Disallow: /admin
				Disallow: /checkout
				Disallow: /carrinho
				Disallow: /perfil
				Disallow: /meus-pedidos
				Disallow: /carteira
				Disallow: /favoritos
				Disallow: /pedido
				Disallow: /pesquisa
				Sitemap: %s/sitemap.xml
				""".formatted(base());
	}

	@GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
	public String sitemap() {
		String base = base();
		StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
		PAGINAS.forEach(p -> xml.append("  <url><loc>").append(base).append(p).append("</loc></url>\n"));
		produtos.findByStatusTrueAndNomeStartingWithOrderByIdAsc("")
				.forEach(p -> xml.append("  <url><loc>").append(base).append("/detalhes/").append(p.getId()).append("</loc></url>\n"));
		return xml.append("</urlset>\n").toString();
	}
}
