package caveira.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

/** Pedido de orçamento da página /orcamento: ideia descrita pelo cliente e/ou arquivo 3D enviado. */
@Entity
@Getter
@Setter
public class Orcamento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 80, nullable = false)
	private String nome;

	// WhatsApp ou e-mail, do jeito que a pessoa escreveu
	@Column(length = 120, nullable = false)
	private String contato;

	@Column(length = 2000)
	private String descricao;

	@Column(length = 120)
	private String arquivoNome;

	private Long arquivoBytes;

	// Sem @Lob: no PostgreSQL ele vira "oid" (só lê dentro de transação); assim é bytea, até 10 MB
	@Column(length = 10 * 1024 * 1024)
	private byte[] arquivo;

	private LocalDateTime criadoEm;

	private Boolean respondido;

	@PrePersist
	void aoCriar() {
		criadoEm = LocalDateTime.now();
		if (respondido == null) respondido = false;
	}

	/** Tamanho do arquivo para a tela, ex.: "2,4 MB". */
	public String getArquivoTamanho() {
		if (arquivoBytes == null) return null;
		return arquivoBytes < 1024 * 1024 ? Math.max(1, arquivoBytes / 1024) + " KB"
				: String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.1f MB", arquivoBytes / (1024.0 * 1024));
	}
}
