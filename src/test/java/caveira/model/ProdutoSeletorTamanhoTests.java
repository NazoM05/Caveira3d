package caveira.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Fase 1 das melhorias: impressora/filamento "Único" não mostra seletor de tamanho na página do produto. */
class ProdutoSeletorTamanhoTests {

	private static Produto produto(Categoria categoria, String tamanhos) {
		Produto p = new Produto();
		p.setCategoria(categoria);
		p.setTamanho(tamanhos);
		return p;
	}

	@Test
	void impressoraEFilamentoUnicoEscondemSeletor() {
		assertFalse(produto(Categoria.IMPRESSORA, "Único").isMostraSeletorTamanho());
		assertFalse(produto(Categoria.FILAMENTO, "Unico").isMostraSeletorTamanho());
		assertFalse(produto(Categoria.IMPRESSORA, " ÚNICO ").isMostraSeletorTamanho());
	}

	@Test
	void pecaImpressaMantemSeletor() {
		assertTrue(produto(Categoria.ESTATUA, "Único").isMostraSeletorTamanho());
		assertTrue(produto(Categoria.MINIATURA, "P,M,G").isMostraSeletorTamanho());
		assertTrue(produto(null, "Único").isMostraSeletorTamanho());
	}

	@Test
	void maisDeUmTamanhoMantemSeletor() {
		assertTrue(produto(Categoria.IMPRESSORA, "Único,G").isMostraSeletorTamanho());
		assertTrue(produto(Categoria.FILAMENTO, "1kg").isMostraSeletorTamanho());
	}
}
