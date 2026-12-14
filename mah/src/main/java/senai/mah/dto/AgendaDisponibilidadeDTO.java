package senai.mah.dto;

import java.time.LocalDate;

public record AgendaDisponibilidadeDTO(LocalDate data, boolean disponivel, boolean bloqueada,
	long contagemPedidos, int capacidadeMaxima, LocalDate prazoMinimo) {}
