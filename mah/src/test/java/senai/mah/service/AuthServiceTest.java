package senai.mah.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import senai.mah.dto.LoginRequest;
import senai.mah.entity.User;
import senai.mah.exception.InvalidCredentialsException;
import senai.mah.repository.UserRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
	private UserRepository users;
	private BCryptPasswordEncoder encoder;
	private JwtService jwt;
	private AuthService service;

	@BeforeEach void setup() {
		users = mock(UserRepository.class);
		encoder = new BCryptPasswordEncoder();
		jwt = new JwtService("this-is-a-test-jwt-secret-that-has-at-least-32-bytes", 60);
		service = new AuthService(users, encoder, jwt, "admin");
	}

	@Test void autenticaComSenhaBcryptEEmiteJwtAdmin() {
		String hash = encoder.encode("senha-segura-123");
		when(users.findByUsernameIgnoreCase("admin")).thenReturn(java.util.Optional.of(new User("admin", hash, "ROLE_ADMIN")));
		var response = service.login(new LoginRequest("", "senha-segura-123"));
		assertEquals("Bearer", response.tokenType());
		assertEquals("admin", response.usuario());
		assertEquals("ROLE_ADMIN", jwt.validar(response.token()).get("role", String.class));
	}

	@Test void retornaErroGenericoParaCredenciaisInvalidas() {
		when(users.findByUsernameIgnoreCase("admin")).thenReturn(java.util.Optional.of(new User("admin", encoder.encode("senha-certa-123"), "ROLE_ADMIN")));
		assertThrows(InvalidCredentialsException.class, () -> service.login(new LoginRequest("admin", "senha-errada")));
	}
}
