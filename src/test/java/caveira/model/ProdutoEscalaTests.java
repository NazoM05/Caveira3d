package caveira.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tamanho P/M/G guardado no banco aparece como escala da peça; "Único" não aparece. */
class ProdutoEscalaTests {

	@Test
	void rotulosDaEscala() {
		assertEquals("Pequena", Produto.rotuloEscala("P"));
		assertEquals("Média", Produto.rotuloEscala("m"));
		assertEquals("Grande", Produto.rotuloEscala("G"));
		assertEquals("Único", Produto.rotuloEscala("UNICO"));
		assertFalse(Produto.temEscala("Único"));
		assertFalse(Produto.temEscala(null));
		assertTrue(Produto.temEscala("M"));
		assertEquals(" - Escala Grande", Produto.sufixoEscala("G"));
		assertEquals("", Produto.sufixoEscala("Único"));
	}
}
