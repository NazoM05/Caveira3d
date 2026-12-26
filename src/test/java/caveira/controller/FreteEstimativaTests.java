package caveira.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.DadosEntrega;
import caveira.model.ItemCarrinho;
import caveira.model.OpcaoFrete;
import caveira.model.Produto;
import caveira.repository.ProdutoRepository;
import caveira.service.PedidoService;

/** Frete por CEP na página do produto: público, mesmas opções do checkout, erro humano e nada gravado. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:freteestimativa")
@AutoConfigureMockMvc
class FreteEstimativaTests {

	@Autowired MockMvc mvc;
	@Autowired PedidoService pedidos;
	@Autowired ProdutoRepository produtos;

	private Produto filamento() {
		return produtos.findAllByNomeContainingIgnoreCase("Filamento PLA FusionX 1,75 mm 1 kg Preto").get(0);
	}

	@Test
	void semLoginDevolveAsMesmasOpcoesDoCheckoutComOMotivoDoGratis() throws Exception {
		Produto p = filamento();
		DadosEntrega dados = new DadosEntrega();
		dados.setCep("94090330");
		dados.setUf("RS");
		List<OpcaoFrete> checkout = pedidos.montarResumo(List.of(new ItemCarrinho(p.getId(), "Único", 2)), dados).getOpcoesFrete();
		assertTrue(!checkout.isEmpty());

		mvc.perform(get("/frete/estimar").param("cep", "94090-330").param("uf", "rs").param("produto", p.getId().toString())
				.param("tamanho", "Único").param("quantidade", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.erro").doesNotExist())
				.andExpect(jsonPath("$.cotacao.opcoes.length()").value(checkout.size()))
				.andExpect(jsonPath("$.cotacao.opcoes[0].codigo").value(checkout.get(0).codigo()))
				.andExpect(jsonPath("$.cotacao.opcoes[0].valor").value(checkout.get(0).valor().doubleValue()))
				.andExpect(jsonPath("$.cotacao.opcoes[0].gratis").value(checkout.get(0).gratis()))
				.andExpect(jsonPath("$.minimoFreteGratis", notNullValue()));
	}

	@Test
	void cepInvalidoDaErroHumano() throws Exception {
		mvc.perform(get("/frete/estimar").param("cep", "9409").param("uf", "RS").param("produto", filamento().getId().toString()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erro").value(containsString("CEP inválido")));
	}

	@Test
	void produtoInexistenteNaoQuebra() throws Exception {
		mvc.perform(get("/frete/estimar").param("cep", "94090330").param("uf", "RS").param("produto", "999999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.erro").value(containsString("indisponível")));
	}

	@Test
	void paginaDoProdutoTemOCampoDeCep() throws Exception {
		mvc.perform(get("/detalhes/" + filamento().getId())).andExpect(status().isOk())
				.andExpect(content().string(containsString("Calcular frete e prazo")))
				.andExpect(content().string(containsString("recalculado ao confirmar o pedido")));
	}
}
