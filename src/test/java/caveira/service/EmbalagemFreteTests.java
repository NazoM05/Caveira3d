package caveira.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import caveira.model.Categoria;
import caveira.model.Pacote;

class EmbalagemFreteTests {

	@Test
	void umaEstatuaSomaPesoDaEmbalagemEUsaMedidaDaPeca() {
		Pacote p = EmbalagemFrete.montar(Map.of(Categoria.ESTATUA, 1));
		assertEquals(new Pacote(410, 20, 16, 22), p);
	}

	@Test
	void pecasDiferentesSomamPesoEEmpilhamAltura() {
		Map<Categoria, Integer> unidades = new EnumMap<>(Categoria.class);
		unidades.put(Categoria.MINIATURA, 2);
		unidades.put(Categoria.BUSTO, 1);
		Pacote p = EmbalagemFrete.montar(unidades);
		assertEquals(60 + 2 * 40 + 200, p.pesoGramas());
		assertEquals(16, p.comprimentoCm()); // maior comprimento
		assertEquals(14, p.larguraCm()); // maior largura
		assertEquals(2 * 6 + 16, p.alturaCm()); // alturas somadas
	}

	@Test
	void semItensRespeitaOsMinimosDoPacote() {
		Pacote p = EmbalagemFrete.montar(Map.of());
		assertEquals(new Pacote(60, 16, 11, 2), p);
	}

	@Test
	void alturaTemTeto() {
		Pacote p = EmbalagemFrete.montar(Map.of(Categoria.ESTATUA, 50));
		assertEquals(60, p.alturaCm());
	}

	@Test
	void categoriaNulaContaComoEstatua() {
		Map<Categoria, Integer> unidades = new java.util.HashMap<>();
		unidades.put(null, 1);
		assertEquals(EmbalagemFrete.montar(Map.of(Categoria.ESTATUA, 1)), EmbalagemFrete.montar(unidades));
	}
}
