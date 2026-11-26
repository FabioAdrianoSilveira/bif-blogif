package bif_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public final class PostagemDTO {
    private PostagemDTO() {}

    public record PostagemRequestDTO(
        String capaUrl,

        @NotBlank(message = "O título é obrigatório")
        @Size(min = 3, max = 200, message = "O título deve ter entre 3 e 200 caracteres")
        String titulo,

        @NotBlank(message = "O conteúdo é obrigatório")
        String conteudo,

        @NotNull(message = "A visibilidade (publico) é obrigatória")
        Boolean publico,

        List<Integer> tagIds
    ) {}

    public record PostagemResumoResponseDTO(
        Integer id,
        String capaUrl,
        String titulo,
        LocalDate dataDePublicacao,
        Boolean publico,
        UsuarioDTO.UsuarioResponseDTO autor,
        List<TagDTO.TagResponseDTO> tags
    ) {}

    public record PostagemDetalheResponseDTO(
        Integer id,
        String capaUrl,
        String titulo,
        String conteudo,
        LocalDate dataDePublicacao,
        Boolean publico,
        UsuarioDTO.UsuarioResponseDTO autor,
        List<TagDTO.TagResponseDTO> tags,
        List<ComentarioDTO.ComentarioResponseDTO> comentarios
    ) {}
}