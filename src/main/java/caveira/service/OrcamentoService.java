package caveira.service;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import caveira.model.Orcamento;
import caveira.repository.OrcamentoRepository;

/** Orçamentos pedidos na loja: valida o que o cliente mandou, guarda o arquivo 3D e lista para o admin responder. */
@Service
public class OrcamentoService {

	public static class OrcamentoException extends RuntimeException {
		public OrcamentoException(String mensagem) {
			super(mensagem);
		}
	}

	/** Formatos de modelo 3D aceitos (e .zip com vários arquivos). O arquivo só é guardado e baixado, nunca aberto. */
	static final Set<String> EXTENSOES = Set.of("stl", "obj", "3mf", "step", "stp", "zip");
	static final long MAX_BYTES = 10L * 1024 * 1024;

	private final OrcamentoRepository repositorio;

	public OrcamentoService(OrcamentoRepository repositorio) {
		this.repositorio = repositorio;
	}

	@Transactional
	public Orcamento enviar(String nome, String contato, String descricao, MultipartFile arquivo) {
		String n = limpar(nome), c = limpar(contato), d = limpar(descricao);
		boolean temArquivo = arquivo != null && !arquivo.isEmpty();
		if (n.length() < 2 || n.length() > 80) throw new OrcamentoException("Informe seu nome.");
		if (c.length() < 5 || c.length() > 120) throw new OrcamentoException("Informe um WhatsApp ou e-mail para a resposta.");
		if (d.length() > 2000) throw new OrcamentoException("A descrição pode ter até 2.000 caracteres.");
		if (!temArquivo && d.length() < 10) throw new OrcamentoException("Envie um arquivo 3D ou descreva sua ideia.");
		Orcamento o = new Orcamento();
		o.setNome(n);
		o.setContato(c);
		o.setDescricao(d.isEmpty() ? null : d);
		if (temArquivo) {
			String original = arquivo.getOriginalFilename() == null ? "" : arquivo.getOriginalFilename();
			String base = original.replaceAll(".*[\\\\/]", "").replaceAll("[^\\p{L}\\p{N}._ -]", "_");
			int ponto = base.lastIndexOf('.');
			String ext = ponto < 0 ? "" : base.substring(ponto + 1).toLowerCase(Locale.ROOT);
			if (!EXTENSOES.contains(ext)) throw new OrcamentoException("Envie o modelo em STL, OBJ, 3MF, STEP ou ZIP.");
			if (arquivo.getSize() > MAX_BYTES) throw new OrcamentoException("O arquivo pode ter até 10 MB.");
			try {
				o.setArquivo(arquivo.getBytes());
			} catch (IOException e) {
				throw new OrcamentoException("Não foi possível ler o arquivo. Tente de novo.");
			}
			o.setArquivoNome(base.length() > 120 ? base.substring(base.length() - 120) : base);
			o.setArquivoBytes(arquivo.getSize());
		}
		return repositorio.save(o);
	}

	// shortcut: a lista carrega os arquivos junto; separar o arquivo em outra tabela se o volume crescer
	@Transactional(readOnly = true)
	public List<Orcamento> listar() {
		return repositorio.findAllByOrderByCriadoEmDesc();
	}

	@Transactional(readOnly = true)
	public long totalNovos() {
		return repositorio.countByRespondidoFalse();
	}

	@Transactional(readOnly = true)
	public Orcamento buscar(Long id) {
		return repositorio.findById(id).orElseThrow(() -> new OrcamentoException("Orçamento não encontrado."));
	}

	@Transactional
	public void alternarRespondido(Long id) {
		Orcamento o = buscar(id);
		o.setRespondido(!Boolean.TRUE.equals(o.getRespondido()));
		repositorio.save(o);
	}

	private static String limpar(String s) {
		return s == null ? "" : s.trim();
	}
}
