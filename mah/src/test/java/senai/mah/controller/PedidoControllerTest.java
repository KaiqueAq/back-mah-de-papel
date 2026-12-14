package senai.mah.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import senai.mah.dto.*;
import senai.mah.entity.StatusPedido;
import senai.mah.exception.GlobalExceptionHandler;
import senai.mah.exception.ResourceNotFoundException;
import senai.mah.service.PedidoService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PedidoControllerTest {
	private PedidoService service;
	private MockMvc mvc;

	@BeforeEach void configurar() {
		service = mock(PedidoService.class);
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mvc = MockMvcBuilders.standaloneSetup(new PedidoController(service))
			.setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
	}

	@Test void criaPedidoComContratoAngularERetorna201() throws Exception {
		when(service.criar(any())).thenReturn(response("MAH-ABCDE12345"));
		mvc.perform(post("/api/pedidos").contentType("application/json").content(jsonPedido()))
			.andExpect(status().isCreated()).andExpect(jsonPath("$.codigo").value("MAH-ABCDE12345"))
			.andExpect(jsonPath("$.valor").value(91.8)).andExpect(jsonPath("$.status").value("Novo"));
	}

	@Test void rejeitaPedidoInvalidoAntesDeChamarServico() throws Exception {
		mvc.perform(post("/api/pedidos").contentType("application/json")
			.content("{\"cliente\":\"\",\"telefone\":\"abc\",\"email\":\"invalido\",\"itens\":[]}"))
			.andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos").exists());
		verifyNoInteractions(service);
	}

	@Test void consultaRastreamentoDevolveApenasDadosNecessarios() throws Exception {
		when(service.rastrear(any())).thenReturn(List.of(new PedidoRastreamentoResponseDTO("MAH-ABCDE12345", StatusPedido.EM_PRODUCAO,
			Instant.parse("2026-12-10T14:00:00Z"), LocalDate.of(2027, 1, 15), new BigDecimal("45.90"),
			List.of(new ItemPedidoResponseDTO(2L, "Caneca personalizada", 1, new BigDecimal("45.90"), "7 a 12 dias úteis")))));
		mvc.perform(post("/api/pedidos/rastreamento").contentType("application/json")
			.content("{\"telefone\":\"(71) 98888-7777\"}"))
			.andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("Em Produção"))
			.andExpect(jsonPath("$[0].itens[0].nome").value("Caneca personalizada"))
			.andExpect(jsonPath("$[0].cliente").doesNotExist()).andExpect(jsonPath("$[0].telefone").doesNotExist());
	}

	@Test void rejeitaConsultaDeRastreamentoInvalida() throws Exception {
		mvc.perform(post("/api/pedidos/rastreamento").contentType("application/json")
			.content("{\"telefone\":\"abc\"}"))
			.andExpect(status().isBadRequest());
		verifyNoInteractions(service);
	}

	@Test void pedidoSemCorrespondenciaRetorna404Generico() throws Exception {
		when(service.rastrear(any())).thenThrow(new ResourceNotFoundException("Pedido não encontrado"));
		mvc.perform(post("/api/pedidos/rastreamento").contentType("application/json")
			.content("{\"telefone\":\"71900000000\"}"))
			.andExpect(status().isNotFound()).andExpect(jsonPath("$.erro").value("Pedido não encontrado"));
	}

	@Test void atualizaStatusPeloIdEUsaRotuloDoFrontend() throws Exception {
		when(service.atualizarStatus(42L, StatusPedido.EM_PRODUCAO)).thenReturn(response("MAH-ABCDE12345"));
		mvc.perform(patch("/api/pedidos/42/status").contentType("application/json").content("{\"status\":\"Em Produção\"}"))
			.andExpect(status().isOk());
	}

	@Test void consultaArquivoDeReferenciaAdministrativo() throws Exception {
		when(service.buscarReferencia("MAH-ABCDE12345")).thenReturn(new ReferenciaPedidoResponseDTO("painel.png", "data:image/png;base64,aGVsbG8="));
		mvc.perform(get("/api/pedidos/MAH-ABCDE12345/referencia"))
			.andExpect(status().isOk()).andExpect(jsonPath("$.nomeArquivo").value("painel.png"))
			.andExpect(jsonPath("$.conteudo").value("data:image/png;base64,aGVsbG8="));
	}

	private PedidoResponseDTO response(String codigo) {
		return new PedidoResponseDTO(42L, codigo, "Ana Souza", "(71) 98888-7777", "ana@example.com", "Flores", "Para Ana",
			"azul", "", "", null, false, LocalDate.of(2027, 1, 15), List.of(), new BigDecimal("91.80"),
			Instant.parse("2026-12-10T14:00:00Z"), StatusPedido.NOVO);
	}

	private String jsonPedido() {
		return "{\"cliente\":\"Ana Souza\",\"telefone\":\"(71) 98888-7777\",\"email\":\"ana@example.com\",\"tema\":\"Flores\","
			+ "\"nomeFrase\":\"Para Ana\",\"paleta\":\"azul e rosa\",\"dataDesejada\":\"2027-01-15\",\"valor\":0,"
			+ "\"itens\":[{\"produtoId\":2,\"nome\":\"falso\",\"quantidade\":2,\"preco\":0,\"prazo\":\"0\"}]}";
	}
}
