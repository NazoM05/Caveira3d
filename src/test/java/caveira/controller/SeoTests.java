package caveira.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.Categoria;
import caveira.model.Genero;
import caveira.model.Produto;
import caveira.repository.ProdutoRepository;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:seo")
@AutoConfigureMockMvc
class SeoTests {

	@Autowired
	MockMvc mvc;
	@Autowired
	ProdutoRepository produtos;

	@Test
	void robotsTiraAreaPrivadaEApontaOSitemap() throws Exception {
		mvc.perform(get("/robots.txt")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Disallow: /admin")))
				.andExpect(content().string(containsString("Disallow: /checkout")))
				.andExpect(content().string(containsString("Sitemap: http://localhost/sitemap.xml")));
	}

	@Test
	void sitemapTemPaginasPublicasEProdutoAtivoMasNaoInativo() throws Exception {
		Produto inativo = new Produto();
		inativo.setNome("Peça Inativa Sitemap");
		inativo.setPreco(10f);
		inativo.setCategoria(Categoria.MINIATURA);
		inativo.setGenero(Genero.UNISSEX);
		inativo.setStatus(false);
		Long id = produtos.save(inativo).getId();
		Long ativo = produtos.findByStatusTrueAndNomeStartingWithOrderByIdAsc("").get(0).getId();

		mvc.perform(get("/sitemap.xml")).andExpect(status().isOk())
				.andExpect(content().string(containsString("<loc>http://localhost/orcamento</loc>")))
				.andExpect(content().string(containsString("<loc>http://localhost/detalhes/" + ativo + "</loc>")))
				.andExpect(content().string(not(containsString("/detalhes/" + id + "</loc>"))))
				.andExpect(content().string(not(containsString("/admin"))));
	}

	@Test
	void guiaDeFilamentosAbertoATodosComOsTresMateriaisENoSitemap() throws Exception {
		mvc.perform(get("/guia-de-filamentos")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Qual filamento usar?")))
				.andExpect(content().string(containsString("PETG")))
				.andExpect(content().string(containsString("PLA Silk")))
				.andExpect(content().string(containsString("guia-tabela")));
		mvc.perform(get("/sitemap.xml")).andExpect(content().string(containsString("/guia-de-filamentos</loc>")));
		mvc.perform(get("/home")).andExpect(content().string(containsString("href=\"/guia-de-filamentos\"")));
	}
}
