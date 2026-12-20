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
		// Peças 3D tem 35 produtos (mais de uma página): a busca deixa na tela os que o teste confere
		mvc.perform(get("/colecao/pecas-3d").param("busca", "Mesa")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")))
				.andExpect(content().string(containsString("vasos e organizadores")))
				.andExpect(content().string(containsString("/img/faixa-pecas-3d.jpg")))
				.andExpect(content().string(containsString("Suporte de Fone de Ouvido de Mesa Dourado")))
				.andExpect(content().string(containsString("Suporte de Fone de Ouvido de Mesa Preto")))
				.andExpect(content().string(containsString("Organizador de Cabos de Mesa Branco")));
		mvc.perform(get("/sobre")).andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"/colecao/pecas-3d\"")));
		mvc.perform(get("/colecao/impressoras")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")));
		mvc.perform(get("/colecao/filamentos")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")));
	}
}
