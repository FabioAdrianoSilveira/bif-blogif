package bif_backend.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import bif_backend.model.Comentario;
import bif_backend.model.Usuario;

public record ComentarioDTO(
        Integer id,
        String texto,
        Integer autorId,
        List<ComentarioDTO> respostas
) {

    public static ComentarioDTO fromEntity(Comentario comentario) {
        if (comentario == null) {
            return null;
        }
        List<ComentarioDTO> respostasDto = comentario.getRespostas() != null
                ? comentario.getRespostas().stream().map(ComentarioDTO::fromEntity).toList()
                : Collections.emptyList();

        return new ComentarioDTO(
                comentario.getId(),
                comentario.getTexto(),
                comentario.getAutor() != null ? comentario.getAutor().getId() : null,
                respostasDto
        );
    }

    public Comentario toEntity() {
        Comentario comentario = new Comentario();
        comentario.setId(this.id);
        comentario.setTexto(this.texto);
        if (this.autorId != null) {
            Usuario autor = new Usuario();
            autor.setId(this.autorId);
            comentario.setAutor(autor);
        }
        if (this.respostas != null) {
            List<Comentario> listaRespostas = new ArrayList<>();
            for (ComentarioDTO respDto : this.respostas) {
                if (respDto != null) {
                    listaRespostas.add(respDto.toEntity());
                }
            }
            comentario.setRespostas(listaRespostas);
        }
        return comentario;
    }
}