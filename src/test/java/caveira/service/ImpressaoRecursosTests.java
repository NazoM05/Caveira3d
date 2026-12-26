package caveira.service;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.Categoria;
import caveira.model.DadosEntrega;
import caveira.model.Filamento;
import caveira.model.Genero;
import caveira.model.ItemCarrinho;
import caveira.model.Pedido;
import caveira.model.Produto;
import caveira.model.StatusPedido;
import caveira.model.Usuario;
import caveira.repository.FilamentoRepository;
import caveira.repository.ProdutoRepository;
import caveira.repository.UsuarioRepository;

/** Recursos de impressão 3D: material no carrinho e no preço, ficha técnica, etapa Imprimindo e baixa de filamento. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:impressao3d")
@AutoConfigureMockMvc
class ImpressaoRecursosTests {

	private static final AtomicLong SEQ = new AtomicLong(700_000_000L);

	@Autowired
	PedidoService pedidoService;
	@Autowired
	GestaoPedidoService gestao;
	@Autowired
	FilamentoService filamentoService;
	@Autowired
	FilamentoRepository filamentoRepository;
	@Autowired
	ProdutoRepository produtoRepository;
	@Autowired
	UsuarioRepository usuarioRepository;
	@Autowired
	MockMvc mvc;

	private Long produto(String cor) {
		Produto p = new Produto();
		p.setNome("Peça 3D Teste " + System.nanoTime());
		p.setPreco(50.0f);
		p.setTamanho("M");
		p.setCor(cor);
		p.setCategoria(Categoria.ESTATUA);
		p.setGenero(Genero.UNISSEX);
		p.setMateriais("PLA,PETG");
		p.setPesoGramas(100);
		p.setTempoImpressaoMin(150);
		Map<String, Integer> estoque = new LinkedHashMap<>();
		estoque.put("M", 50);
		p.setEstoque(estoque);
		return produtoRepository.save(p).getId();
	}

	private static String cpfFicticio() {
		String base = String.valueOf(SEQ.incrementAndGet());
		int[] d = new int[11];
		for (int i = 0; i < 9; i++) d[i] = base.charAt(i) - '0';
		for (int k = 9; k < 11; k++) {
			int soma = 0;
			for (int i = 0; i < k; i++) soma += d[i] * (k + 1 - i);
			int dv = 11 - (soma % 11);
			d[k] = dv >= 10 ? 0 : dv;
		}
		StringBuilder sb = new StringBuilder();
		for (int x : d) sb.append(x);
		return sb.toString();
	}

	private Long cliente() {
		Usuario u = new Usuario();
		u.setUsername("impressao" + System.nanoTime() + "@teste.com");
		u.setNome("Cliente Impressão");
		u.setRole("ROLE_USUARIO");
		u.setCpf(cpfFicticio());
		return usuarioRepository.save(u).getId();
	}

	private static DadosEntrega entrega() {
		DadosEntrega d = new DadosEntrega();
		d.setNome("Cliente Impressão");
		d.setCpf("529.982.247-25");
		d.setTelefone("(51) 99999-9999");
		d.setCep("01310-100");
		d.setEndereco("Avenida Paulista");
		d.setNumero("1000");
		d.setBairro("Bela Vista");
		d.setCidade("São Paulo");
		d.setUf("SP");
		d.setFormaPagamento("BOLETO"); // preço de tabela; o desconto do Pix é testado em PrecoPixTests
		return d;
	}

	@Test
	void carrinhoLeMaterialOpcionalESomaSoOMesmoMaterial() {
		List<ItemCarrinho> itens = PedidoService.lerItens(List.of("5:Único:1:PETG", "5:Único:2:petg", "5:Único:1", "5:x"));
		assertEquals(2, itens.size());
		assertEquals(3, itens.get(0).quantidade());
		assertEquals("PETG", itens.get(0).material());
		assertNull(itens.get(1).material());
	}

	@Test
	void materialSomaNoPrecoEImprimindoDaBaixaUmaVezSo() {
		Long id = produto("Verde Teste");
		Filamento carretel = filamentoService.cadastrar("PETG", "verde teste", null, 1000, 200);

		Pedido pedido = pedidoService.finalizar(cliente(), entrega(), List.of(new ItemCarrinho(id, "M", 2, "PETG")));
		assertEquals(0, new BigDecimal("58.00").compareTo(pedido.getItens().get(0).getPrecoUnitario()));
		assertEquals("PETG", pedido.getItens().get(0).getMaterial());

		gestao.atualizar(pedido.getCodigo(), StatusPedido.PAGO, null, null, "Teste");
		gestao.atualizar(pedido.getCodigo(), StatusPedido.IMPRIMINDO, null, null, "Teste");
		assertEquals(800, filamentoRepository.findById(carretel.getId()).orElseThrow().getRestanteGramas());

		// Voltar e imprimir de novo não desconta outra vez
		gestao.atualizar(pedido.getCodigo(), StatusPedido.PAGO, null, null, "Teste");
		gestao.atualizar(pedido.getCodigo(), StatusPedido.IMPRIMINDO, null, null, "Teste");
		assertEquals(800, filamentoRepository.findById(carretel.getId()).orElseThrow().getRestanteGramas());
	}

	@Test
	void materialQueAPecaNaoOfereceERecusado() {
		Long id = produto("Preto");
		assertThrows(CheckoutException.class,
				() -> pedidoService.finalizar(cliente(), entrega(), List.of(new ItemCarrinho(id, "M", 1, "SILK"))));
	}

	@Test
	void paginaDoProdutoMostraMateriaisEFichaTecnica() throws Exception {
		Long id = produto("Preto");
		mvc.perform(get("/detalhes/" + id)).andExpect(status().isOk())
				.andExpect(content().string(containsString("detalhes-materiais")))
				.andExpect(content().string(containsString("+ R$ 8,00")))
				.andExpect(content().string(containsString("Ficha técnica")))
				.andExpect(content().string(containsString("2 h 30 min")));
	}

	@Test
	void garantiaSoApareceQuandoCadastradaEInformacoesVemAbertas() throws Exception {
		Long semGarantia = produto("Preto");
		mvc.perform(get("/detalhes/" + semGarantia)).andExpect(status().isOk())
				.andExpect(content().string(not(containsString("detalhes-garantia"))))
				.andExpect(content().string(containsString("class=\"detalhes-mais\" open")));

		Produto p = produtoRepository.findById(produto("Branco")).orElseThrow();
		p.setGarantia("12 meses de fábrica");
		produtoRepository.save(p);
		mvc.perform(get("/detalhes/" + p.getId())).andExpect(status().isOk())
				.andExpect(content().string(containsString("detalhes-garantia")))
				.andExpect(content().string(containsString("12 meses de fábrica")));
	}

	@Test
	void garantiaDoFormularioEhAparadaELimitada() {
		Produto form = new Produto();
		form.setGarantia("   ");
		ProdutoService.validarFicha(form);
		assertNull(form.getGarantia());
		form.setGarantia("  " + "x".repeat(100) + " ");
		ProdutoService.validarFicha(form);
		assertEquals(80, form.getGarantia().length());
	}

	@Test
	void estoqueDeFilamentosSoParaAdmin() throws Exception {
		mvc.perform(get("/admin/filamentos").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("Estoque de filamentos")));
		mvc.perform(get("/admin/filamentos").with(user("cliente").roles("USUARIO"))).andExpect(status().is3xxRedirection());
	}
}
