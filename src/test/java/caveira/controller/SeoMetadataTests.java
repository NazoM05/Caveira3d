package caveira.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Protege as tags de compartilhamento e descrição da página pública.
 * Evita regressões silenciosas no fragmento global de CSS/metadata.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:seo_metadata")
@AutoConfigureMockMvc
class SeoMetadataTests {

    @Autowired
    MockMvc mvc;

    @Test
    void homePublicaExpõeDescricaoEMetadadosDeCompartilhamento() throws Exception {
        mvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"description\"")))
                .andExpect(content().string(containsString("property=\"og:site_name\"")))
                .andExpect(content().string(containsString("property=\"og:type\"")))
                .andExpect(content().string(containsString("property=\"og:title\"")))
                .andExpect(content().string(containsString("property=\"og:description\"")))
                .andExpect(content().string(containsString("property=\"og:image\"")))
                .andExpect(content().string(containsString("name=\"twitter:card\"")));
    }
}
