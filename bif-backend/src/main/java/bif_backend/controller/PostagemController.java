package bif_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import bif_backend.dto.PostagemDTO.PostagemDetalheResponseDTO;
import bif_backend.dto.PostagemDTO.PostagemRequestDTO;
import bif_backend.dto.PostagemDTO.PostagemResumoResponseDTO;
import bif_backend.model.Usuario;
import bif_backend.service.AuthService;
import bif_backend.service.PostagemService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/postagens")
@RequiredArgsConstructor
@Tag(name = "Postagens", description = "Publicação, busca filtrada e leitura de artigos do BlogIF")
public class PostagemController {

    private final PostagemService postagemService;
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "Buscar postagens com filtros de título, tag, ordenação e regras de visibilidade")
    @ApiResponse(responseCode = "200", description = "Página de postagens retornada com sucesso")
    public ResponseEntity<Page<PostagemResumoResponseDTO>> buscar(
        @RequestParam(required = false) String titulo,
        @RequestParam(required = false) String tag,
        @RequestParam(defaultValue = "-dataDePublicacao") String sort,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.obterUsuarioAutenticadoOpcional(authHeader);
        return ResponseEntity.ok(postagemService.buscarPostagens(titulo, tag, sort, page, size, solicitante));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Acessar conteúdo completo e comentários de uma postagem")
    @ApiResponse(responseCode = "200", description = "Postagem retornada com sucesso")
    @ApiResponse(responseCode = "404", description = "Postagem não encontrada ou indisponível para o perfil")
    public ResponseEntity<PostagemDetalheResponseDTO> acessar(
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.obterUsuarioAutenticadoOpcional(authHeader);
        return ResponseEntity.ok(postagemService.acessarPostagem(id, solicitante));
    }

    @PostMapping
    @Operation(summary = "Criar nova postagem")
    @ApiResponse(responseCode = "201", description = "Postagem criada com sucesso")
    public ResponseEntity<PostagemDetalheResponseDTO> criar(
        @Valid @RequestBody PostagemRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario autor = authService.exigirUsuarioAutenticado(authHeader);
        PostagemDetalheResponseDTO criada = postagemService.criar(dto, autor);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criada.id())
            .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar postagem existente")
    @ApiResponse(responseCode = "200", description = "Postagem atualizada com sucesso")
    @ApiResponse(responseCode = "403", description = "Sem permissão para editar esta postagem")
    public ResponseEntity<PostagemDetalheResponseDTO> atualizar(
        @PathVariable Integer id,
        @Valid @RequestBody PostagemRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        return ResponseEntity.ok(postagemService.atualizar(id, dto, solicitante));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir postagem")
    @ApiResponse(responseCode = "204", description = "Postagem excluída com sucesso")
    @ApiResponse(responseCode = "403", description = "Sem permissão para excluir esta postagem")
    public ResponseEntity<Void> excluir(
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        postagemService.excluir(id, solicitante);
        return ResponseEntity.noContent().build();
    }
}