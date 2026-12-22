package caveira.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Dashboard do admin: gráfico dos 12 meses, mini gráficos e barras por categoria. */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:admindashboard", "app.admin-inicial.email=dono@teste.com"})
@AutoConfigureMockMvc
class AdminDashboardTests {

	@Autowired MockMvc mvc;

	@Test
	void sparklineEscalaAte110por30() {
		assertEquals("0.0,28.0 55.0,15.0 110.0,2.0", AdminDashboardController.sparkline(List.of(0, 5, 10)));
		assertEquals("0.0,28.0 110.0,28.0", AdminDashboardController.sparkline(List.of(BigDecimal.ZERO, BigDecimal.ZERO)));
	}

	@Test
	void dashboardMostraOsBlocosNovos() throws Exception {
		mvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("Bem-vindo,")))
				.andExpect(content().string(containsString("class=\"adm-barras\"")))
				.andExpect(content().string(containsString("PRODUTOS ATIVOS POR CATEGORIA")))
				.andExpect(content().string(containsString("class=\"adm-perfil-foto\"")))
				.andExpect(content().string(containsString("Caveira 3D · Admin")));
		mvc.perform(get("/admin/dashboard").with(user("DONO@teste.com").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("Product Owner")));
	}
}
