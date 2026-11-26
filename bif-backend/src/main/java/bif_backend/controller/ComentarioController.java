package bif_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import bif_backend.dto.ComentarioDTO.ComentarioRequestDTO;
import bif_backend.dto.ComentarioDTO.ComentarioResponseDTO;
import bif_backend.model.Usuario;
import bif_backend.service.AuthService;
import bif_backend.service.ComentarioService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/postagens/{postagemId}/comentarios")
@RequiredArgsConstructor
@Tag(name = "Comentários", description = "Comentários e respostas aninhadas em postagens")
public class ComentarioController {

    private final ComentarioService comentarioService;
    private final AuthService authService;

    @PostMapping
    @Operation(summary = "Criar comentário ou responder a um comentário existente na postagem")
    @ApiResponse(responseCode = "201", description = "Comentário publicado com sucesso")
    public ResponseEntity<ComentarioResponseDTO> criar(
        @PathVariable Integer postagemId,
        @Valid @RequestBody ComentarioRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario autor = authService.exigirUsuarioAutenticado(authHeader);
        ComentarioResponseDTO criado = comentarioService.criar(postagemId, dto, autor);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criado.id())
            .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar comentário próprio")
    @ApiResponse(responseCode = "200", description = "Comentário atualizado com sucesso")
    public ResponseEntity<ComentarioResponseDTO> atualizar(
        @PathVariable Integer postagemId,
        @PathVariable Integer id,
        @Valid @RequestBody ComentarioRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        return ResponseEntity.ok(comentarioService.atualizar(postagemId, id, dto, solicitante));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover comentário")
    @ApiResponse(responseCode = "204", description = "Comentário removido com sucesso")
    public ResponseEntity<Void> excluir(
        @PathVariable Integer postagemId,
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        comentarioService.excluir(postagemId, id, solicitante);
        return ResponseEntity.noContent().build();
    }
}