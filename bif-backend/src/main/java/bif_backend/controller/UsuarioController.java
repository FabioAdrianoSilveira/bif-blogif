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

import bif_backend.dto.UsuarioDTO.UsuarioRequestDTO;
import bif_backend.dto.UsuarioDTO.UsuarioResponseDTO;
import bif_backend.model.Usuario;
import bif_backend.service.AuthService;
import bif_backend.service.UsuarioService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Gerenciamento de contas e concessão de privilégios administrativos")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AuthService authService;

    @PostMapping
    @Operation(summary = "Cadastrar novo usuário")
    @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso")
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioResponseDTO criado = usuarioService.cadastrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criado.id())
            .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping("/me")
    @Operation(summary = "Obter dados do usuário autenticado")
    @ApiResponse(responseCode = "200", description = "Dados retornados com sucesso")
    public ResponseEntity<UsuarioResponseDTO> obterPerfilAtual(
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario usuario = authService.exigirUsuarioAutenticado(authHeader);
        return ResponseEntity.ok(UsuarioService.toResponseDTO(usuario));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cadastro de usuário")
    @ApiResponse(responseCode = "200", description = "Conta atualizada com sucesso")
    @ApiResponse(responseCode = "403", description = "Sem permissão para alterar esta conta")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
        @PathVariable Integer id,
        @Valid @RequestBody UsuarioRequestDTO dto,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        return ResponseEntity.ok(usuarioService.atualizar(id, dto, solicitante));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir conta de usuário")
    @ApiResponse(responseCode = "204", description = "Conta excluída com sucesso")
    @ApiResponse(responseCode = "403", description = "Sem permissão para excluir esta conta")
    public ResponseEntity<Void> excluir(
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario solicitante = authService.exigirUsuarioAutenticado(authHeader);
        usuarioService.excluir(id, solicitante);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/promover-admin")
    @Operation(summary = "Conceder privilégios de Administrador a outro usuário")
    @ApiResponse(responseCode = "200", description = "Usuário promovido a administrador")
    @ApiResponse(responseCode = "403", description = "Apenas administradores podem conceder privilégios")
    public ResponseEntity<UsuarioResponseDTO> promoverAdmin(
        @PathVariable Integer id,
        @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        Usuario admin = authService.exigirAdministrador(authHeader);
        return ResponseEntity.ok(usuarioService.promoverAdmin(id, admin));
    }
}