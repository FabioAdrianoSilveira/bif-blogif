package bif_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bif_backend.dto.LoginDTO;
import bif_backend.dto.UsuarioDTO;
import bif_backend.model.Usuario;
import bif_backend.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody UsuarioDTO dto) {
        Usuario salvo = usuarioService.cadastrarUsuario(dto.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioDTO.fromEntity(salvo));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody UsuarioDTO dto
    ) {
        Usuario atualizado = usuarioService.atualizarConta(id, dto.toEntity());
        return ResponseEntity.ok(UsuarioDTO.fromEntity(atualizado));
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        usuarioService.excluirConta(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioDTO> buscarPerfil(@PathVariable Integer id) {
        Usuario encontrado = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(UsuarioDTO.fromEntity(encontrado));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<UsuarioDTO> login(
            @RequestBody LoginDTO credenciais,
            HttpSession session
    ) {
        Usuario autenticado = usuarioService.autenticar(credenciais.email(), credenciais.senha());
        session.setAttribute("USUARIO_LOGADO_ID", autenticado.getId());
        return ResponseEntity.ok(UsuarioDTO.fromEntity(autenticado));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        usuarioService.logout(session);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/usuarios/{id}/administrador")
    public ResponseEntity<UsuarioDTO> concederAdministrador(
            @PathVariable Integer id,
            @RequestParam Integer adminId
    ) {
        Usuario promovido = usuarioService.concederPrivilegiosAdministrador(adminId, id);
        return ResponseEntity.ok(UsuarioDTO.fromEntity(promovido));
    }
}