package senai.mah.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import senai.mah.service.JwtService;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

class JwtAuthFilterTest {
	private final JwtService jwt = new JwtService("test-filter-secret-which-is-at-least-32-bytes-long", 30);

	@AfterEach void limparContexto() { SecurityContextHolder.clearContext(); }

	@Test void tokenValidoAutenticaAdministrador() throws Exception {
		var filter = new JwtAuthFilter(jwt);
		var request = new MockHttpServletRequest();
		request.addHeader("Authorization", "Bearer " + jwt.emitir("admin", "ROLE_ADMIN").value());
		var response = new MockHttpServletResponse();
		AtomicBoolean cadeiaExecutada = new AtomicBoolean();
		filter.doFilter(request, response, (req, res) -> cadeiaExecutada.set(true));
		assertTrue(cadeiaExecutada.get());
		assertEquals("admin", SecurityContextHolder.getContext().getAuthentication().getName());
	}

	@Test void rejeitaTokenInvalidoCom401() throws Exception {
		var filter = new JwtAuthFilter(jwt);
		var request = new MockHttpServletRequest(); request.addHeader("Authorization", "Bearer adulterado");
		var response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> fail("A cadeia não deve continuar com JWT inválido"));
		assertEquals(401, response.getStatus());
		assertTrue(response.getContentAsString().contains("Token inválido ou expirado"));
	}
}
