package senai.mah.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

@Entity
@Table(name = "produtos", uniqueConstraints = @UniqueConstraint(name = "uk_produto_nome_normalizado", columnNames = "nome_normalizado"))
public class Produto {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 120)
	private String nome;
	@Column(name = "nome_normalizado", nullable = false, length = 120, unique = true)
	private String nomeNormalizado;
	@Column(nullable = false, length = 1000)
	private String descricao;
	@Column(nullable = false, length = 60)
	private String prazo;
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal preco;
	@Column(nullable = false, columnDefinition = "LONGTEXT")
	private String imagem;
	@Column(nullable = false, length = 160)
	private String alt;
	@Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
	private ArteProduto arte;

	protected Produto() {}
	public Produto(String nome, String descricao, String prazo, BigDecimal preco, String imagem, String alt, ArteProduto arte) {
		atualizar(nome, descricao, prazo, preco, imagem, alt, arte);
	}
	public void atualizar(String nome, String descricao, String prazo, BigDecimal preco, String imagem, String alt, ArteProduto arte) {
		this.nome = nome.trim();
		this.nomeNormalizado = normalizarNome(nome);
		this.descricao = descricao.trim(); this.prazo = prazo.trim(); this.preco = preco;
		this.imagem = imagem; this.alt = alt.trim(); this.arte = arte;
	}
	public static String normalizarNome(String nome) {
		return Normalizer.normalize(nome.trim(), Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
	}
	public Long getId() { return id; }
	public String getNome() { return nome; }
	public String getDescricao() { return descricao; }
	public String getPrazo() { return prazo; }
	public BigDecimal getPreco() { return preco; }
	public String getImagem() { return imagem; }
	public String getAlt() { return alt; }
	public ArteProduto getArte() { return arte; }
}
