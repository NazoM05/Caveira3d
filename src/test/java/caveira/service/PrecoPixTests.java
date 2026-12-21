package caveira.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.hamcrest.Matchers.containsString;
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

import caveira.model.Categoria;
import caveira.model.DadosEntrega;
import caveira.model.Genero;
import caveira.model.ItemCarrinho;
import caveira.model.Pedido;
import caveira.model.Produto;
import caveira.model.Usuario;
import caveira.repository.ProdutoRepository;
import caveira.repository.UsuarioRepository;

/** Preço no Pix (padrão 5%): o valor da página/card é o mesmo cobrado no checkout, centavo a centavo. */
@SpringBootTest
@AutoConfigureMockMvc
class PrecoPixTests {

	@Autowired private MockMvc mvc;
	@Autowired private PedidoService pedidoService;
	@Autowired private ProdutoRepository produtoRepository;
	@Autowired private UsuarioRepository usuarioRepository;

	@Test
	void percentual_invalido_ou_zero_desliga() {
		assertEquals(5, PrecoPix.pct("5"));
		assertEquals(5, PrecoPix.pct(" 5% "));
		assertEquals(0, PrecoPix.pct("0"));
		assertEquals(0, PrecoPix.pct(""));
		assertEquals(0, PrecoPix.pct(null));
		assertEquals(0, PrecoPix.pct("abc"));
		assertEquals(0, PrecoPix.pct("50"));
		assertEquals(new BigDecimal("99.90"), PrecoPix.aplicar(new BigDecimal("99.90"), 0));
	}

	@Test
	void exemplos_do_briefing_com_5_por_cento() {
		assertEquals(new BigDecimal("2374.91"), PrecoPix.aplicar(new BigDecimal("2499.90"), 5));
		assertEquals(new BigDecimal("94.91"), PrecoPix.aplicar(new BigDecimal("99.90"), 5));
	}

	private Long produto(float preco, boolean outlet) {
		Produto p = new Produto();
		p.setNome("Produto Pix " + System.nanoTime());
		p.setPreco(preco);
		p.setTamanho("Único");
		p.setCategoria(Categoria.IMPRESSORA);
		p.setGenero(Genero.UNISSEX);
		p.setEstoque(new java.util.LinkedHashMap<>(java.util.Map.of("Único", 10)));
		if (outlet) {
			p.setOutlet(true);
			p.setDescontoOutlet(15);
		}
		return produtoRepository.save(p).getId();
	}

	private Long usuario() {
		Usuario u = new Usuario();
		u.setUsername("pix" + System.nanoTime() + "@teste.com");
		u.setNome("Cliente Pix");
		u.setRole("ROLE_USUARIO");
		return usuarioRepository.save(u).getId();
	}

	private DadosEntrega entrega(String forma) {
		DadosEntrega d = new DadosEntrega();
		d.setNome("Cliente Pix");
		d.setCpf("529.982.247-25"); // CPF fictício válido
		d.setTelefone("(51) 99999-9999");
		d.setCep("90000-000");
		d.setEndereco("Rua das Flores");
		d.setNumero("123");
		d.setBairro("Centro");
		d.setCidade("Porto Alegre");
		d.setUf("RS");
		d.setFormaPagamento(forma);
		return d;
	}

	@Test
	void pix_cobra_o_mesmo_preco_mostrado_e_cartao_nao_tem_desconto() {
		Long id = produto(2499.90f, false);
		Produto p = produtoRepository.findById(id).orElseThrow();
		assertEquals(new BigDecimal("2374.91"), pedidoService.precoPix(p));

		Pedido pix = pedidoService.finalizar(usuario(), entrega("PIX"), List.of(new ItemCarrinho(id, "Único", 2)));
		assertEquals(new BigDecimal("2374.91"), pix.getItens().get(0).getPrecoUnitario());
		assertEquals(new BigDecimal("4749.82"), pix.getSubtotal());
		// frete grátis no RS acima do mínimo: o total é só o dos produtos no Pix
		assertEquals(0, pix.getTotal().compareTo(new BigDecimal("4749.82")));

		Pedido cartao = pedidoService.finalizar(usuario(), entrega("BOLETO"), List.of(new ItemCarrinho(id, "Único", 2)));
		assertEquals(0, cartao.getSubtotal().compareTo(new BigDecimal("4999.80")));
	}

	@Test
	void pix_acumula_com_outlet_uma_vez_so_sobre_o_preco_promocional() {
		Long id = produto(200.00f, true); // Outlet 15%: 170,00; Pix 5%: 161,50
		Produto p = produtoRepository.findById(id).orElseThrow();
		assertEquals(new BigDecimal("161.50"), pedidoService.precoPix(p));

		var resumo = pedidoService.montarResumo(List.of(new ItemCarrinho(id, "Único", 1)), entrega("PIX"));
		assertEquals(new BigDecimal("8.50"), resumo.getDescontoPix());

		Pedido pix = pedidoService.finalizar(usuario(), entrega("PIX"), List.of(new ItemCarrinho(id, "Único", 1)));
		assertEquals(new BigDecimal("161.50"), pix.getItens().get(0).getPrecoUnitario());
	}

	@Test
	void pagina_do_produto_mostra_o_preco_no_pix_calculado_no_servidor() throws Exception {
		Long id = produto(2499.90f, false);
		mvc.perform(get("/detalhes/" + id)).andExpect(status().isOk())
				.andExpect(content().string(containsString("R$ 2.374,91")))
				.andExpect(content().string(containsString("no Pix (5% de desconto)")));
	}

	@Test
	void desconto_zero_nao_tem_preco_pix() {
		assertNull(new PedidoService(null, null, null, null).precoPix(new Produto()));
	}
}
