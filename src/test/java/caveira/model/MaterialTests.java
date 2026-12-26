package caveira.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class MaterialTests {

	@Test
	void cadaMaterialExplicaParaQuaisImpressõesEIndicado() {
		for (Material material : Material.values()) {
			assertTrue(material.getDescricao().startsWith("Recomendado para"),
					() -> material.getRotulo() + " precisa começar com uma recomendação de uso");
		}
		assertTrue(Material.PLA.getDescricao().contains("miniaturas"));
		assertTrue(Material.PETG.getDescricao().contains("peças funcionais"));
		assertTrue(Material.SILK.getDescricao().contains("acabamento acetinado"));
	}

	@Test
	void atualizacaoDasDescricoesNaoAlteraRotulosNemAcrescimos() {
		assertEquals("PLA", Material.PLA.getRotulo());
		assertEquals("PETG", Material.PETG.getRotulo());
		assertEquals("PLA Silk", Material.SILK.getRotulo());
		assertEquals(new BigDecimal("0.00"), Material.PLA.getAcrescimo());
		assertEquals(new BigDecimal("8.00"), Material.PETG.getAcrescimo());
		assertEquals(new BigDecimal("5.00"), Material.SILK.getAcrescimo());
	}
}
