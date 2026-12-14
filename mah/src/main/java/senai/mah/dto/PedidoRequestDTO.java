package senai.mah.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PedidoRequestDTO(
	@NotBlank @Size(max = 150) String cliente,
	@NotBlank @Pattern(regexp = "(?=(?:\\D*\\d){10,13}\\D*$)[0-9()+. \\-]{10,20}", message = "Informe um telefone válido") String telefone,
	@NotBlank @Email @Size(max = 254) String email,
	@NotBlank @Size(max = 200) String tema,
	@NotBlank @Size(max = 200) String nomeFrase,
	@NotBlank @Size(max = 160) String paleta,
	@Size(max = 5000) String observacoes,
	@Size(max = 2048) String linkReferencia,
	@NotNull LocalDate dataDesejada,
	@NotEmpty @Size(max = 100) List<@NotNull @Valid ItemPedidoRequestDTO> itens,
	@Size(max = 255) String nomeArquivoReferencia,
	@Size(max = 4_200_000) String arquivoReferencia
) {}
