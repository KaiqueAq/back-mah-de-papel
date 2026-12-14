package senai.mah.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos", uniqueConstraints = @UniqueConstraint(name = "uk_pedido_codigo", columnNames = "codigo"))
public class Pedido {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 15, unique = true)
	private String codigo;
	@Column(nullable = false, length = 150)
	private String cliente;
	@Column(nullable = false, length = 20)
	private String telefone;
	@Column(name = "telefone_normalizado", nullable = false, length = 13)
	private String telefoneNormalizado;
	@Column(nullable = false, length = 254)
	private String email;
	@Column(nullable = false, length = 200)
	private String tema;
	@Column(name = "nome_frase", nullable = false, length = 200)
	private String nomeFrase;
	@Column(nullable = false, length = 160)
	private String paleta;
	@Column(nullable = false, columnDefinition = "TEXT")
	private String observacoes;
	@Column(name = "link_referencia", nullable = false, length = 2048)
	private String linkReferencia;
	@Column(name = "nome_arquivo_referencia", length = 255)
	private String nomeArquivoReferencia;
	@Column(name = "arquivo_referencia", columnDefinition = "LONGTEXT")
	private String arquivoReferencia;
	@Column(name = "data_desejada", nullable = false)
	private LocalDate dataDesejada;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal valor;
	@Enumerated(EnumType.STRING) @Column(nullable = false, length = 32)
	private StatusPedido status;
	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;
	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ItemPedido> itens = new ArrayList<>();

	protected Pedido() {}
	public Pedido(String codigo, String cliente, String telefone, String telefoneNormalizado, String email, String tema,
		String nomeFrase, String paleta, String observacoes, String linkReferencia, String nomeArquivoReferencia, String arquivoReferencia, LocalDate dataDesejada,
		BigDecimal valor, StatusPedido status, Instant criadoEm) {
		this.codigo = codigo; this.cliente = cliente; this.telefone = telefone; this.telefoneNormalizado = telefoneNormalizado;
		this.email = email; this.tema = tema; this.nomeFrase = nomeFrase; this.paleta = paleta;
		this.observacoes = observacoes; this.linkReferencia = linkReferencia; this.nomeArquivoReferencia = nomeArquivoReferencia; this.arquivoReferencia = arquivoReferencia; this.dataDesejada = dataDesejada;
		this.valor = valor; this.status = status; this.criadoEm = criadoEm;
	}
	public void adicionarItem(ItemPedido item) { itens.add(item); item.setPedido(this); }
	public void atualizarStatus(StatusPedido status) { this.status = status; }
	public Long getId() { return id; }
	public String getCodigo() { return codigo; }
	public String getCliente() { return cliente; }
	public String getTelefone() { return telefone; }
	public String getTelefoneNormalizado() { return telefoneNormalizado; }
	public String getEmail() { return email; }
	public String getTema() { return tema; }
	public String getNomeFrase() { return nomeFrase; }
	public String getPaleta() { return paleta; }
	public String getObservacoes() { return observacoes; }
	public String getLinkReferencia() { return linkReferencia; }
	public String getNomeArquivoReferencia() { return nomeArquivoReferencia; }
	public String getArquivoReferencia() { return arquivoReferencia; }
	public LocalDate getDataDesejada() { return dataDesejada; }
	public BigDecimal getValor() { return valor; }
	public StatusPedido getStatus() { return status; }
	public Instant getCriadoEm() { return criadoEm; }
	public List<ItemPedido> getItens() { return itens; }
}
