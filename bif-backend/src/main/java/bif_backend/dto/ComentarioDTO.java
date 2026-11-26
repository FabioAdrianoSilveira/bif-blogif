package bif_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ComentarioDTO {
    private ComentarioDTO() {}

    public record ComentarioRequestDTO(
        @NotBlank(message = "O texto do comentário é obrigatório")
        @Size(max = 2000, message = "O comentário deve ter no máximo 2000 caracteres")
        String texto,

        Integer comentarioPaiId
    ) {}

    public record ComentarioResponseDTO(
        Integer id,
        String texto,
        UsuarioDTO.UsuarioResponseDTO autor,
        List<ComentarioResponseDTO> respostas
    ) {}
}