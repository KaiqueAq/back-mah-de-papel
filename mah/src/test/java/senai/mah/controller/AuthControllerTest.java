package senai.mah.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import senai.mah.dto.LoginResponse;
import senai.mah.exception.GlobalExceptionHandler;
import senai.mah.exception.InvalidCredentialsException;
import senai.mah.service.AuthService;
import java.time.Instant;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {
	private AuthService service;
	private MockMvc mvc;
	@BeforeEach void setup() {
		service = mock(AuthService.class);
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean(); validator.afterPropertiesSet();
		mvc = MockMvcBuilders.standaloneSetup(new AuthController(service))
			.setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
	}

	@Test void loginValidoRetornaJwt() throws Exception {
		when(service.login(any())).thenReturn(new LoginResponse("jwt-de-teste", "Bearer", Instant.parse("2027-01-01T00:00:00Z"), "admin"));
		mvc.perform(post("/api/auth/login").contentType("application/json").content("{\"usuario\":\"admin\",\"senha\":\"senha-segura\"}"))
			.andExpect(status().isOk()).andExpect(jsonPath("$.token").value("jwt-de-teste"))
			.andExpect(jsonPath("$.tokenType").value("Bearer"));
	}

	@Test void credenciaisErradasRetornam401() throws Exception {
		when(service.login(any())).thenThrow(new InvalidCredentialsException());
		mvc.perform(post("/api/auth/login").contentType("application/json").content("{\"usuario\":\"admin\",\"senha\":\"errada\"}"))
			.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.erro").value("Usuário ou senha inválidos"));
	}
}
