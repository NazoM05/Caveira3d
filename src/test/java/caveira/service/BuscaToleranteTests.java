package caveira.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import caveira.model.Produto;

/** Correção de digitação da busca, selo calculado do produto e CSV protegido contra fórmula. */
class BuscaToleranteTests {

	private static final List<String> NOMES = List.of("Estátua Cavaleiro Rúnico Cinza", "Busto Pirata Caveira Dourado",
			"Miniatura Golem de Pedra Branco", "Busto Astronauta Explorador Cinza");

	@Test
	void corrigeErroDeDigitacaoEAcento() {
		assertEquals("cavaleiro", BuscaTolerante.corrigir("cavalero", NOMES));
		assertEquals("rúnico", BuscaTolerante.corrigir("runico", NOMES));
		assertEquals("golem de pedra", BuscaTolerante.corrigir("golen de pedra", NOMES));
		assertEquals("astronauta explorador", BuscaTolerante.corrigir("astronalta explorador", NOMES));
	}

	@Test
	void naoInventaQuandoNadaParece() {
		assertNull(BuscaTolerante.corrigir("busto", NOMES), "já está certo: nada a corrigir");
		assertNull(BuscaTolerante.corrigir("geladeira", NOMES));
		assertNull(BuscaTolerante.corrigir("", NOMES));
	}

	@Test
	void seloDoProdutoVemDosDados() {
		LocalDateTime agora = LocalDateTime.of(2026, 12, 6, 12, 0);
		Produto p = new Produto();
		p.setVendidas(0);
		assertEquals("", p.seloStatus(agora));
		p.setCriadoEm(agora.minusDays(3));
		assertEquals("Novo", p.seloStatus(agora));
		p.setVendidas(57);
		assertEquals("Novo | +50 vendidos", p.seloStatus(agora));
		p.setCriadoEm(agora.minusDays(40));
		p.setVendidas(130);
		assertEquals("+100 vendidos", p.seloStatus(agora));
		p.setVendidas(9);
		assertEquals("", p.seloStatus(agora));
	}

	@Test
	void csvNaoDeixaFormulaPassar() {
		assertEquals("\"'=HYPERLINK(\"\"x\"\")\"", RelatorioVendasService.campo("=HYPERLINK(\"x\")"));
		assertEquals("'+cmd", RelatorioVendasService.campo("+cmd"));
		assertEquals("\"a;b\"", RelatorioVendasService.campo("a;b"));
		assertEquals("-12,50", RelatorioVendasService.campo("-12,50"));
		assertEquals("", RelatorioVendasService.campo(null));
	}
}
