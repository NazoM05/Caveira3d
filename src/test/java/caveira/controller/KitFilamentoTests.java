package caveira.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.ItemCarrinho;
import caveira.model.Produto;
import caveira.model.ResumoCheckout;
import caveira.repository.ProdutoRepository;
import caveira.service.KitFilamento;
import caveira.service.PedidoService;

/** Kit de filamentos: faixas do painel, desconto no resumo do servidor e a página pública. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:kitfilamento")
@AutoConfigureMockMvc
class KitFilamentoTests {

	@Autowired MockMvc mvc;
	@Autowired PedidoService pedidos;
	@Autowired ProdutoRepository produtos;

	@Test
	void faixasLidasDoTextoComLimites() {
		List<KitFilamento.Faixa> f = KitFilamento.ler("10:10; 5:5% ;x:1;3:90;1:5");
		assertEquals(List.of(new KitFilamento.Faixa(5, 5), new KitFilamento.Faixa(10, 10)), f);
		assertEquals(0, KitFilamento.desconto(f, 4));
		assertEquals(5, KitFilamento.desconto(f, 9));
		assertEquals(10, KitFilamento.desconto(f, 12));
		assertEquals(List.of(), KitFilamento.ler(""));
	}

	@Test
	void cincoCarreteisMisturandoCoresGanhamOPrimeiroDesconto() {
		Produto preto = filamento("Filamento PLA FusionX 1,75 mm 1 kg Preto");
		Produto branco = filamento("Filamento PLA FusionX 1,75 mm 1 kg Branco");
		ResumoCheckout quatro = pedidos.montarResumo(List.of(item(preto, 2), item(branco, 2)), "RS");
		assertEquals(new BigDecimal("99.90"), quatro.getLinhas().get(0).getPrecoUnitario());

		ResumoCheckout cinco = pedidos.montarResumo(List.of(item(preto, 3), item(branco, 2)), "RS");
		assertEquals(new BigDecimal("94.91"), cinco.getLinhas().get(0).getPrecoUnitario()); // 99,90 - 5%
		assertEquals(new BigDecimal("99.90"), cinco.getLinhas().get(0).getPrecoOriginal());

		ResumoCheckout dez = pedidos.montarResumo(List.of(item(preto, 10)), "RS");
		assertEquals(new BigDecimal("89.91"), dez.getLinhas().get(0).getPrecoUnitario()); // 99,90 - 10%
	}

	@Test
	void paginaPublicaListaOsFilamentosEAsFaixas() throws Exception {
		mvc.perform(get("/kit-filamentos")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Monte seu kit")))
				.andExpect(content().string(containsString("5 kg ou mais")))
				.andExpect(content().string(containsString("Filamento PLA FusionX 1,75 mm 1 kg Preto")));
	}

	private Produto filamento(String nome) {
		return produtos.findAllByNomeContainingIgnoreCase(nome).get(0);
	}

	private static ItemCarrinho item(Produto p, int qtd) {
		return new ItemCarrinho(p.getId(), "Único", qtd, null);
	}
}
