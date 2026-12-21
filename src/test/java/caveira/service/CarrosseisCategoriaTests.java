package caveira.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import caveira.model.Categoria;
import caveira.model.Produto;
import caveira.repository.ProdutoRepository;

/** Carrosséis por categoria da home: agrupa pelas categorias reais e omite grupo vazio. */
class CarrosseisCategoriaTests {

	@Test
	void agrupaPorCategoriaEOmitaGrupoVazio() {
		ProdutoRepository repo = mock(ProdutoRepository.class);
		Produto impressora = produto(Categoria.IMPRESSORA, false, null);
		Produto filamento = produto(Categoria.FILAMENTO, false, null);
		Produto peca = produto(Categoria.MINIATURA, false, null);
		Produto outlet = produto(Categoria.IMPRESSORA, true, null);
		when(repo.findByStatusTrueOrderByIdAsc()).thenReturn(List.of(impressora, filamento, peca, outlet));

		var carrosseis = new ProdutoService(repo).carrosseisPorCategoria();

		assertEquals(List.of("Impressoras 3D", "Filamentos", "Peças impressas", "Seminovos e Outlet"),
				carrosseis.stream().map(ProdutoService.CarrosselCategoria::titulo).toList());
		assertEquals(List.of(impressora), carrosseis.get(0).produtos());
		assertEquals(List.of(outlet), carrosseis.get(3).produtos());
	}

	@Test
	void semProdutosNenhumCarrosselAparece() {
		ProdutoRepository repo = mock(ProdutoRepository.class);
		when(repo.findByStatusTrueOrderByIdAsc()).thenReturn(List.of());
		assertEquals(List.of(), new ProdutoService(repo).carrosseisPorCategoria());
	}

	private Produto produto(Categoria categoria, boolean outlet, String tipo) {
		Produto p = new Produto();
		p.setCategoria(categoria);
		p.setOutlet(outlet);
		p.setTipo(tipo);
		p.setStatus(true);
		return p;
	}
}
