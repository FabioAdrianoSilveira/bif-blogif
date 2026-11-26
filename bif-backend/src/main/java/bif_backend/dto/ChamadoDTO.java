package bif_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import bif_backend.model.Assunto;

public final class ChamadoDTO {
    private ChamadoDTO() {}

    public record ChamadoRequestDTO(
        @NotBlank(message = "O título do chamado é obrigatório")
        @Size(min = 4, max = 160, message = "O título deve ter entre 4 e 160 caracteres")
        String titulo,

        @NotBlank(message = "A descrição do chamado é obrigatória")
        String conteudo,

        @NotNull(message = "O assunto é obrigatório")
        Assunto assunto
    ) {}

    public record ChamadoRespostaRequestDTO(
        @NotBlank(message = "A resposta do administrador é obrigatória")
        String respostaAdministrador
    ) {}

    public record ChamadoResponseDTO(
        Integer id,
        String titulo,
        String conteudo,
        LocalDate dataDeCriacao,
        Boolean atendido,
        String respostaAdministrador,
        Assunto assunto,
        UsuarioDTO.UsuarioResponseDTO remetente
    ) {}
}