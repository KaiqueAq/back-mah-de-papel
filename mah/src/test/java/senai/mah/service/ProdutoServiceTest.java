package senai.mah.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import senai.mah.dto.ProdutoRequestDTO;
import senai.mah.entity.ArteProduto;
import senai.mah.entity.Produto;
import senai.mah.exception.DuplicateProductException;
import senai.mah.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {
	@Mock ProdutoRepository repository;
	private ProdutoService service;
	@BeforeEach void setup() { service = new ProdutoService(repository); }

	@Test void listaCatalogoEGravaProduto() {
		Produto produto = produto("Caneca personalizada");
		ReflectionTestUtils.setField(produto, "id", 2L);
		when(repository.findAllByOrderByNomeAsc()).thenReturn(List.of(produto));
		when(repository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));
		when(repository.existsByNomeNormalizado(any())).thenReturn(false);
		assertEquals(1, service.listar().size());
		assertEquals("caneca", service.criar(request("Caneca personalizada")).arte().getValor());
	}

	@Test void impedeNomeDuplicadoIgnorandoMaiusculasEMinusculas() {
		when(repository.existsByNomeNormalizado("caneca personalizada")).thenReturn(true);
		assertThrows(DuplicateProductException.class, () -> service.criar(request("CANeca Personalizada")));
		verify(repository, never()).save(any());
	}

	private ProdutoRequestDTO request(String nome) {
		return new ProdutoRequestDTO(nome, "Caneca personalizada", "7 a 12 dias úteis", new BigDecimal("45.90"),
			"assets/caneca.png", "Caneca azul", ArteProduto.CANECA);
	}
	private Produto produto(String nome) {
		return new Produto(nome, "Caneca personalizada", "7 a 12 dias úteis", new BigDecimal("45.90"),
			"assets/caneca.png", "Caneca azul", ArteProduto.CANECA);
	}
}
