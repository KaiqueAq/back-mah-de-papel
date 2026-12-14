package senai.mah.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import senai.mah.dto.AgendaDisponibilidadeDTO;
import senai.mah.dto.BloqueioAgendaRequestDTO;
import senai.mah.service.AgendaService;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/agenda")
@Tag(name = "Agenda", description = "Disponibilidade pública e bloqueios administrativos")
public class AgendaController {
	private final AgendaService service;
	public AgendaController(AgendaService service) { this.service = service; }

	@GetMapping("/disponibilidade")
	@Operation(summary = "Consulta dias disponíveis, lotação e prazo mínimo")
	public List<AgendaDisponibilidadeDTO> disponibilidade(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(required = false) List<Long> produtoIds) {
		return service.disponibilidade(inicio, fim, produtoIds);
	}

	@GetMapping("/bloqueios")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Lista bloqueios administrativos", security = @SecurityRequirement(name = "bearerAuth"))
	public List<LocalDate> bloqueios(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		return service.bloqueios(inicio, fim);
	}

	@PutMapping("/bloqueios/{data}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Bloqueia ou libera um dia", security = @SecurityRequirement(name = "bearerAuth"))
	public void definirBloqueio(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
			@Valid @RequestBody BloqueioAgendaRequestDTO request) {
		service.definirBloqueio(data, request.bloqueada());
	}
}
