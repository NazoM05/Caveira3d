package caveira.controller;

import java.time.Duration;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import caveira.model.Orcamento;
import caveira.securityconfig.LimitadorTentativas;
import caveira.service.OrcamentoService;
import caveira.service.OrcamentoService.OrcamentoException;
import jakarta.servlet.http.HttpServletRequest;

/** /orcamento (público): cliente manda a ideia ou o arquivo 3D. /admin/orcamentos: a loja vê, baixa e marca como respondido. */
@Controller
public class OrcamentoController {

	private final OrcamentoService orcamentoService;
	// Evita enxurrada de envios (cada um pode ter até 10 MB)
	private final LimitadorTentativas limite = new LimitadorTentativas(5, Duration.ofHours(1));

	public OrcamentoController(OrcamentoService orcamentoService) {
		this.orcamentoService = orcamentoService;
	}

	@GetMapping("/orcamento")
	public String pagina() {
		return "orcamento";
	}

	@PostMapping("/orcamento")
	public String enviar(@RequestParam(defaultValue = "") String nome, @RequestParam(defaultValue = "") String contato,
			@RequestParam(defaultValue = "") String descricao, @RequestParam(required = false) MultipartFile arquivo,
			@RequestParam(defaultValue = "") String site, HttpServletRequest request, RedirectAttributes redirect) {
		if (!site.isEmpty()) { // campo invisível: só robô preenche
			redirect.addFlashAttribute("sucesso", true);
			return "redirect:/orcamento";
		}
		if (!limite.registrar(request.getRemoteAddr())) {
			redirect.addFlashAttribute("erro", "Muitos envios seguidos. Tente de novo mais tarde ou chame no WhatsApp.");
			return "redirect:/orcamento";
		}
		try {
			orcamentoService.enviar(nome, contato, descricao, arquivo);
			redirect.addFlashAttribute("sucesso", true);
		} catch (OrcamentoException e) {
			redirect.addFlashAttribute("erro", e.getMessage());
			redirect.addFlashAttribute("nome", nome);
			redirect.addFlashAttribute("contato", contato);
			redirect.addFlashAttribute("descricao", descricao);
		}
		return "redirect:/orcamento";
	}

	@GetMapping("/admin/orcamentos")
	@PreAuthorize("hasRole('ADMIN')")
	public String listar(Model model) {
		model.addAttribute("orcamentos", orcamentoService.listar());
		return "admin/orcamentos";
	}

	@GetMapping("/admin/orcamentos/{id}/arquivo")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<byte[]> baixar(@PathVariable Long id) {
		Orcamento o = orcamentoService.buscar(id);
		if (o.getArquivo() == null) return ResponseEntity.notFound().build();
		// Sempre como download genérico: o arquivo veio de fora e não é aberto no navegador
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
				.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
						.filename(o.getArquivoNome(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
				.header("X-Content-Type-Options", "nosniff")
				.body(o.getArquivo());
	}

	@PostMapping("/admin/orcamentos/{id}/respondido")
	@PreAuthorize("hasRole('ADMIN')")
	public String respondido(@PathVariable Long id) {
		orcamentoService.alternarRespondido(id);
		return "redirect:/admin/orcamentos";
	}
}
