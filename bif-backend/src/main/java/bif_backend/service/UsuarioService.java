package bif_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bif_backend.model.ChamadoRepository;
import bif_backend.model.Usuario;
import bif_backend.model.UsuarioRepository;
import jakarta.servlet.http.HttpSession;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ChamadoRepository chamadoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, ChamadoRepository chamadoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.chamadoRepository = chamadoRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public Usuario cadastrarUsuario(Usuario usuario) {
        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail é obrigatório");
        }
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha é obrigatória");
        }
        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }
        if (usuarioRepository.existsByEmail(usuario.getEmail().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já está em uso");
        }

        usuario.setId(null);
        usuario.setEmail(usuario.getEmail().trim());
        usuario.setNome(usuario.getNome().trim());
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        usuario.setAdministrador(false);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizarConta(Integer id, Usuario dadosAtualizados) {
        Usuario existente = buscarPorId(id);

        if (dadosAtualizados.getNome() != null) {
            if (dadosAtualizados.getNome().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome não pode estar em branco");
            }
            existente.setNome(dadosAtualizados.getNome().trim());
        }

        if (dadosAtualizados.getEmail() != null) {
            String novoEmail = dadosAtualizados.getEmail().trim();
            if (novoEmail.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail não pode estar em branco");
            }
            if (!novoEmail.equalsIgnoreCase(existente.getEmail())
                    && usuarioRepository.existsByEmail(novoEmail)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já está em uso");
            }
            existente.setEmail(novoEmail);
        }

        if (dadosAtualizados.getSenha() != null) {
            if (dadosAtualizados.getSenha().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha não pode estar em branco");
            }
            existente.setSenha(passwordEncoder.encode(dadosAtualizados.getSenha()));
        }

        return usuarioRepository.save(existente);
    }

    @Transactional
    public void excluirConta(Integer id) {
        Usuario existente = buscarPorId(id);

        if (chamadoRepository.existsByRemetenteId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível excluir a conta pois existem chamados vinculados a este usuário"
            );
        }

        usuarioRepository.delete(existente);
    }

    public Usuario autenticar(String email, String senha) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail é obrigatório");
        }
        Usuario usuario = usuarioRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (senha == null || !passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }
        return usuario;
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    @Transactional
    public Usuario concederPrivilegiosAdministrador(Integer adminId, Integer targetId) {
        validarAdministrador(adminId);
        Usuario alvo = buscarPorId(targetId);
        alvo.setAdministrador(true);
        return usuarioRepository.save(alvo);
    }

    public Usuario buscarPorId(Integer id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID do usuário é obrigatório");
        }
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado: " + id));
    }

    public void validarAdministrador(Integer adminId) {
        Usuario admin = buscarPorId(adminId);
        if (!Boolean.TRUE.equals(admin.getAdministrador())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Ação permitida apenas para administradores");
        }
    }
}