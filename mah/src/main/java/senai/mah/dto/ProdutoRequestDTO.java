package senai.mah.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import senai.mah.entity.ArteProduto;
import java.math.BigDecimal;

public record ProdutoRequestDTO(
	@NotBlank @Size(max = 120) String nome,
	@NotBlank @Size(max = 1000) String descricao,
	@NotBlank @Size(max = 60) String prazo,
	@NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal preco,
	@NotBlank @Size(max = 5_000_000) String imagem,
	@NotBlank @Size(max = 160) String alt,
	@NotNull ArteProduto arte
) {}
