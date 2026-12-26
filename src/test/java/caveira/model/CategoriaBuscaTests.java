package caveira.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class CategoriaBuscaTests {

	@Test
	void nomeDaCategoriaNoSingularPluralSemAcentoViraACategoria() {
		assertEquals(Categoria.ESTATUA, Categoria.daBusca("estátuas"));
		assertEquals(Categoria.ESTATUA, Categoria.daBusca(" Estatua "));
		assertEquals(Categoria.BUSTO, Categoria.daBusca("BUSTOS"));
		assertEquals(Categoria.MINIATURA, Categoria.daBusca("miniaturas"));
		assertEquals(Categoria.IMPRESSORA, Categoria.daBusca("impressoras"));
		assertEquals(Categoria.FILAMENTO, Categoria.daBusca("Filamento"));
	}

	@Test
	void buscaQueNaoESoACategoriaContinuaBuscaPorNome() {
		assertNull(Categoria.daBusca("estátua cinza"));
		assertNull(Categoria.daBusca("dragão"));
		assertNull(Categoria.daBusca("e"));
		assertNull(Categoria.daBusca(""));
		assertNull(Categoria.daBusca(null));
	}
}
