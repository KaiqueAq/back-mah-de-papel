package senai.mah.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import senai.mah.dto.ConsultaPedidoRequest;
import senai.mah.dto.PedidoRequestDTO;
import senai.mah.dto.PedidoResponseDTO;
import senai.mah.dto.PedidoRastreamentoResponseDTO;
import senai.mah.dto.ReferenciaPedidoResponseDTO;
import senai.mah.dto.StatusPedidoRequestDTO;
import senai.mah.service.PedidoService;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Criação pública e consulta/gestão administrativa de pedidos")
public class PedidoController {
	private final PedidoService service;
	public PedidoController(PedidoService service) { this.service = service; }

	@PostMapping
	@Operation(summary = "Cria um pedido e calcula o total no servidor")
	public ResponseEntity<PedidoResponseDTO> criar(@Valid @RequestBody PedidoRequestDTO request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
	}

	@PostMapping("/rastreamento")
	@Operation(summary = "Lista pedidos para acompanhamento pelo telefone informado")
	public List<PedidoRastreamentoResponseDTO> rastrear(@Valid @RequestBody ConsultaPedidoRequest request) { return service.rastrear(request); }

	@GetMapping("/{codigo}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Consulta os dados administrativos de um pedido", security = @SecurityRequirement(name = "bearerAuth"))
	public PedidoResponseDTO buscar(@PathVariable String codigo) { return service.buscar(codigo); }

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Lista pedidos para administração", security = @SecurityRequirement(name = "bearerAuth"))
	public List<PedidoResponseDTO> listar() { return service.listar(); }

	@GetMapping("/{codigo}/referencia")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Consulta o arquivo de referência de um pedido", security = @SecurityRequirement(name = "bearerAuth"))
	public ReferenciaPedidoResponseDTO buscarReferencia(@PathVariable String codigo) { return service.buscarReferencia(codigo); }

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Atualiza o status de um pedido", security = @SecurityRequirement(name = "bearerAuth"))
	public PedidoResponseDTO atualizarStatus(@PathVariable Long id, @Valid @RequestBody StatusPedidoRequestDTO request) {
		return service.atualizarStatus(id, request.status());
	}
}
