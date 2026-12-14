package senai.mah.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import senai.mah.dto.LoginRequest;
import senai.mah.dto.LoginResponse;
import senai.mah.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Acesso administrativo por usuário e senha")
public class AuthController {
	private final AuthService service;
	public AuthController(AuthService service) { this.service = service; }
	@PostMapping("/login")
	@Operation(summary = "Entrar na área administrativa")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(service.login(request));
	}
}
