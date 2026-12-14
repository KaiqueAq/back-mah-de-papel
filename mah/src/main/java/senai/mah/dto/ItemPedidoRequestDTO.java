package senai.mah.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ItemPedidoRequestDTO(@NotNull @Positive Long produtoId, @NotNull @Min(1) @Max(999) Integer quantidade) {}
