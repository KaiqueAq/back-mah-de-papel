package senai.mah.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "agenda_dias")
public class AgendaDia {
	@Id @Column(name = "data_agenda", nullable = false)
	private LocalDate data;
	@Column(nullable = false)
	private boolean bloqueada;

	protected AgendaDia() {}
	public AgendaDia(LocalDate data, boolean bloqueada) { this.data = data; this.bloqueada = bloqueada; }
	public void definirBloqueio(boolean bloqueada) { this.bloqueada = bloqueada; }
	public LocalDate getData() { return data; }
	public boolean isBloqueada() { return bloqueada; }
}
