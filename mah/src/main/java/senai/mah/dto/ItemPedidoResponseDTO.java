package senai.mah.dto;

import senai.mah.entity.ItemPedido;
import java.math.BigDecimal;

public record ItemPedidoResponseDTO(Long produtoId, String nome, Integer quantidade, BigDecimal preco, String prazo) {
	public static ItemPedidoResponseDTO from(ItemPedido item) {
		return new ItemPedidoResponseDTO(item.getProdutoId(), item.getNome(), item.getQuantidade(), item.getPreco(), item.getPrazo());
	}
}
