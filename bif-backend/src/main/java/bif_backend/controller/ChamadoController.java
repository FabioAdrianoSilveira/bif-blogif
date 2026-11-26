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

import bif_backend.dto.ChamadoDTO.ChamadoRequestDTO;
import bif_backend.dto.ChamadoDTO.ChamadoResponseDTO;
import bif_backend.dto.ChamadoDTO.ChamadoRespostaRequestDTO;
import bif_backend.model.Assunto;
import bif_backend.model.Usuario;
import bif_backend.service.AuthService;
import bif_backend.service.ChamadoService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/chamados")
@RequiredArgsConstructor
@Tag(name = "Chamados", description = "Suporte, denúncias e atendimento administrativo")
public class ChamadoController {

    private final ChamadoService chamadoService;
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "Listar chamados (próprios para Usuário Logado; todos para Administrador)")
    @ApiResponse(responseCode = "200", description = "Página de chamados retornada com sucesso")
    public ResponseEntity<Page<ChamadoResponseDTO>> listar(
        @RequestParam(required = false) Boolean atendido,
        @RequestParam(required = false) Assunto assunto,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        return ResponseEntity.ok(chamadoService.listarChamados(atendido, assunto, page, size, solicitante));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar detalhes de um chamado")
    @ApiResponse(responseCode = "200", description = "Chamado encontrado")
    public ResponseEntity<ChamadoResponseDTO> buscarPorId(
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        return ResponseEntity.ok(chamadoService.buscarPorId(id, solicitante));
    }

    @PostMapping
    @Operation(summary = "Abrir novo chamado de suporte")
    @ApiResponse(responseCode = "201", description = "Chamado aberto com sucesso")
    public ResponseEntity<ChamadoResponseDTO> abrir(
        @Valid @RequestBody ChamadoRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario remetente = authService.exigirUsuarioAutenticado(authHeader);
        ChamadoResponseDTO criado = chamadoService.abrirChamado(dto, remetente);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criado.id())
            .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PostMapping("/{id}/responder")
    @Operation(summary = "Registrar resposta do administrador e marcar chamado como atendido")
    @ApiResponse(responseCode = "200", description = "Chamado respondido com sucesso")
    @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
    public ResponseEntity<ChamadoResponseDTO> responder(
        @PathVariable Integer id,
        @Valid @RequestBody ChamadoRespostaRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario admin = authService.exigirAdministrador(authHeader);
        return ResponseEntity.ok(chamadoService.responderChamado(id, dto, admin));
    }
}