package caveira.controller;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import caveira.model.DadosEntrega;
import caveira.model.ItemCarrinho;
import caveira.model.OpcaoFrete;
import caveira.model.ResumoCheckout;
import caveira.securityconfig.LimitadorTentativas;
import caveira.service.PedidoService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Cotação de frete para a tela de finalização (exige login, como o resto do checkout).
 * O navegador manda CEP, estado e os mesmos "item" do carrinho; o servidor recalcula tudo e devolve
 * as opções de entrega. O valor que vale é sempre o recalculado ao confirmar o pedido.
 */
@RestController
public class FreteController {

	/** Resposta em JSON. "frete" é null enquanto não há opção (estado em branco). */
	public record Cotacao(BigDecimal subtotal, List<OpcaoFrete> opcoes, String escolhida, BigDecimal frete,
			BigDecimal total, BigDecimal faltaParaFreteGratis) {
	}

	/**
	 * Estimativa da página do produto (pública): as mesmas opções do checkout para 1 produto. "minimoFreteGratis" é o
	 * valor da regra para o estado (motivo do grátis); "erro" vem preenchido quando não dá para cotar.
	 */
	public record Estimativa(Cotacao cotacao, BigDecimal minimoFreteGratis, String erro) {
	}

	private final PedidoService pedidoService;
	// cada estimativa pode consultar o Melhor Envio: freio por IP no endpoint público
	private final LimitadorTentativas limiteEstimativa = new LimitadorTentativas(30, Duration.ofMinutes(10));

	public FreteController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	@GetMapping("/frete/cotar")
	public Cotacao cotar(@RequestParam(defaultValue = "") String cep, @RequestParam(defaultValue = "") String uf,
			@RequestParam(name = "servico", defaultValue = "") String servico,
			@RequestParam(name = "item", required = false) List<String> item) {
		DadosEntrega dados = new DadosEntrega();
		dados.setCep(cep);
		dados.setUf(uf);
		dados.setServicoFrete(servico);
		return cotacao(pedidoService.montarResumo(PedidoService.lerItens(item), dados));
	}

	@GetMapping("/frete/estimar")
	public ResponseEntity<Estimativa> estimar(@RequestParam(defaultValue = "") String cep,
			@RequestParam(defaultValue = "") String uf, @RequestParam Long produto,
			@RequestParam(defaultValue = "") String tamanho, @RequestParam(defaultValue = "1") int quantidade,
			@RequestParam(defaultValue = "") String material, HttpServletRequest request) {
		String digitos = cep.replaceAll("\\D", "");
		if (digitos.length() != 8 || PedidoService.minimoFreteGratis(uf) == null) {
			return ResponseEntity.badRequest().body(erro("CEP inválido. Confira os 8 números e tente de novo."));
		}
		if (!limiteEstimativa.registrar(request.getRemoteAddr())) {
			return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
					.body(erro("Muitas consultas seguidas. Espere alguns minutos e tente de novo."));
		}
		DadosEntrega dados = new DadosEntrega();
		dados.setCep(digitos);
		dados.setUf(uf.trim().toUpperCase());
		ItemCarrinho item = new ItemCarrinho(produto, tamanho, Math.max(1, Math.min(quantidade, 99)), material.isBlank() ? null : material);
		ResumoCheckout resumo = pedidoService.montarResumo(List.of(item), dados);
		if (resumo.isTemErros()) {
			return ResponseEntity.ok(erro("Este produto está indisponível nessa opção. Escolha outra antes de calcular o frete."));
		}
		return ResponseEntity.ok(new Estimativa(cotacao(resumo), PedidoService.minimoFreteGratis(uf), null));
	}

	private static Estimativa erro(String mensagem) {
		return new Estimativa(null, null, mensagem);
	}

	private static Cotacao cotacao(ResumoCheckout resumo) {
		OpcaoFrete escolhida = resumo.getFreteEscolhido();
		return new Cotacao(resumo.getSubtotal(), resumo.getOpcoesFrete(), escolhida == null ? null : escolhida.codigo(),
				resumo.getFrete(), resumo.getTotal(), resumo.getFaltaParaFreteGratis());
	}
}
