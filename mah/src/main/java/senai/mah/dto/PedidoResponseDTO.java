package senai.mah.dto;

import senai.mah.entity.Pedido;
import senai.mah.entity.StatusPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PedidoResponseDTO(Long id, String codigo, String cliente, String telefone, String email,
	String tema, String nomeFrase, String paleta, String observacoes, String linkReferencia, String nomeArquivoReferencia, boolean temArquivoReferencia, LocalDate dataDesejada,
	List<ItemPedidoResponseDTO> itens, BigDecimal valor, Instant criadoEm, StatusPedido status) {
	public static PedidoResponseDTO from(Pedido pedido) {
		return new PedidoResponseDTO(pedido.getId(), pedido.getCodigo(), pedido.getCliente(), pedido.getTelefone(), pedido.getEmail(),
			pedido.getTema(), pedido.getNomeFrase(), pedido.getPaleta(), pedido.getObservacoes(), pedido.getLinkReferencia(), pedido.getNomeArquivoReferencia(), pedido.getArquivoReferencia() != null && !pedido.getArquivoReferencia().isBlank(),
			pedido.getDataDesejada(), pedido.getItens().stream().map(ItemPedidoResponseDTO::from).toList(), pedido.getValor(),
			pedido.getCriadoEm(), pedido.getStatus());
	}
}
