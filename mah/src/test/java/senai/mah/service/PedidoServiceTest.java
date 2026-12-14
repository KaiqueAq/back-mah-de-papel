package senai.mah.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import senai.mah.dto.*;
import senai.mah.entity.*;
import senai.mah.exception.ResourceNotFoundException;
import senai.mah.repository.PedidoRepository;
import senai.mah.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
	@Mock PedidoRepository pedidos;
	@Mock ProdutoRepository produtos;
	@Mock AgendaService agenda;
	private PedidoService service;
	private Produto caneca;

	@BeforeEach void configurar() {
		service = new PedidoService(pedidos, produtos, agenda,
			Clock.fixed(Instant.parse("2026-12-14T15:00:00Z"), ZoneId.of("America/Sao_Paulo")));
		caneca = new Produto("Caneca personalizada", "Caneca", "7 a 12 dias úteis", new BigDecimal("45.90"),
			"assets/caneca.png", "Caneca azul", ArteProduto.CANECA);
		ReflectionTestUtils.setField(caneca, "id", 2L);
	}

	@Test void criaPedidoGeraCodigoNormalizaTelefoneECalculaTotalComPrecoDoCatalogo() {
		when(produtos.findAllById(any())).thenReturn(List.of(caneca));
		when(pedidos.existsByCodigo(anyString())).thenReturn(false);
		when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

		PedidoResponseDTO result = service.criar(request(2, 3));

		assertTrue(result.codigo().matches("MAH-[A-Z0-9]{10}"));
		assertEquals(StatusPedido.NOVO, result.status());
		assertEquals(new BigDecimal("137.70"), result.valor());
		assertEquals("71988887777", result.telefone().replaceAll("\\D", ""));
		assertEquals("Caneca personalizada", result.itens().getFirst().nome());
		verify(agenda).validarNovoPedido(result.dataDesejada(), List.of(caneca));
	}

	@Test void ignoraPrecosEValorDoClientePoisRequestNaoOsAceitaComoFonteDeCalculo() {
		when(produtos.findAllById(any())).thenReturn(List.of(caneca));
		when(pedidos.existsByCodigo(anyString())).thenReturn(false);
		when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
		ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);

		service.criar(request(2, 2));

		verify(pedidos).save(captor.capture());
		assertEquals(new BigDecimal("91.80"), captor.getValue().getValor());
		assertEquals(new BigDecimal("45.90"), captor.getValue().getItens().getFirst().getPreco());
	}

	@Test void salvaArquivoDeReferenciaComPedido() {
		when(produtos.findAllById(any())).thenReturn(List.of(caneca));
		when(pedidos.existsByCodigo(anyString())).thenReturn(false);
		when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
		PedidoRequestDTO base = request(2, 1);
		PedidoRequestDTO comReferencia = new PedidoRequestDTO(base.cliente(), base.telefone(), base.email(), base.tema(),
			base.nomeFrase(), base.paleta(), base.observacoes(), base.linkReferencia(), base.dataDesejada(), base.itens(),
			"painel.png", "data:image/png;base64,aGVsbG8=");

		PedidoResponseDTO result = service.criar(comReferencia);

		assertEquals("painel.png", result.nomeArquivoReferencia());
		assertTrue(result.temArquivoReferencia());
	}

	@Test void rastreiaTodosPedidosSomentePorTelefoneNormalizado() {
		Pedido pedido = pedido(StatusPedido.EM_PRODUCAO);
		Pedido outroPedido = pedido(StatusPedido.NOVO);
		ReflectionTestUtils.setField(outroPedido, "codigo", "MAH-ZYXWVUTSRQ");
		when(pedidos.findAllByTelefoneNormalizadoOrderByCriadoEmDesc("71988887777")).thenReturn(List.of(pedido, outroPedido));

		List<PedidoRastreamentoResponseDTO> result = service.rastrear(new ConsultaPedidoRequest("+55 (71) 98888-7777"));

		assertEquals(2, result.size());
		assertEquals(pedido.getCodigo(), result.getFirst().codigo());
		assertEquals(StatusPedido.EM_PRODUCAO, result.getFirst().status());
		assertEquals(1, result.getFirst().itens().size());
		verify(pedidos).findAllByTelefoneNormalizadoOrderByCriadoEmDesc("71988887777");
	}

	@Test void telefoneSemPedidosProduz404Generico() {
		when(pedidos.findAllByTelefoneNormalizadoOrderByCriadoEmDesc("71900000000")).thenReturn(List.of());
		ResourceNotFoundException erro = assertThrows(ResourceNotFoundException.class,
			() -> service.rastrear(new ConsultaPedidoRequest("(71) 90000-0000")));
		assertEquals("Pedido não encontrado", erro.getMessage());
	}

	@Test void listaEConsultaPedidoAdministrativo() {
		Pedido pedido = pedido(StatusPedido.NOVO);
		when(pedidos.findByCodigo(pedido.getCodigo())).thenReturn(Optional.of(pedido));
		when(pedidos.findAllByOrderByCriadoEmDesc()).thenReturn(List.of(pedido));
		assertEquals(pedido.getCodigo(), service.buscar(pedido.getCodigo()).codigo());
		assertEquals(1, service.listar().size());
	}

	@Test void atualizaStatusEValidaAgendaAoFinalizar() {
		Pedido pedido = pedido(StatusPedido.EM_PRODUCAO);
		ReflectionTestUtils.setField(pedido, "id", 42L);
		when(pedidos.findById(42L)).thenReturn(Optional.of(pedido));
		when(pedidos.save(pedido)).thenReturn(pedido);

		assertEquals(StatusPedido.FINALIZADO, service.atualizarStatus(42L, StatusPedido.FINALIZADO).status());
		verify(agenda).validarFinalizacao(pedido);
	}

	private PedidoRequestDTO request(int produtoId, int quantidade) {
		return new PedidoRequestDTO("Ana Souza", "(71) 98888-7777", "ana@example.com", "Flores",
			"Para Ana, com carinho", "azul e rosa", "", "", LocalDate.of(2027, 1, 15),
			List.of(new ItemPedidoRequestDTO((long) produtoId, quantidade)), null, null);
	}

	private Pedido pedido(StatusPedido status) {
		Pedido pedido = new Pedido("MAH-ABCDE12345", "Ana Souza", "(71) 98888-7777", "71988887777", "ana@example.com",
			"Flores", "Para Ana", "azul", "", "", null, null, LocalDate.of(2027, 1, 15), new BigDecimal("45.90"), status,
			Instant.parse("2026-12-10T14:00:00Z"));
		pedido.adicionarItem(new ItemPedido(2L, "Caneca personalizada", 1, new BigDecimal("45.90"), "7 a 12 dias úteis"));
		return pedido;
	}
}
