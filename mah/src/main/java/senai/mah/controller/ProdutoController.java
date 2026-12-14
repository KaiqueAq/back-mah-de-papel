package senai.mah.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import senai.mah.dto.ProdutoRequestDTO;
import senai.mah.dto.ProdutoResponseDTO;
import senai.mah.service.ProdutoService;
import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Catálogo público e gerenciamento administrativo de produtos")
public class ProdutoController {
	private final ProdutoService service;
	public ProdutoController(ProdutoService service) { this.service = service; }

	@GetMapping
	@Operation(summary = "Lista o catálogo público")
	public List<ProdutoResponseDTO> listar() { return service.listar(); }

	@GetMapping("/{id}")
	@Operation(summary = "Consulta um produto público")
	public ProdutoResponseDTO buscar(@PathVariable Long id) { return service.buscar(id); }

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Cadastra um produto", security = @SecurityRequirement(name = "bearerAuth"))
	public ResponseEntity<ProdutoResponseDTO> criar(@Valid @RequestBody ProdutoRequestDTO request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Atualiza um produto", security = @SecurityRequirement(name = "bearerAuth"))
	public ProdutoResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequestDTO request) {
		return service.atualizar(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Exclui um produto", security = @SecurityRequirement(name = "bearerAuth"))
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		service.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
