package caveira.service;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.Produto;
import caveira.repository.ProdutoRepository;

/** Especificações técnicas (impressora/filamento): campo opcional e aparado, página mostra só o cadastrado. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:especificacoes")
@AutoConfigureMockMvc
class EspecificacoesProdutoTests {

	@Autowired MockMvc mvc;
	@Autowired ProdutoRepository produtos;

	@Test
	void campoEhAparadoELimitado() {
		Produto form = new Produto();
		form.setEspecificacoes("  \n \r\n ");
		ProdutoService.validarFicha(form);
		assertNull(form.getEspecificacoes());

		form.setEspecificacoes("  Área de impressão:  220 x 220 x 250 mm \r\n\n  Velocidade: 250 mm/s  \n" + "x".repeat(200));
		ProdutoService.validarFicha(form);
		assertEquals("Área de impressão:  220 x 220 x 250 mm\nVelocidade: 250 mm/s\n" + "x".repeat(120), form.getEspecificacoes());

		form.setEspecificacoes("a: b\n".repeat(30));
		ProdutoService.validarFicha(form);
		assertEquals(20, form.getEspecificacoes().split("\n").length);
	}

	@Test
	void listaSeparaRotuloEValor() {
		Produto p = new Produto();
		p.setEspecificacoes("Área de impressão: 220 x 220 x 250 mm\nAuto nivelamento");
		assertEquals(List.of(new Produto.Especificacao("Área de impressão", "220 x 220 x 250 mm"),
				new Produto.Especificacao("", "Auto nivelamento")), p.getEspecificacoesLista());
		assertEquals(List.of(), new Produto().getEspecificacoesLista());
	}

	@Test
	void paginaMostraSoQuandoCadastradoEAdminTemOCampo() throws Exception {
		Produto p = produtos.findById(25L).orElseThrow();
		p.setEspecificacoes(null);
		produtos.save(p);
		mvc.perform(get("/detalhes/25")).andExpect(status().isOk())
				.andExpect(content().string(not(containsString("class=\"detalhes-specs\""))));

		p.setEspecificacoes("Área de impressão: 220 x 220 x 250 mm\nVelocidade máxima: 250 mm/s");
		produtos.save(p);
		mvc.perform(get("/detalhes/25")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Especificações técnicas")))
				.andExpect(content().string(containsString("<dt>Área de impressão</dt>")))
				.andExpect(content().string(containsString("250 mm/s")));

		mvc.perform(get("/admin/produto/editar/25").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"especificacoes\"")))
				.andExpect(content().string(containsString("Velocidade máxima: 250 mm/s")));
	}
}
