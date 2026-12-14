package senai.mah.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import senai.mah.dto.AgendaDisponibilidadeDTO;
import senai.mah.dto.BloqueioAgendaRequestDTO;
import senai.mah.exception.GlobalExceptionHandler;
import senai.mah.service.AgendaService;
import java.time.LocalDate;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AgendaControllerTest {
	private AgendaService service;
	private MockMvc mvc;
	@BeforeEach void setup() {
		service = mock(AgendaService.class);
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean(); validator.afterPropertiesSet();
		mvc = MockMvcBuilders.standaloneSetup(new AgendaController(service))
			.setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
	}

	@Test void retornaDisponibilidadePublicaComContagem() throws Exception {
		when(service.disponibilidade(LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 15), List.of(2L)))
			.thenReturn(List.of(new AgendaDisponibilidadeDTO(LocalDate.of(2027, 1, 15), true, false, 1, 3, LocalDate.of(2027, 1, 4))));
		mvc.perform(get("/api/agenda/disponibilidade?inicio=2027-01-15&fim=2027-01-15&produtoIds=2"))
			.andExpect(status().isOk()).andExpect(jsonPath("$[0].contagemPedidos").value(1))
			.andExpect(jsonPath("$[0].disponivel").value(true));
	}

	@Test void permiteAtualizarBloqueioAdministrativo() throws Exception {
		mvc.perform(put("/api/agenda/bloqueios/2027-01-15").contentType("application/json")
			.content("{\"bloqueada\":true}"))
			.andExpect(status().isOk());
		verify(service).definirBloqueio(LocalDate.of(2027, 1, 15), true);
	}
}
