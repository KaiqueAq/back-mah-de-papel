package senai.mah.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import senai.mah.entity.AgendaDia;
import senai.mah.entity.ArteProduto;
import senai.mah.entity.Produto;
import senai.mah.exception.UnavailableDateException;
import senai.mah.repository.AgendaDiaRepository;
import senai.mah.repository.PedidoRepository;
import senai.mah.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendaServiceTest {
	@Mock AgendaDiaRepository agendaRepository;
	@Mock PedidoRepository pedidos;
	@Mock ProdutoRepository produtos;
	private AgendaService service;
	private final LocalDate hoje = LocalDate.of(2026, 12, 14);
	private final LocalDate dataFutura = LocalDate.of(2027, 1, 15);
	private Produto caneca;

	@BeforeEach void setup() {
		service = new AgendaService(agendaRepository, pedidos, produtos,
			Clock.fixed(Instant.parse("2026-12-14T15:00:00Z"), ZoneId.of("America/Sao_Paulo")));
		caneca = new Produto("Caneca", "Caneca", "7 a 12 dias úteis", new BigDecimal("45.90"), "assets/caneca.png", "Caneca", ArteProduto.CANECA);
	}

	@Test void calculaPrazoEmDiasUteisAPartirDoPrazoDosProdutos() {
		LocalDate prazo = service.calcularPrazoMinimo(List.of(caneca), hoje);
		assertEquals(LocalDate.of(2026, 12, 30), prazo);
	}

	@Test void somaDiasUteisDosProdutosSelecionados() {
		Produto adesivo = new Produto("Adesivo", "Adesivo", "5 a 7 dias úteis", new BigDecimal("10.00"), "assets/adesivo.png", "Adesivo", ArteProduto.CARTOES);
		assertEquals(LocalDate.of(2027, 1, 8), service.calcularPrazoMinimo(List.of(caneca, adesivo), hoje));
	}

	@Test void contaPedidosEBloqueiosNaConsultaDeDisponibilidade() {
		when(produtos.findAllById(List.of(2L))).thenReturn(List.of(caneca));
		when(agendaRepository.existsByDataAndBloqueadaTrue(any())).thenReturn(false);
		when(pedidos.countByDataDesejada(any())).thenReturn(0L, 3L);
		var result = service.disponibilidade(LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 16), List.of(2L));
		assertTrue(result.getFirst().disponivel());
		assertEquals(0, result.getFirst().contagemPedidos());
		assertFalse(result.getLast().disponivel());
		assertEquals(3, result.getLast().contagemPedidos());
	}

	@Test void criaBloqueioPersistidoComLockDaData() {
		LocalDate data = LocalDate.of(2027, 1, 15);
		AgendaDia dia = new AgendaDia(data, false);
		when(agendaRepository.buscarParaAtualizacao(data)).thenReturn(java.util.Optional.of(dia));
		when(agendaRepository.save(dia)).thenReturn(dia);
		service.definirBloqueio(data, true);
		assertTrue(dia.isBloqueada());
		verify(agendaRepository).criarSeAusente(data);
	}

	@Test void recusaPedidoQuandoDataEstaLotadaSobLock() {
		AgendaDia dia = new AgendaDia(dataFutura, false);
		when(agendaRepository.buscarParaAtualizacao(dataFutura)).thenReturn(java.util.Optional.of(dia));
		when(pedidos.findAllByDataDesejadaForUpdate(dataFutura)).thenReturn(List.of(mock(senai.mah.entity.Pedido.class),
			mock(senai.mah.entity.Pedido.class), mock(senai.mah.entity.Pedido.class)));
		assertThrows(UnavailableDateException.class, () -> service.validarNovoPedido(dataFutura, List.of(caneca)));
		verify(agendaRepository).criarSeAusente(dataFutura);
	}

	@Test void rejeitaFimDeSemana() {
		LocalDate sabado = LocalDate.of(2027, 1, 16);
		when(agendaRepository.buscarParaAtualizacao(sabado)).thenReturn(java.util.Optional.of(new AgendaDia(sabado, false)));
		assertThrows(UnavailableDateException.class, () -> service.validarNovoPedido(sabado, List.of(caneca)));
		verifyNoInteractions(pedidos);
	}
}
