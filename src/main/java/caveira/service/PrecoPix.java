package caveira.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Desconto no Pix: o % vem de Configurações › Textos (geral.pixDescontoPct, padrão 5). Um único cálculo, por
 * unidade e arredondado ao centavo, serve à página do produto, aos cards e à cobrança no checkout.
 */
public final class PrecoPix {

	private PrecoPix() {}

	/** % válido (1 a 30); vazio, 0 ou valor inválido no painel = sem desconto. */
	public static int pct(String texto) {
		if (texto == null) return 0;
		try {
			int pct = Integer.parseInt(texto.trim().replace("%", "").trim());
			// limite para um erro de digitação no painel não virar preço absurdo
			return pct >= 1 && pct <= 30 ? pct : 0;
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	/** Preço unitário no Pix; com pct 0 devolve o próprio preço. */
	public static BigDecimal aplicar(BigDecimal preco, int pct) {
		if (preco == null || pct <= 0) return preco;
		return preco.multiply(BigDecimal.valueOf(100L - pct)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
	}
}
