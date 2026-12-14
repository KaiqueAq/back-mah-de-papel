package senai.mah.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import senai.mah.dto.ProdutoResponseDTO;
import senai.mah.entity.ArteProduto;
import senai.mah.exception.DuplicateProductException;
import senai.mah.exception.GlobalExceptionHandler;
import senai.mah.service.ProdutoService;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProdutoControllerTest {
	private ProdutoService service;
	private MockMvc mvc;
	@BeforeEach void setup() {
		service = mock(ProdutoService.class);
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean(); validator.afterPropertiesSet();
		mvc = MockMvcBuilders.standaloneSetup(new ProdutoController(service))
			.setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
	}

	@Test void catalogoPublicoRetornaContratoAngular() throws Exception {
		when(service.listar()).thenReturn(List.of(produto()));
		mvc.perform(get("/api/produtos")).andExpect(status().isOk())
			.andExpect(jsonPath("$[0].nome").value("Caneca personalizada"))
			.andExpect(jsonPath("$[0].preco").value(45.9)).andExpect(jsonPath("$[0].arte").value("caneca"));
	}

	@Test void criacaoAdminValidaCampos() throws Exception {
		when(service.criar(any())).thenReturn(produto());
		mvc.perform(post("/api/produtos").contentType("application/json").content(jsonProduto()))
			.andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(2));
	}

	@Test void nomeDuplicadoRetorna409() throws Exception {
		when(service.criar(any())).thenThrow(new DuplicateProductException("Já existe um produto com esse nome"));
		mvc.perform(post("/api/produtos").contentType("application/json").content(jsonProduto()))
			.andExpect(status().isConflict());
	}

	@Test void produtoInvalidoRetorna400() throws Exception {
		mvc.perform(post("/api/produtos").contentType("application/json").content("{\"nome\":\"\",\"preco\":-1}"))
			.andExpect(status().isBadRequest());
		verifyNoInteractions(service);
	}

	private ProdutoResponseDTO produto() {
		return new ProdutoResponseDTO(2L, "Caneca personalizada", "Um toque de personalidade.", "7 a 12 dias úteis",
			new BigDecimal("45.90"), "assets/caneca.png", "Caneca azul", ArteProduto.CANECA);
	}
	private String jsonProduto() {
		return "{\"nome\":\"Caneca personalizada\",\"descricao\":\"Um toque de personalidade.\",\"prazo\":\"7 a 12 dias úteis\","
			+ "\"preco\":45.90,\"imagem\":\"assets/caneca.png\",\"alt\":\"Caneca azul\",\"arte\":\"caneca\"}";
	}
}
