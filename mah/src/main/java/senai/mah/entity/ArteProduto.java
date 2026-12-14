package senai.mah.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ArteProduto {
	CADERNO("caderno"), PLANNER("planner"), MEMORIAS("memorias"), CANECA("caneca"), CARTOES("cartoes");

	private final String valor;
	ArteProduto(String valor) { this.valor = valor; }
	@JsonValue public String getValor() { return valor; }
	@JsonCreator public static ArteProduto fromJson(String valor) {
		if (valor == null) return null;
		for (ArteProduto arte : values()) if (arte.valor.equalsIgnoreCase(valor)) return arte;
		throw new IllegalArgumentException("Arte de produto inválida");
	}
}
