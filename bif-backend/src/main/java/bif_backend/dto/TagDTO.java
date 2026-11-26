package bif_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class TagDTO {
    private TagDTO() {}

    public record TagRequestDTO(
        @NotBlank(message = "O nome da tag é obrigatório")
        @Size(min = 2, max = 60, message = "O nome da tag deve ter entre 2 e 60 caracteres")
        String nome
    ) {}

    public record TagResponseDTO(
        Integer id,
        String nome
    ) {}
}