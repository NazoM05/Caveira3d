package caveira.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import caveira.model.Orcamento;
import caveira.repository.OrcamentoRepository;

/** Página de orçamento: envio com arquivo 3D ou só com a ideia, validação e a lista do admin. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:orcamento")
@AutoConfigureMockMvc
class OrcamentoTests {

	@Autowired
	MockMvc mvc;
	@Autowired
	OrcamentoRepository repositorio;

	@Test
	void paginaPublicaConvidaAEnviarArquivoOuIdeia() throws Exception {
		mvc.perform(get("/orcamento")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Deseja fazer um orçamento?")))
				.andExpect(content().string(containsString("enctype=\"multipart/form-data\"")));
		mvc.perform(get("/home")).andExpect(content().string(containsString("href=\"/orcamento\"")));
	}

	@Test
	void envioComArquivoFicaParaOAdminBaixar() throws Exception {
		MockMultipartFile stl = new MockMultipartFile("arquivo", "../dragao final.stl", "model/stl", "solid dragao".getBytes());
		mvc.perform(multipart("/orcamento").file(stl).param("nome", "Ana Teste").param("contato", "(51) 99999-0000")
				.param("descricao", "").with(csrf()).header("X-Forwarded-For", "x"))
				.andExpect(status().is3xxRedirection()).andExpect(flash().attribute("sucesso", true));
		Orcamento o = repositorio.findAllByOrderByCriadoEmDesc().stream().filter(x -> "Ana Teste".equals(x.getNome())).findFirst().orElseThrow();
		assertEquals("dragao final.stl", o.getArquivoNome()); // sem o caminho que veio no nome
		mvc.perform(get("/admin/orcamentos").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("Ana Teste")));
		mvc.perform(get("/admin/orcamentos/" + o.getId() + "/arquivo").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Disposition", containsString("attachment")))
				.andExpect(content().bytes("solid dragao".getBytes()));
		mvc.perform(get("/admin/orcamentos").with(user("cliente").roles("USUARIO"))).andExpect(status().is3xxRedirection());
	}

	@Test
	void recusaFormatoEstranhoESemIdeiaNemArquivo() throws Exception {
		long antes = repositorio.count();
		MockMultipartFile exe = new MockMultipartFile("arquivo", "virus.exe", "application/octet-stream", new byte[] { 1 });
		mvc.perform(multipart("/orcamento").file(exe).param("nome", "Bruno").param("contato", "bruno@teste.com").with(csrf()))
				.andExpect(flash().attribute("erro", containsString("STL")));
		mvc.perform(multipart("/orcamento").param("nome", "Bruno").param("contato", "bruno@teste.com").param("descricao", "oi")
				.with(csrf())).andExpect(flash().attribute("erro", containsString("descreva")));
		assertEquals(antes, repositorio.count());
		assertTrue(antes >= 0);
	}

	@Test
	void arquivoAcimaDoLimiteVoltaParaOOrcamentoComAvisoEOutrosEnviosSeguemPara413() {
		ArquivoGrandeAdvice advice = new ArquivoGrandeAdvice();
		org.springframework.web.multipart.MaxUploadSizeExceededException grande =
				new org.springframework.web.multipart.MaxUploadSizeExceededException(10L * 1024 * 1024);

		org.springframework.mock.web.MockHttpServletRequest req = new org.springframework.mock.web.MockHttpServletRequest("POST", "/orcamento");
		org.springframework.web.servlet.FlashMap flash = new org.springframework.web.servlet.FlashMap();
		req.setAttribute(org.springframework.web.servlet.DispatcherServlet.OUTPUT_FLASH_MAP_ATTRIBUTE, flash);
		assertEquals("redirect:/orcamento", assertDoesNotThrow(() -> advice.arquivoGrande(grande, req)));
		assertEquals(ArquivoGrandeAdvice.AVISO, flash.get("erro"));

		org.springframework.mock.web.MockHttpServletRequest outro = new org.springframework.mock.web.MockHttpServletRequest("POST", "/admin/produtos/salvar");
		assertThrows(org.springframework.web.multipart.MaxUploadSizeExceededException.class, () -> advice.arquivoGrande(grande, outro));
	}

	@Test
	void orcamentoEmDestaqueNaHomeENaPecaImpressaMasNaoNaImpressora() throws Exception {
		mvc.perform(get("/home")).andExpect(status().isOk())
				.andExpect(content().string(containsString("orc-destaque")))
				.andExpect(content().string(containsString("Tem uma ideia? A gente imprime.")));
		mvc.perform(get("/detalhes/1")).andExpect(status().isOk())
				.andExpect(content().string(containsString("detalhes-orcamento")));
		mvc.perform(get("/detalhes/25")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("detalhes-orcamento"))));
	}
}
