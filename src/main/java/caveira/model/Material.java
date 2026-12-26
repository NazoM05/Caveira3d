package caveira.model;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Filamento em que a peça é impressa. Gravado pelo nome da constante (no produto, na lista de materiais oferecidos;
 * no item do pedido, o escolhido). O acréscimo soma no preço da peça.
 */
public enum Material {
	PLA("PLA", "0.00", "Recomendado para miniaturas, peças decorativas, protótipos visuais e objetos de uso interno. É fácil de imprimir, mas não é indicado para calor elevado ou esforço mecânico contínuo."),
	PETG("PETG", "8.00", "Recomendado para peças funcionais, suportes e organizadores que precisam de mais resistência a impacto e umidade que o PLA. Os ajustes de impressão podem variar conforme a marca e a formulação."),
	SILK("PLA Silk", "5.00", "Recomendado para miniaturas, peças decorativas e modelos de apresentação que pedem brilho e acabamento acetinado. Em geral, não é a primeira escolha para peças sujeitas a calor ou esforço mecânico.");

	private final String rotulo;
	private final BigDecimal acrescimo;
	private final String descricao;

	Material(String rotulo, String acrescimo, String descricao) {
		this.rotulo = rotulo;
		this.acrescimo = new BigDecimal(acrescimo);
		this.descricao = descricao;
	}

	public String getRotulo() { return rotulo; }
	public BigDecimal getAcrescimo() { return acrescimo; }
	public String getDescricao() { return descricao; }

	/** Aceita o nome da constante ou o rótulo, sem diferenciar acento, espaço e maiúsculas; desconhecido = null. */
	public static Material deTexto(String texto) {
		if (texto == null || texto.isBlank()) return null;
		String t = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
				.replaceAll("[\\s_-]+", "").toUpperCase(Locale.ROOT);
		for (Material m : values()) {
			if (m.name().equals(t) || m.rotulo.replace(" ", "").toUpperCase(Locale.ROOT).equals(t)) return m;
		}
		return null;
	}
}
