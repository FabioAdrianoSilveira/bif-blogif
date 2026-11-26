package bif_backend.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import bif_backend.model.Comentario;
import bif_backend.model.Postagem;
import bif_backend.model.Tag;
import bif_backend.model.Usuario;

public record PostagemDTO(
        Integer id,
        String capaUrl,
        String titulo,
        String conteudo,
        LocalDate dataDePublicacao,
        Boolean publico,
        Integer autorId,
        List<TagDTO> tags,
        List<ComentarioDTO> comentarios
) {

    public static PostagemDTO fromEntity(Postagem postagem) {
        if (postagem == null) {
            return null;
        }
        List<TagDTO> tagsDto = postagem.getTags() != null
                ? postagem.getTags().stream().map(TagDTO::fromEntity).toList()
                : Collections.emptyList();
        List<ComentarioDTO> comentariosDto = postagem.getComentarios() != null
                ? postagem.getComentarios().stream().map(ComentarioDTO::fromEntity).toList()
                : Collections.emptyList();

        return new PostagemDTO(
                postagem.getId(),
                postagem.getCapaUrl(),
                postagem.getTitulo(),
                postagem.getConteudo(),
                postagem.getDataDePublicacao(),
                postagem.getPublico(),
                postagem.getAutor() != null ? postagem.getAutor().getId() : null,
                tagsDto,
                comentariosDto
        );
    }

    public Postagem toEntity() {
        Postagem postagem = new Postagem();
        postagem.setId(this.id);
        postagem.setCapaUrl(this.capaUrl);
        postagem.setTitulo(this.titulo);
        postagem.setConteudo(this.conteudo);
        postagem.setDataDePublicacao(this.dataDePublicacao);
        postagem.setPublico(this.publico);
        if (this.autorId != null) {
            Usuario autor = new Usuario();
            autor.setId(this.autorId);
            postagem.setAutor(autor);
        }
        if (this.tags != null) {
            List<Tag> listaTags = new ArrayList<>();
            for (TagDTO tagDto : this.tags) {
                if (tagDto != null) {
                    listaTags.add(tagDto.toEntity());
                }
            }
            postagem.setTags(listaTags);
        }
        if (this.comentarios != null) {
            List<Comentario> listaComentarios = new ArrayList<>();
            for (ComentarioDTO comDto : this.comentarios) {
                if (comDto != null) {
                    listaComentarios.add(comDto.toEntity());
                }
            }
            postagem.setComentarios(listaComentarios);
        }
        return postagem;
    }
}