package senai.mah.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import senai.mah.dto.AgendaDisponibilidadeDTO;
import senai.mah.entity.AgendaDia;
import senai.mah.entity.Pedido;
import senai.mah.entity.Produto;
import senai.mah.exception.BusinessRuleException;
import senai.mah.exception.ResourceNotFoundException;
import senai.mah.exception.UnavailableDateException;
import senai.mah.repository.AgendaDiaRepository;
import senai.mah.repository.PedidoRepository;
import senai.mah.repository.ProdutoRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AgendaService {
	public static final int CAPACIDADE_DIARIA = 3;
	private final AgendaDiaRepository agendaRepository;
	private final PedidoRepository pedidoRepository;
	private final ProdutoRepository produtoRepository;
	private final Clock clock;

	public AgendaService(AgendaDiaRepository agendaRepository, PedidoRepository pedidoRepository,
			ProdutoRepository produtoRepository, Clock clock) {
		this.agendaRepository = agendaRepository; this.pedidoRepository = pedidoRepository;
		this.produtoRepository = produtoRepository; this.clock = clock;
	}

	@Transactional(readOnly = true)
	public List<AgendaDisponibilidadeDTO> disponibilidade(LocalDate inicio, LocalDate fim, List<Long> produtoIds) {
		validarIntervalo(inicio, fim);
		List<Produto> produtos = buscarProdutos(produtoIds);
		LocalDate prazoMinimo = calcularPrazoMinimo(produtos, hoje());
		List<AgendaDisponibilidadeDTO> resultado = new ArrayList<>();
		for (LocalDate data = inicio; !data.isAfter(fim); data = data.plusDays(1)) {
			boolean bloqueada = agendaRepository.existsByDataAndBloqueadaTrue(data);
			long pedidos = pedidoRepository.countByDataDesejada(data);
			boolean disponivel = diaUtil(data) && !data.isBefore(prazoMinimo) && !bloqueada && pedidos < CAPACIDADE_DIARIA;
			resultado.add(new AgendaDisponibilidadeDTO(data, disponivel, bloqueada, pedidos, CAPACIDADE_DIARIA, prazoMinimo));
		}
		return resultado;
	}

	@Transactional(readOnly = true)
	public List<LocalDate> bloqueios(LocalDate inicio, LocalDate fim) {
		validarIntervalo(inicio, fim);
		return agendaRepository.findAllByDataBetweenOrderByData(inicio, fim).stream()
			.filter(AgendaDia::isBloqueada).map(AgendaDia::getData).toList();
	}

	@Transactional
	public void definirBloqueio(LocalDate data, boolean bloqueada) {
		if (data.isBefore(hoje()) || !diaUtil(data))
			throw new BusinessRuleException("Só é possível alterar bloqueios de dias úteis a partir de hoje");
		AgendaDia dia = lockDia(data);
		dia.definirBloqueio(bloqueada);
		agendaRepository.save(dia);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void validarNovoPedido(LocalDate data, List<Produto> produtos) {
		AgendaDia agenda = lockDia(data);
		if (!diaUtil(data)) throw new UnavailableDateException("A data desejada precisa ser um dia útil");
		LocalDate prazoMinimo = calcularPrazoMinimo(produtos, hoje());
		if (data.isBefore(prazoMinimo)) throw new UnavailableDateException("A data desejada está antes do prazo mínimo dos produtos");
		if (agenda.isBloqueada()) throw new UnavailableDateException("A data desejada está bloqueada");
		if (pedidoRepository.findAllByDataDesejadaForUpdate(data).size() >= CAPACIDADE_DIARIA)
			throw new UnavailableDateException("A data desejada já atingiu a capacidade máxima");
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void validarFinalizacao(Pedido pedido) {
		AgendaDia agenda = lockDia(pedido.getDataDesejada());
		if (agenda.isBloqueada()) throw new UnavailableDateException("A data do pedido está bloqueada");
		long outrosPedidos = pedidoRepository.findAllByDataDesejadaForUpdate(pedido.getDataDesejada()).stream()
			.filter(outro -> !outro.getId().equals(pedido.getId())).count();
		if (outrosPedidos >= CAPACIDADE_DIARIA)
			throw new UnavailableDateException("A data do pedido já atingiu a capacidade máxima");
	}

	public LocalDate calcularPrazoMinimo(List<Produto> produtos, LocalDate hoje) {
		int diasUteis = Math.max(1, produtos.stream().mapToInt(produto -> {
			java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(produto.getPrazo());
			int ultimo = 1;
			while (matcher.find()) ultimo = Integer.parseInt(matcher.group());
			return ultimo;
		}).sum());
		LocalDate data = hoje;
		for (int restante = diasUteis; restante > 0;) {
			data = data.plusDays(1);
			if (diaUtil(data)) restante--;
		}
		return data;
	}

	private List<Produto> buscarProdutos(List<Long> ids) {
		if (ids == null || ids.isEmpty()) return List.of();
		if (ids.size() > 100) throw new BusinessRuleException("Selecione até 100 produtos para calcular a disponibilidade");
		List<Produto> produtos = produtoRepository.findAllById(ids);
		if (produtos.size() != ids.stream().distinct().count()) throw new ResourceNotFoundException("Um ou mais produtos não foram encontrados");
		return produtos;
	}

	private AgendaDia lockDia(LocalDate data) {
		agendaRepository.criarSeAusente(data);
		return agendaRepository.buscarParaAtualizacao(data).orElseThrow(() -> new IllegalStateException("Não foi possível bloquear a data da agenda"));
	}
	private void validarIntervalo(LocalDate inicio, LocalDate fim) {
		if (inicio == null || fim == null || fim.isBefore(inicio) || fim.isAfter(inicio.plusDays(92)))
			throw new BusinessRuleException("Informe um intervalo válido de até 93 dias");
	}
	private LocalDate hoje() { return LocalDate.now(clock); }
	private boolean diaUtil(LocalDate data) { return data.getDayOfWeek() != DayOfWeek.SATURDAY && data.getDayOfWeek() != DayOfWeek.SUNDAY; }
}
