package caveira.securityconfig;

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

/** Páginas de coleção abrem com a faixa (foto, nome e frase da campanha). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:faixa-colecao")
@AutoConfigureMockMvc
class FaixaColecaoTests {

	@Autowired
	MockMvc mvc;

	@Test
	void faixaDaColecaoTrocaOsMarcadoresPelosValoresDasConfiguracoes() throws Exception {
		mvc.perform(get("/colecao/impressoras")).andExpect(status().isOk())
				.andExpect(content().string(containsString("sem juros")))
				.andExpect(content().string(not(containsString("{parcelas}"))))
				.andExpect(content().string(not(containsString("{freteSul}"))));
	}

	@Test
	void colecoesFixasMostramAFaixa() throws Exception {
		// A busca deixa na tela só os bustos, que o teste confere
		mvc.perform(get("/colecao/pecas-3d").param("busca", "Busto")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")))
				.andExpect(content().string(containsString("bustos e miniaturas de personagens")))
				.andExpect(content().string(containsString("/img/faixa-pecas-3d.jpg")))
				.andExpect(content().string(containsString("Busto Pirata Caveira Dourado")))
				.andExpect(content().string(containsString("Busto Astronauta Explorador Cinza")))
				.andExpect(content().string(containsString("Busto Bruxa da Floresta Branco")));
		mvc.perform(get("/sobre")).andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"/colecao/pecas-3d\"")));
		mvc.perform(get("/colecao/impressoras")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")));
		mvc.perform(get("/colecao/filamentos")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")));
	}
}
