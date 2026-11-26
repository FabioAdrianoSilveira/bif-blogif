package bif_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bif_backend.dto.ComentarioDTO;
import bif_backend.model.Comentario;
import bif_backend.model.Usuario;
import bif_backend.service.ComentarioService;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @PostMapping("/postagens/{postagemId}/comentarios")
    public ResponseEntity<ComentarioDTO> comentar(
            @PathVariable Integer postagemId,
            @Valid @RequestBody ComentarioDTO dto
    ) {
        Comentario entidade = dto.toEntity();
        Comentario criado = comentarioService.adicionarComentario(postagemId, entidade, entidade.getAutor());
        return ResponseEntity.status(HttpStatus.CREATED).body(ComentarioDTO.fromEntity(criado));
    }

    @PostMapping("/comentarios/{comentarioId}/respostas")
    public ResponseEntity<ComentarioDTO> responder(
            @PathVariable Integer comentarioId,
            @Valid @RequestBody ComentarioDTO dto
    ) {
        Comentario entidade = dto.toEntity();
        Comentario respondido = comentarioService.responderComentario(comentarioId, entidade, entidade.getAutor());
        return ResponseEntity.status(HttpStatus.CREATED).body(ComentarioDTO.fromEntity(respondido));
    }

    @PutMapping("/comentarios/{comentarioId}")
    public ResponseEntity<ComentarioDTO> editar(
            @PathVariable Integer comentarioId,
            @Valid @RequestBody ComentarioDTO dto
    ) {
        Comentario entidade = dto.toEntity();
        Comentario editado = comentarioService.editarComentario(comentarioId, dto.texto(), entidade.getAutor());
        return ResponseEntity.ok(ComentarioDTO.fromEntity(editado));
    }

    @DeleteMapping("/comentarios/{comentarioId}")
    public ResponseEntity<Void> remover(
            @PathVariable Integer comentarioId,
            @RequestParam Integer solicitanteId
    ) {
        Usuario solicitante = new Usuario();
        solicitante.setId(solicitanteId);
        comentarioService.removerComentario(comentarioId, solicitante);
        return ResponseEntity.noContent().build();
    }
}