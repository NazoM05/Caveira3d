package caveira.securityconfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** As páginas de coleção são públicas: quem não está logado abre todas sem ser mandado para o login. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:colecao-publica")
@AutoConfigureMockMvc
class ColecaoAcessoPublicoTests {

	@Autowired
	MockMvc mvc;

	@Test
	void visitanteAbreAsTresColecoesSemLogin() throws Exception {
		for (String caminho : new String[] { "/colecao/impressoras", "/colecao/filamentos", "/colecao/pecas-3d" }) {
			mvc.perform(get(caminho)).andExpect(status().isOk());
		}
	}

	@Test
	void colecoesTrazSoOsProdutosDelasEMenuComAsNovasAbas() throws Exception {
		mvc.perform(get("/colecao/filamentos")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Filamento PLA FusionX 1,75 mm 1 kg Preto")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Cavaleiro Rúnico"))))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/colecao/pecas-3d")));
		mvc.perform(get("/colecao/pecas-3d")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Estátua Cavaleiro Rúnico Cinza")));
	}

	@Test
	void menuDeFilamentosPorMaterialEMarcaFiltraAVitrine() throws Exception {
		mvc.perform(get("/home")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("class=\"sidebar-filamento-marca\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("busca=PLA%20Elegoo")));
		mvc.perform(get("/home").param("categoria", "FILAMENTO").param("busca", "PLA Elegoo")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Filamento PLA Elegoo Matte 1,75 mm 1 kg Cinza")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Filamento PLA FusionX"))));
	}

	@Test
	void homeConvidaAVisitarALojaFisica() throws Exception {
		mvc.perform(get("/home")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Venha nos visitar")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Rua Bota Fogo, 761 - Loja 12, Gravataí/RS")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Das 10h às 19h")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("https://www.google.com/maps/search/?api=1&amp;query=Rua")));
		mvc.perform(get("/outlet")).andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Venha nos visitar"))));
	}

	@Test
	void carrosselDeCampanhasNaoApareceNasColecoes() throws Exception {
		mvc.perform(get("/colecao/filamentos")).andExpect(content()
				.string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("data-promo-carrossel"))));
	}
}
