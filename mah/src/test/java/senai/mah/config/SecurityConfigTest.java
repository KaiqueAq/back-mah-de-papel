package senai.mah.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {
	@Test void corsAceitaOrigemConfiguradaDoAngular() {
		var source = new SecurityConfig(null).corsConfigurationSource("http://localhost:4200");
		var request = new MockHttpServletRequest(); request.setRequestURI("/api/produtos");
		var cors = source.getCorsConfiguration(request);
		assertNotNull(cors);
		assertTrue(cors.getAllowedOrigins().contains("http://localhost:4200"));
		assertTrue(cors.getAllowedMethods().contains("OPTIONS"));
	}
}
