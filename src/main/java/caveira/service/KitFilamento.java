package caveira.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Desconto por quantidade de filamento (kit): cada carretel é 1 kg. As faixas vêm de Configurações › Textos
 * (geral.kitFilamentoFaixas, ex.: "5:5;10:10" = a partir de 5 kg, 5%; a partir de 10 kg, 10%).
 */
public final class KitFilamento {

	public record Faixa(int kg, int pct) {}

	private KitFilamento() {}

	/** Faixas válidas em ordem crescente de kg; texto vazio ou malformado = sem desconto. */
	public static List<Faixa> ler(String texto) {
		List<Faixa> faixas = new ArrayList<>();
		if (texto == null) return faixas;
		for (String parte : texto.split(";")) {
			String[] kv = parte.trim().split(":");
			if (kv.length != 2) continue;
			try {
				int kg = Integer.parseInt(kv[0].trim());
				int pct = Integer.parseInt(kv[1].trim().replace("%", ""));
				// limites para um erro de digitação no painel não virar preço absurdo
				if (kg >= 2 && kg <= 100 && pct >= 1 && pct <= 30) faixas.add(new Faixa(kg, pct));
			} catch (NumberFormatException e) {
				// ignora a faixa malformada
			}
		}
		faixas.sort(Comparator.comparingInt(Faixa::kg));
		return faixas;
	}

	/** Maior desconto cuja quantidade mínima foi alcançada; 0 quando nenhuma. */
	public static int desconto(List<Faixa> faixas, int kg) {
		int pct = 0;
		for (Faixa f : faixas) {
			if (kg >= f.kg()) pct = Math.max(pct, f.pct());
		}
		return pct;
	}
}
