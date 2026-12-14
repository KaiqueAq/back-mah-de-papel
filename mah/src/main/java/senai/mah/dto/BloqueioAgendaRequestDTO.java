package senai.mah.dto;

import jakarta.validation.constraints.NotNull;

public record BloqueioAgendaRequestDTO(@NotNull Boolean bloqueada) {}
