package senai.mah.dto;

import jakarta.validation.constraints.NotNull;
import senai.mah.entity.StatusPedido;

public record StatusPedidoRequestDTO(@NotNull StatusPedido status) {}
