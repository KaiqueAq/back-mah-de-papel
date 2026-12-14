package senai.mah.dto;

import senai.mah.entity.ArteProduto;
import senai.mah.entity.Produto;
import java.math.BigDecimal;

public record ProdutoResponseDTO(Long id, String nome, String descricao, String prazo, BigDecimal preco,
	String imagem, String alt, ArteProduto arte) {
	public static ProdutoResponseDTO from(Produto produto) {
		return new ProdutoResponseDTO(produto.getId(), produto.getNome(), produto.getDescricao(), produto.getPrazo(),
			produto.getPreco(), produto.getImagem(), produto.getAlt(), produto.getArte());
	}
}
