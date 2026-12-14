package senai.mah.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum StatusPedido {
	NOVO("Novo"),
	AGUARDANDO_PAGAMENTO("Aguardando Pagamento"),
	EM_PRODUCAO("Em Produção"),
	AGUARDANDO_APROVACAO("Aguardando Aprovação"),
	FINALIZADO("Finalizado");

	private final String rotulo;
	StatusPedido(String rotulo) { this.rotulo = rotulo; }
	@JsonValue public String getRotulo() { return rotulo; }
	@JsonCreator public static StatusPedido fromJson(String valor) {
		if (valor == null) return null;
		for (StatusPedido status : values()) {
			if (status.rotulo.equalsIgnoreCase(valor) || status.name().equalsIgnoreCase(valor.replace(' ', '_'))) return status;
		}
		throw new IllegalArgumentException("Status de pedido inválido");
	}
}
