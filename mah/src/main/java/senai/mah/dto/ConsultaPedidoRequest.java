package senai.mah.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ConsultaPedidoRequest(
	@NotBlank @Pattern(regexp = "(?=(?:\\D*\\d){10,13}\\D*$)[0-9()+. \\-]{10,20}", message = "Informe um telefone válido") String telefone
) {}
