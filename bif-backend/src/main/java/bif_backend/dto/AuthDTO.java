package bif_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class AuthDTO {
    private AuthDTO() {}

    public record LoginRequestDTO(
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        String senha
    ) {}

    public record AuthResponseDTO(
        String token,
        String tipo,
        UsuarioDTO.UsuarioResponseDTO usuario
    ) {}
}