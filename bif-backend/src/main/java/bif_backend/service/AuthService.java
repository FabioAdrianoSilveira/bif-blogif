package bif_backend.service;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bif_backend.dto.AuthDTO.AuthResponseDTO;
import bif_backend.dto.AuthDTO.LoginRequestDTO;
import bif_backend.exception.AcessoNegadoException;
import bif_backend.exception.NaoAutenticadoException;
import bif_backend.model.Usuario;
import bif_backend.repository.UsuarioRepository;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger logger = LogManager.getLogger(AuthService.class);

    private final UsuarioRepository usuarioRepository;
    private final Map<String, Integer> sessoesAtivas = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.email())
            .filter(u -> u.getSenha().equals(dto.senha()))
            .orElseThrow(() -> new NaoAutenticadoException("E-mail ou senha inválidos."));

        String token = UUID.randomUUID().toString();
        sessoesAtivas.put(token, usuario.getId());
        logger.info("Login realizado com sucesso para usuarioId={} (ehAdmin={})", usuario.getId(), usuario.getEhAdmin());

        return new AuthResponseDTO(token, "Bearer", UsuarioService.toResponseDTO(usuario));
    }

    public void logout(String authorizationHeader) {
        String token = extrairToken(authorizationHeader);
        if (token == null || sessoesAtivas.remove(token) == null) {
            throw new NaoAutenticadoException("Sessão inválida ou já encerrada.");
        }
        logger.info("Logout realizado com sucesso.");
    }

    @Transactional(readOnly = true)
    public Usuario obterUsuarioAutenticadoOpcional(String authorizationHeader) {
        String token = extrairToken(authorizationHeader);
        if (token == null) {
            return null;
        }
        Integer usuarioId = sessoesAtivas.get(token);
        if (usuarioId == null) {
            throw new NaoAutenticadoException("Token de sessão expirado ou inválido.");
        }
        return usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new NaoAutenticadoException("Usuário da sessão não encontrado."));
    }

    @Transactional(readOnly = true)
    public Usuario exigirUsuarioAutenticado(String authorizationHeader) {
        Usuario usuario = obterUsuarioAutenticadoOpcional(authorizationHeader);
        if (usuario == null) {
            throw new NaoAutenticadoException("Autenticação obrigatória para acessar este recurso.");
        }
        return usuario;
    }

    @Transactional(readOnly = true)
    public Usuario exigirAdministrador(String authorizationHeader) {
        Usuario usuario = exigirUsuarioAutenticado(authorizationHeader);
        if (!Boolean.TRUE.equals(usuario.getEhAdmin())) {
            throw new AcessoNegadoException("Acesso restrito a administradores.");
        }
        return usuario;
    }

    private String extrairToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7).trim();
        }
        return null;
    }
}