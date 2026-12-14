package senai.mah;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import senai.mah.service.JwtService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {
	@Autowired MockMvc mvc;
	@Autowired JwtService jwtService;

	@Test void catalogoELoginSaoPublicosEOperacoesDeEscritaExigemAdmin() throws Exception {
		mvc.perform(get("/api/produtos")).andExpect(status().isOk());
		mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON).content(produtoJson()))
			.andExpect(status().isUnauthorized());

		String token = jwtService.emitir("admin-test", "ROLE_ADMIN").value();
		mvc.perform(post("/api/produtos").header("Authorization", "Bearer " + token)
			.contentType(MediaType.APPLICATION_JSON).content(produtoJson()))
			.andExpect(status().isCreated());
	}

	@Test void pedidosAdministrativosExigemJwtMasRastreamentoPermanecePublico() throws Exception {
		mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());
		String token = jwtService.emitir("admin-test", "ROLE_ADMIN").value();
		mvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
		mvc.perform(post("/api/pedidos/rastreamento").contentType(MediaType.APPLICATION_JSON)
			.content("{\"telefone\":\"(71) 90000-0000\"}"))
			.andExpect(status().isNotFound()).andExpect(jsonPath("$.erro").value("Pedido não encontrado"));
	}

	@Test void swaggerEstaAbertoSemAutenticacao() throws Exception {
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
	}

	private String produtoJson() {
		return "{\"nome\":\"Produto de segurança\",\"descricao\":\"Teste de autorização\",\"prazo\":\"7 dias úteis\","
			+ "\"preco\":10.00,\"imagem\":\"assets/teste.png\",\"alt\":\"Imagem de teste\",\"arte\":\"caderno\"}";
	}
}
