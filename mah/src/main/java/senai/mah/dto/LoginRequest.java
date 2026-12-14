package senai.mah.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(@Size(max = 80) String usuario, @NotBlank @Size(max = 72) String senha) {}
