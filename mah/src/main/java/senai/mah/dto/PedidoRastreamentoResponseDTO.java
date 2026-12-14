package senai.mah.dto;

import senai.mah.entity.Pedido;
import senai.mah.entity.StatusPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PedidoRastreamentoResponseDTO(String codigo, StatusPedido status, Instant criadoEm,
	LocalDate dataDesejada, BigDecimal valor, List<ItemPedidoResponseDTO> itens) {
	public static PedidoRastreamentoResponseDTO from(Pedido pedido) {
		return new PedidoRastreamentoResponseDTO(pedido.getCodigo(), pedido.getStatus(), pedido.getCriadoEm(), pedido.getDataDesejada(),
			pedido.getValor(), pedido.getItens().stream().map(ItemPedidoResponseDTO::from).toList());
	}
}
