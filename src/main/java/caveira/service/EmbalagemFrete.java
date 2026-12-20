package caveira.service;

import java.util.EnumMap;
import java.util.Map;

import caveira.model.Categoria;
import caveira.model.Pacote;

/**
 * Estima peso e medidas do pacote a partir do que está no carrinho. O cadastro de produto ainda não
 * tem peso nem dimensões, então cada categoria tem um tamanho médio (peça impressa já protegida, em gramas e cm).
 * AJUSTE os números abaixo com as medidas reais das suas peças: o preço do frete depende deles.
 */
public final class EmbalagemFrete {

	/** peso (g), comprimento, largura e altura (cm) de UMA peça já embalada. */
	private record Medida(int peso, int comprimento, int largura, int altura) {
	}

	private static final Map<Categoria, Medida> MEDIDAS = new EnumMap<>(Categoria.class);

	static {
		// Impressora de mesa na caixa original (média de Ender 3 / Bambu A1) e carretel de 1 kg na caixa
		MEDIDAS.put(Categoria.IMPRESSORA, new Medida(9000, 55, 50, 30));
		MEDIDAS.put(Categoria.FILAMENTO, new Medida(1300, 21, 21, 8));
		// Estátua (~18 cm), busto (~14 cm) e miniatura de RPG em caixa com calço
		MEDIDAS.put(Categoria.ESTATUA, new Medida(350, 20, 16, 22));
		MEDIDAS.put(Categoria.BUSTO, new Medida(200, 16, 14, 16));
		MEDIDAS.put(Categoria.MINIATURA, new Medida(40, 12, 10, 6));
	}

	/** Peso da caixa/saco de envio, somado uma vez por pedido. */
	private static final int PESO_EMBALAGEM = 60;
	/** Mínimos aceitos pelos Correios para pacote (cm). */
	private static final int MIN_COMPRIMENTO = 16, MIN_LARGURA = 11, MIN_ALTURA = 2;
	/** Teto de altura da pilha (cm), para não gerar uma medida absurda. */
	private static final int MAX_ALTURA = 60;

	private EmbalagemFrete() {
	}

	/**
	 * @param unidadesPorCategoria quantas peças de cada categoria vão no pedido (categoria nula conta como suporte)
	 */
	public static Pacote montar(Map<Categoria, Integer> unidadesPorCategoria) {
		int peso = PESO_EMBALAGEM;
		int comprimento = 0;
		int largura = 0;
		int altura = 0;
		for (Map.Entry<Categoria, Integer> e : unidadesPorCategoria.entrySet()) {
			int qtd = e.getValue() == null ? 0 : e.getValue();
			if (qtd <= 0) {
				continue;
			}
			Medida m = MEDIDAS.getOrDefault(e.getKey() == null ? Categoria.ESTATUA : e.getKey(),
					MEDIDAS.get(Categoria.ESTATUA));
			peso += m.peso() * qtd;
			comprimento = Math.max(comprimento, m.comprimento());
			largura = Math.max(largura, m.largura());
			altura += m.altura() * qtd; // as peças vão empilhadas na caixa
		}
		return new Pacote(peso,
				Math.max(comprimento, MIN_COMPRIMENTO),
				Math.max(largura, MIN_LARGURA),
				Math.min(Math.max(altura, MIN_ALTURA), MAX_ALTURA));
	}
}
