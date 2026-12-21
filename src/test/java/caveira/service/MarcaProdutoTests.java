package caveira.service;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Marca do produto: o cadastro oferece as marcas existentes e aceita uma nova, sem duplicar por maiúscula/minúscula. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:marcas")
@AutoConfigureMockMvc
class MarcaProdutoTests {

	@Autowired
	ProdutoService produtoService;
	@Autowired
	MockMvc mvc;

	@Test
	void marcaDigitadaUsaAGrafiaDaExistenteOuViraNova() {
		assertTrue(produtoService.marcas().containsAll(java.util.List.of("FusionX", "Elegoo", "Bambu Lab", "Creality")));
		assertEquals("FusionX", produtoService.normalizarMarca("  fusionx "));
		assertEquals("Bambu Lab", produtoService.normalizarMarca("bambu   lab"));
		assertEquals("Voolt3D", produtoService.normalizarMarca(" Voolt3D"));
		assertNull(produtoService.normalizarMarca("   "));
	}

	@Test
	void marcasDaPaginaInstitucionalCorrespondemAProdutosAtivos() {
		var marcasAtivas = produtoService.categoriasPorMarcaAtivas();
		assertTrue(marcasAtivas.get("Creality").contains("IMPRESSORA"));
		assertTrue(marcasAtivas.get("FusionX").contains("FILAMENTO"));
	}

	@Test
	void menuDaLojaTemImpressorasPorMarca() throws Exception {
		mvc.perform(get("/home")).andExpect(status().isOk())
				.andExpect(content().string(containsString("categoria=IMPRESSORA&amp;busca=Creality")))
				.andExpect(content().string(containsString("categoria=IMPRESSORA&amp;busca=Bambu%20Lab")));
	}

	@Test
	void paginaSobreMostraMarcasReaisDoCatalogoPorCategoria() throws Exception {
		mvc.perform(get("/sobre")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Marcas reconhecidas no universo 3D")))
				.andExpect(content().string(containsString("FusionX")))
				.andExpect(content().string(containsString("Creality")))
				.andExpect(content().string(containsString("Bambu Lab")))
				.andExpect(content().string(containsString("Ver filamentos")));
	}

	@Test
	void cadastroMostraAsMarcasExistentesEOCampoDeMarcaNova() throws Exception {
		mvc.perform(get("/admin/produto/cadastrar").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"marca\" value=\"FusionX\"")))
				.andExpect(content().string(containsString("name=\"marcaNova\"")))
				// cada marca diz em que categorias aparece; a tela mostra só as da categoria escolhida
				.andExpect(content().string(containsString("data-categorias=\"FILAMENTO IMPRESSORA\"")))
				.andExpect(content().string(containsString("data-categorias=\"IMPRESSORA\"")));
		assertEquals("FILAMENTO", produtoService.categoriasPorMarca().get("FusionX"));
		assertEquals("IMPRESSORA", produtoService.categoriasPorMarca().get("Creality"));
		mvc.perform(get("/admin/produto/editar/25").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("value=\"Creality\" checked=\"checked\"")));
	}
}
