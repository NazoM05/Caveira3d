package caveira.securityconfig;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.Categoria;
import caveira.model.Produto;
import caveira.repository.ProdutoRepository;
import caveira.service.ProdutoService;

/** Busca em tudo com correção, "Combina com", outras cores, alerta de estoque e exportação CSV. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:melhorias-catalogo")
@AutoConfigureMockMvc
class MelhoriasCatalogoTests {

	@Autowired
	MockMvc mvc;
	@Autowired
	ProdutoRepository produtoRepository;
	@Autowired
	ProdutoService produtoService;

	@Test
	void buscaDaHomeAchaPecasDasColecoesECorrigeDigitacao() throws Exception {
		mvc.perform(get("/home").param("busca", "Dragão")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Estátua Dragão Ancestral Cinza")));
		mvc.perform(get("/home").param("busca", "cavalero")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Mostrando resultados para")))
				.andExpect(content().string(containsString("Estátua Cavaleiro Rúnico")));
		mvc.perform(get("/home").param("busca", "Golem")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Miniatura Golem de Pedra Branco")));
	}

	@Test
	void filtroAceitaVariasCategoriasAoMesmoTempo() throws Exception {
		org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of(Categoria.ESTATUA, Categoria.BUSTO),
				Categoria.listaDeTexto("estatua,BUSTO,,sapato,busto"));
		var pagina = produtoService.filtrarCategorias("", java.util.List.of(Categoria.BUSTO, Categoria.MINIATURA), null,
				caveira.model.Ordenacao.PADRAO, 0, false, null);
		org.junit.jupiter.api.Assertions.assertTrue(pagina.getTotalElements() > 0);
		org.junit.jupiter.api.Assertions.assertTrue(pagina.getContent().stream()
				.allMatch(p -> p.getCategoria() == Categoria.BUSTO || p.getCategoria() == Categoria.MINIATURA));
		org.junit.jupiter.api.Assertions.assertTrue(pagina.getContent().stream().anyMatch(p -> p.getCategoria() == Categoria.BUSTO)
				&& pagina.getContent().stream().anyMatch(p -> p.getCategoria() == Categoria.MINIATURA));
		mvc.perform(get("/home").param("categoria", "BUSTO").param("categoria", "MINIATURA")).andExpect(status().isOk())
				.andExpect(content().string(containsString("2 selecionadas")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("novidades-trilho"))));
	}

	@Test
	void homeMostraCarrosselDeNovidadesSoNaPrimeiraPaginaSemFiltro() throws Exception {
		var novidades = produtoService.novidades(15);
		org.junit.jupiter.api.Assertions.assertEquals(15, novidades.size());
		org.junit.jupiter.api.Assertions.assertTrue(novidades.stream().noneMatch(Produto::isOutlet));
		mvc.perform(get("/home")).andExpect(status().isOk())
				.andExpect(content().string(containsString("novidades-trilho")))
				.andExpect(content().string(containsString(novidades.get(0).getNome())));
		mvc.perform(get("/home").param("busca", "dragão")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("novidades-trilho"))));
		mvc.perform(get("/home").param("pagina", "2")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("novidades-trilho"))));
	}

	@Test
	void completeOLookSugerePecasQueCombinamDaMesmaColecao() throws Exception {
		Produto organizador = produtoRepository.findByNome("Busto Pirata Caveira Cinza").orElseThrow();
		var sugestoes = produtoService.completeOLook(organizador, 4);
		org.junit.jupiter.api.Assertions.assertEquals(4, sugestoes.size());
		org.junit.jupiter.api.Assertions.assertTrue(sugestoes.stream().allMatch(p -> organizador.getColecao().equals(p.getColecao())));
		org.junit.jupiter.api.Assertions.assertEquals(Categoria.ESTATUA, sugestoes.get(0).getCategoria(),
				"busto pede estátua primeiro");
		org.junit.jupiter.api.Assertions.assertTrue(sugestoes.stream().noneMatch(p -> p.getId().equals(organizador.getId())));
		mvc.perform(get("/detalhes/" + organizador.getId())).andExpect(status().isOk())
				.andExpect(content().string(containsString("Combina com")))
				// as outras cores da mesma peça aparecem como bolinhas que levam à página de cada cor
				.andExpect(content().string(containsString("class=\"detalhes-cores\"")))
				.andExpect(content().string(containsString("title=\"Dourado\"")));
	}

	@Test
	void dashboardMostraEstoqueBaixoECsvSaiParaOAdmin() throws Exception {
		mvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("Exportar pedidos (CSV)")));
		mvc.perform(get("/admin/relatorios/pedidos.csv").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Type", startsWith("text/csv")))
				.andExpect(header().string("Content-Disposition", containsString("pedidos")))
				.andExpect(content().string(containsString("Pedido;Data;Situação;Cliente")));
		mvc.perform(get("/admin/relatorios/pedidos.csv").with(user("cliente").roles("USUARIO")))
				.andExpect(result -> {
					if (result.getResponse().getStatus() == 200) {
						throw new AssertionError("cliente não pode baixar o CSV");
					}
				});
	}

	@Test
	void estoqueBaixoListaEsgotadosPrimeiro() {
		var lista = produtoService.estoqueBaixo(2);
		for (int i = 1; i < lista.size(); i++) {
			org.junit.jupiter.api.Assertions.assertTrue(lista.get(i - 1).quantidade() <= lista.get(i).quantidade());
		}
		org.junit.jupiter.api.Assertions.assertTrue(lista.stream().allMatch(e -> e.quantidade() <= 2));
	}

	@Test
	void buscarONomeDeUmaCategoriaAbreAVitrineComOFiltroMarcado() throws Exception {
		mvc.perform(get("/home").param("busca", "estátuas"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", "/home?categoria=ESTATUA"));
		mvc.perform(get("/pesquisa").param("p", "Miniaturas").param("origem", "404"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", "/home?categoria=MINIATURA"));
		mvc.perform(get("/home").param("busca", "estátua cinza")).andExpect(status().isOk());
	}

	@Test
	void fraseSecretaNaBuscaAbreASessaoDaMatilha() throws Exception {
		mvc.perform(get("/home").param("busca", "Aproveitando o Assunto")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Sessão da Matilha")))
				.andExpect(content().string(containsString("letraA")))
				.andExpect(content().string(containsString("Aproveitando o assunto, nesse fim de semana eu assisti")));
		mvc.perform(get("/pesquisa").param("p", "aproveitando o assunto").param("origem", "404"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", startsWith("/home?busca=aproveitando")));
	}
}
