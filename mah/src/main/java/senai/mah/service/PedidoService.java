package senai.mah.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import senai.mah.dto.ConsultaPedidoRequest;
import senai.mah.dto.ItemPedidoRequestDTO;
import senai.mah.dto.PedidoRequestDTO;
import senai.mah.dto.PedidoResponseDTO;
import senai.mah.dto.PedidoRastreamentoResponseDTO;
import senai.mah.dto.ReferenciaPedidoResponseDTO;
import senai.mah.entity.ItemPedido;
import senai.mah.entity.Pedido;
import senai.mah.entity.Produto;
import senai.mah.entity.StatusPedido;
import senai.mah.exception.BusinessRuleException;
import senai.mah.exception.ResourceNotFoundException;
import senai.mah.repository.PedidoRepository;
import senai.mah.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

@Service
public class PedidoService {
	private static final char[] ALFABETO = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
	private final SecureRandom random = new SecureRandom();
	private final PedidoRepository repository;
	private final ProdutoRepository produtos;
	private final AgendaService agenda;
	private final Clock clock;
	public PedidoService(PedidoRepository repository, ProdutoRepository produtos, AgendaService agenda, Clock clock) {
		this.repository = repository; this.produtos = produtos; this.agenda = agenda; this.clock = clock;
	}

	@Transactional
	public PedidoResponseDTO criar(PedidoRequestDTO request) {
		validarReferencia(request.linkReferencia());
		validarArquivoReferencia(request.nomeArquivoReferencia(), request.arquivoReferencia());
		Set<Long> ids = new HashSet<>();
		for (ItemPedidoRequestDTO item : request.itens())
			if (!ids.add(item.produtoId())) throw new BusinessRuleException("Cada produto deve aparecer uma única vez no pedido");
		Map<Long, Produto> porId = new LinkedHashMap<>();
		produtos.findAllById(ids).forEach(produto -> porId.put(produto.getId(), produto));
		if (porId.size() != ids.size()) throw new ResourceNotFoundException("Um ou mais produtos não foram encontrados");
		List<Produto> selecionados = request.itens().stream().map(item -> porId.get(item.produtoId())).toList();
		agenda.validarNovoPedido(request.dataDesejada(), selecionados);
		String telefone = request.telefone().trim();
		String telefoneNormalizado = normalizarTelefone(telefone);
		BigDecimal total = BigDecimal.ZERO;
		List<ItemPedido> itens = new java.util.ArrayList<>();
		for (ItemPedidoRequestDTO item : request.itens()) {
			Produto produto = porId.get(item.produtoId());
			itens.add(new ItemPedido(produto.getId(), produto.getNome(), item.quantidade(), produto.getPreco(), produto.getPrazo()));
			total = total.add(produto.getPreco().multiply(BigDecimal.valueOf(item.quantidade())));
		}
		if (total.compareTo(new BigDecimal("9999999999.99")) > 0) throw new BusinessRuleException("O total do pedido excede o limite permitido");
		Pedido pedido = new Pedido(novoCodigo(), request.cliente().trim(), telefone, telefoneNormalizado, request.email().trim(),
			request.tema().trim(), request.nomeFrase().trim(), request.paleta().trim(), valorPadrao(request.observacoes()),
			valorPadrao(request.linkReferencia()), valorPadrao(request.nomeArquivoReferencia()), valorPadrao(request.arquivoReferencia()), request.dataDesejada(), total.setScale(2), StatusPedido.NOVO, Instant.now(clock));
		itens.forEach(pedido::adicionarItem);
		return PedidoResponseDTO.from(repository.save(pedido));
	}
	@Transactional(readOnly = true)
	public PedidoResponseDTO buscar(String codigo) {
		return PedidoResponseDTO.from(repository.findByCodigo(codigo).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado")));
	}
	@Transactional(readOnly = true)
	public ReferenciaPedidoResponseDTO buscarReferencia(String codigo) {
		Pedido pedido = repository.findByCodigo(codigo).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
		if (pedido.getArquivoReferencia() == null || pedido.getArquivoReferencia().isBlank())
			throw new ResourceNotFoundException("Referência não encontrada");
		return new ReferenciaPedidoResponseDTO(pedido.getNomeArquivoReferencia(), pedido.getArquivoReferencia());
	}
	@Transactional(readOnly = true)
	public List<PedidoRastreamentoResponseDTO> rastrear(ConsultaPedidoRequest request) {
		String telefone = normalizarTelefone(request.telefone());
		List<Pedido> pedidos = repository.findAllByTelefoneNormalizadoOrderByCriadoEmDesc(telefone);
		if (pedidos.isEmpty()) throw new ResourceNotFoundException("Pedido não encontrado");
		return pedidos.stream().map(PedidoRastreamentoResponseDTO::from).toList();
	}
	@Transactional(readOnly = true)
	public List<PedidoResponseDTO> listar() { return repository.findAllByOrderByCriadoEmDesc().stream().map(PedidoResponseDTO::from).toList(); }
	@Transactional
	public PedidoResponseDTO atualizarStatus(Long id, StatusPedido status) {
		Pedido pedido = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
		if (status == StatusPedido.FINALIZADO && pedido.getStatus() != StatusPedido.FINALIZADO) agenda.validarFinalizacao(pedido);
		pedido.atualizarStatus(status);
		return PedidoResponseDTO.from(repository.save(pedido));
	}
	private String novoCodigo() {
		for (int tentativa = 0; tentativa < 10; tentativa++) {
			StringBuilder codigo = new StringBuilder("MAH-");
			for (int i = 0; i < 10; i++) codigo.append(ALFABETO[random.nextInt(ALFABETO.length)]);
			if (!repository.existsByCodigo(codigo.toString())) return codigo.toString();
		}
		throw new IllegalStateException("Não foi possível gerar um código único para o pedido");
	}
	private String normalizarTelefone(String telefone) {
		String digitos = telefone.replaceAll("\\D", "");
		// O frontend pode enviar o DDI +55 embora o cadastro tenha somente o número nacional.
		if (digitos.startsWith("55") && (digitos.length() == 12 || digitos.length() == 13))
			return digitos.substring(2);
		return digitos;
	}
	private String valorPadrao(String valor) { return valor == null ? "" : valor.trim(); }
	private void validarReferencia(String valor) {
		if (valor == null || valor.isBlank()) return;
		try {
			URI uri = new URI(valor.trim());
			if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme())) || uri.getHost() == null)
				throw new BusinessRuleException("O link de referência precisa usar HTTP ou HTTPS");
		} catch (URISyntaxException ex) {
			throw new BusinessRuleException("O link de referência é inválido");
		}
	}
	private void validarArquivoReferencia(String nome, String conteudo) {
		if ((nome == null || nome.isBlank()) && (conteudo == null || conteudo.isBlank())) return;
		if (nome == null || nome.isBlank() || conteudo == null || conteudo.isBlank())
			throw new BusinessRuleException("O arquivo e o nome da referência são obrigatórios juntos");
		try {
			int separador = conteudo.indexOf(",");
			if (separador < 0 || !(conteudo.matches("data:image/(png|jpeg|webp|gif);base64,.*") || conteudo.startsWith("data:application/pdf;base64,")))
				throw new IllegalArgumentException();
			byte[] bytes = Base64.getDecoder().decode(conteudo.substring(separador + 1));
			if (bytes.length == 0 || bytes.length > 3 * 1024 * 1024) throw new IllegalArgumentException();
		} catch (IllegalArgumentException ex) {
			throw new BusinessRuleException("A referência deve ser uma imagem ou PDF de até 3 MB");
		}
	}
}
