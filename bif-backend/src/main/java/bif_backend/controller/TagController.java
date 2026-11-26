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

import bif_backend.dto.TagDTO.TagRequestDTO;
import bif_backend.dto.TagDTO.TagResponseDTO;
import bif_backend.service.AuthService;
import bif_backend.service.TagService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
@Tag(name = "Tags", description = "Classificação e organização temática das postagens")
public class TagController {

    private final TagService tagService;
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "Listar todas as tags cadastradas")
    @ApiResponse(responseCode = "200", description = "Lista de tags retornada com sucesso")
    public ResponseEntity<List<TagResponseDTO>> listar() {
        return ResponseEntity.ok(tagService.listarTodas());
    }

    @PostMapping
    @Operation(summary = "Cadastrar nova tag (Administrador)")
    @ApiResponse(responseCode = "201", description = "Tag criada com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
    public ResponseEntity<TagResponseDTO> criar(
        @Valid @RequestBody TagRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        authService.exigirAdministrador(authHeader);
        TagResponseDTO criada = tagService.criar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criada.id())
            .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tag existente (Administrador)")
    @ApiResponse(responseCode = "200", description = "Tag atualizada com sucesso")
    public ResponseEntity<TagResponseDTO> atualizar(
        @PathVariable Integer id,
        @Valid @RequestBody TagRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        authService.exigirAdministrador(authHeader);
        return ResponseEntity.ok(tagService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir tag (Administrador)")
    @ApiResponse(responseCode = "204", description = "Tag excluída com sucesso")
    public ResponseEntity<Void> excluir(
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        authService.exigirAdministrador(authHeader);
        tagService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}