package senai.mah.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import senai.mah.dto.LoginRequest;
import senai.mah.dto.LoginResponse;
import senai.mah.entity.User;
import senai.mah.exception.InvalidCredentialsException;
import senai.mah.repository.UserRepository;

@Service
public class AuthService {
	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final String adminUsername;

	public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService,
			@Value("${app.admin.username}") String adminUsername) {
		this.users = users; this.passwordEncoder = passwordEncoder; this.jwtService = jwtService; this.adminUsername = adminUsername;
	}

	public LoginResponse login(LoginRequest request) {
		String username = request.usuario() == null || request.usuario().isBlank() ? adminUsername : request.usuario().trim();
		User user = users.findByUsernameIgnoreCase(username)
			.filter(found -> passwordEncoder.matches(request.senha(), found.getPasswordHash()))
			.orElseThrow(InvalidCredentialsException::new);
		JwtService.IssuedToken token = jwtService.emitir(user.getUsername(), user.getRole());
		return new LoginResponse(token.value(), "Bearer", token.expiresAt(), user.getUsername());
	}
}
