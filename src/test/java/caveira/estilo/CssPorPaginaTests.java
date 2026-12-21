package caveira.estilo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Garante a regra do AGENTS.md: o CSS é quebrado por página
 * (base + comum do grupo + página + ajustes globais, nessa ordem) e cada
 * página o recebe pelo fragmento fragments/css.html informando o seu arquivo.
 */
class CssPorPaginaTests {

	private static final Path TEMPLATES = Path.of("src/main/resources/templates");
	private static final Path STATIC = Path.of("src/main/resources/static");
	private static final Path CSS = STATIC.resolve("css");
	private static final Path FRAGMENTO_CSS = TEMPLATES.resolve("fragments/css.html");
	private static final Pattern STYLE_INLINE = Pattern.compile("(^|[\\s<`])style=\"");
	private static final Pattern CHAMADA_CSS = Pattern.compile(
			"~\\{fragments/css :: css\\(('([^']+)'|null), ('([^']+)'|null)\\)\\}");

	private static List<Path> arquivos(Path raiz, String extensao) throws IOException {
		try (Stream<Path> s = Files.walk(raiz)) {
			return s.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(extensao)).toList();
		}
	}

	private static String ler(Path p) throws IOException {
		return Files.readString(p, StandardCharsets.UTF_8);
	}

	@Test
	void cssSoExisteNosDiretoriosPermitidos() throws IOException {
		assertTrue(Files.exists(CSS.resolve("base.css")), "Falta css/base.css");
		assertTrue(Files.exists(CSS.resolve("ajustes-globais.css")), "Falta css/ajustes-globais.css");
		assertTrue(!Files.exists(CSS.resolve("site.css")), "O antigo css/site.css não deve voltar");
		for (Path p : arquivos(STATIC, ".css")) {
			Path rel = CSS.relativize(p);
			boolean permitido = rel.getNameCount() == 1
					|| (rel.getNameCount() == 2
							&& (rel.getName(0).toString().equals("paginas")
									|| rel.getName(0).toString().equals("admin")));
			assertTrue(permitido, "CSS fora de css/, css/paginas/ ou css/admin/: " + p);
			assertTrue(!ler(p).contains("@import"), "@import proibido em " + p);
		}
	}

	@Test
	void nenhumTemplateTemBlocoStyleForaDoFragmentoCss() throws IOException {
		for (Path p : arquivos(TEMPLATES, ".html")) {
			if (p.equals(FRAGMENTO_CSS)) continue;
			assertTrue(!ler(p).contains("<style"),
					"Bloco <style> proibido em " + p + " (use o .css da página)");
		}
		String fragmento = ler(FRAGMENTO_CSS);
		long blocos = fragmento.lines().filter(l -> l.contains("<style")).count();
		long dinamicos = fragmento.lines().filter(l -> l.contains("<style th:utext")).count();
		assertTrue(blocos == dinamicos,
				"Em fragments/css.html só podem existir os <style th:utext> do painel");
	}

	@Test
	void nenhumTemplateOuScriptUsaStyleInline() throws IOException {
		List<Path> alvos = Stream.concat(arquivos(TEMPLATES, ".html").stream(), arquivos(STATIC, ".js").stream()).toList();
		for (Path p : alvos) {
			assertTrue(!STYLE_INLINE.matcher(ler(p)).find(),
					"style=\"...\" proibido em " + p + " (crie uma classe no .css da página)");
		}
	}

	@Test
	void todaPaginaChamaOFragmentoComSeuArquivoCss() throws IOException {
		for (Path p : arquivos(TEMPLATES, ".html")) {
			if (p.startsWith(TEMPLATES.resolve("fragments"))) continue;
			String html = ler(p);
			Matcher m = CHAMADA_CSS.matcher(html);
			assertTrue(m.find(), "Página sem css('pagina', 'comum') no <head>: " + p);
			for (int grupo : new int[] { 2, 4 }) {
				String nome = m.group(grupo);
				if (nome != null) {
					assertTrue(Files.exists(CSS.resolve(nome + ".css")),
							"CSS citado em " + p + " não existe: css/" + nome + ".css");
				}
			}
			assertTrue(!html.contains("rel=\"stylesheet\""), "Folha de estilo direta proibida em " + p);
		}
	}

	@Test
	void fragmentoCarregaNaOrdemBaseComumPaginaAjustesEPainel() throws IOException {
		String f = ler(FRAGMENTO_CSS);
		int base = f.indexOf("@{/css/base.css(");
		int comum = f.indexOf("${comum}");
		int pagina = f.indexOf("${pagina}");
		int ajustes = f.indexOf("@{/css/ajustes-globais.css(");
		int painel = f.indexOf("<style th:utext=\"${site.cssTema}\"");
		assertTrue(base >= 0 && comum > base && pagina > comum && ajustes > pagina && painel > ajustes,
				"Ordem obrigatória: base -> comum -> página -> ajustes-globais -> cores do painel");
	}

	/** A sidebar da loja aparece em todas as páginas: regra dela em arquivo de página só vale ali e quebra o resto. */
	@Test
	void regrasDaSidebarDaLojaFicamNoBaseOuNosAjustes() throws IOException {
		Pattern seletorSidebar = Pattern.compile("(^|[\\s,>+~(])\\.sidebar[-\\s.:\\[{]", Pattern.MULTILINE);
		for (Path css : arquivos(CSS, ".css")) {
			String nome = CSS.relativize(css).toString().replace('\\', '/');
			if (nome.equals("base.css") || nome.equals("ajustes-globais.css")) continue;
			String semComentarios = ler(css).replaceAll("(?s)/\\*.*?\\*/", "");
			Matcher m = Pattern.compile("([^{}]+)\\{").matcher(semComentarios);
			while (m.find()) {
				String seletor = m.group(1).replace(".admin-ui:has(.comercial-page) .sidebar", "");
				assertTrue(!seletorSidebar.matcher(seletor).find(), nome + " tem regra da sidebar (mover para base.css): " + seletor.strip());
			}
		}
	}

	/** Toda regra abre e fecha no mesmo arquivo: declaração solta ou chave aberta = regra cortada ao meio na divisão. */
	@Test
	void nenhumArquivoTemRegraCortadaAoMeio() throws IOException {
		for (Path css : arquivos(CSS, ".css")) {
			String t = ler(css);
			int nivel = 0;
			char aspas = 0;
			StringBuilder solto = new StringBuilder();
			for (int i = 0; i < t.length(); i++) {
				char c = t.charAt(i);
				if (aspas != 0) { // dentro de string (data: URLs longas): só procura o fecho
					if (c == '\\') i++;
					else if (c == aspas) aspas = 0;
					continue;
				}
				if (c == '/' && i + 1 < t.length() && t.charAt(i + 1) == '*') { // comentário
					int fim = t.indexOf("*/", i + 2);
					i = fim < 0 ? t.length() : fim + 1;
					continue;
				}
				if (c == '"' || c == '\'') { aspas = c; continue; }
				if (c == '{') { nivel++; solto.setLength(0); }
				else if (c == '}') { nivel--; solto.setLength(0); assertTrue(nivel >= 0, css + ": '}' sobrando"); }
				else if (c == ';' && nivel == 0) {
					assertTrue(solto.toString().strip().startsWith("@"), css + ": declaração fora de regra: " + solto.toString().strip());
					solto.setLength(0);
				} else solto.append(c);
			}
			assertTrue(nivel == 0, css + ": chave aberta no fim do arquivo");
		}
	}
}
