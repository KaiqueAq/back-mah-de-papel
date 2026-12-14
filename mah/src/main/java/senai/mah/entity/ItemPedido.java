package senai.mah.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_pedido")
public class ItemPedido {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "produto_id", nullable = false)
	private Long produtoId;
	@Column(nullable = false, length = 120)
	private String nome;
	@Column(nullable = false)
	private Integer quantidade;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal preco;
	@Column(nullable = false, length = 60)
	private String prazo;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "pedido_id", nullable = false)
	private Pedido pedido;

	protected ItemPedido() {}
	public ItemPedido(Long produtoId, String nome, Integer quantidade, BigDecimal preco, String prazo) {
		this.produtoId = produtoId; this.nome = nome; this.quantidade = quantidade; this.preco = preco; this.prazo = prazo;
	}
	void setPedido(Pedido pedido) { this.pedido = pedido; }
	public Long getId() { return id; }
	public Long getProdutoId() { return produtoId; }
	public String getNome() { return nome; }
	public Integer getQuantidade() { return quantidade; }
	public BigDecimal getPreco() { return preco; }
	public String getPrazo() { return prazo; }
}
