package caveira.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Identidade visual padrão (Versão G, decisão do Thiago em 2026-12-21):
 * azul vivo sobre fundo claro, com texto branco legível (WCAG AA).
 */
class AparenciaTests {

	@Test
	void padraoEhAzulVivoDaVersaoGComTextoBranco() {
		Aparencia padrao = Aparencia.padrao();
		assertEquals("#2B5CFF", padrao.getCorPrimaria());
		// Branco sobre #2B5CFF = 5,15:1 (AA para texto normal); o quase-preto ficaria abaixo.
		assertEquals("#FFFFFF", padrao.getCorContraste());
		assertTrue(padrao.isPadrao());
		assertTrue(padrao.getCssTema().contains("--primary-color:#2B5CFF"));
	}

	@Test
	void padraoAnteriorContinuaRegistradoParaMigracao() {
		assertEquals("#0B1A3A", Aparencia.COR_PADRAO_ANTERIOR);
	}
}
