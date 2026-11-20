package bif_backend.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bif_backend.usuario.dto.UsuarioDTO;
import bif_backend.usuario.model.Usuario;
import bif_backend.usuario.repository.UsuarioRepository;
import bif_backend.usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;

@Tag (name = "bif-backend", description = "API para gerenciar operações relacionadas a usuários no sistema BlogIF")
@Log4j2
@RequestMapping (path= "/bif-backend//usuario")

@RestController
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;

    @Autowired 
    private UsuarioRepository usuarioRepository;
    
    // Exemplo de endpoint para cadastro de usuário, todos os endpoints terão esse formato
    @Operation(summary = "Cadastra um novo usuário no sistema", description = "Retorna o objeto criado")
    @PostMapping(path = "/usuarios")
    public ResponseEntity<UsuarioDTO> create(@RequestBody @Valid UsuarioDTO usuarioDTO) {
        log.info("create(" + usuarioDTO + ")");
        
        try {
            Usuario usuario = (Usuario) usuarioService.save(new Usuario(usuarioDTO.id(), usuarioDTO.email(), usuarioDTO.senha(), usuarioDTO.nome(), usuarioDTO.imagemPerfil(), usuarioDTO.ehAdmin()));

            return new ResponseEntity<>(UsuarioDTO.from(usuario), HttpStatus.CREATED);
            } catch (Exception e) {
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
    }
}
