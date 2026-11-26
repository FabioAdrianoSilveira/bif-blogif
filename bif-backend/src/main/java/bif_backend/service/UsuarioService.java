package bif_backend.service;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bif_backend.dto.UsuarioDTO.UsuarioRequestDTO;
import bif_backend.dto.UsuarioDTO.UsuarioResponseDTO;
import bif_backend.exception.AcessoNegadoException;
import bif_backend.exception.ConflitoDeDadosException;
import bif_backend.exception.RecursoNaoEncontradoException;
import bif_backend.model.Usuario;
import bif_backend.repository.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final Logger logger = LogManager.getLogger(UsuarioService.class);

    private final UsuarioRepository usuarioRepository;

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ConflitoDeDadosException("Já existe um usuário cadastrado com o e-mail informado.");
        }

        Usuario novoUsuario = Usuario.builder()
            .email(dto.email())
            .senha(dto.senha())
            .nome(dto.nome())
            .imagemPerfil(dto.imagemPerfil())
            .ehAdmin(false)
            .build();

        Usuario salvo = usuarioRepository.save(novoUsuario);
        logger.info("Novo usuário cadastrado: id={}, email={}", salvo.getId(), salvo.getEmail());
        return toResponseDTO(salvo);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Integer id, UsuarioRequestDTO dto, Usuario solicitante) {
        validarPropriedadeOuAdmin(id, solicitante);

        Usuario usuario = buscarEntidadePorId(id);
        if (usuarioRepository.existsByEmailAndIdNot(dto.email(), id)) {
            throw new ConflitoDeDadosException("O e-mail informado já está em uso por outra conta.");
        }

        usuario.setEmail(dto.email());
        usuario.setSenha(dto.senha());
        usuario.setNome(dto.nome());
        usuario.setImagemPerfil(dto.imagemPerfil());

        Usuario atualizado = usuarioRepository.save(usuario);
        logger.info("Usuário id={} atualizado por solicitanteId={}", id, solicitante.getId());
        return toResponseDTO(atualizado);
    }

    @Transactional
    public void excluir(Integer id, Usuario solicitante) {
        validarPropriedadeOuAdmin(id, solicitante);
        Usuario usuario = buscarEntidadePorId(id);
        usuarioRepository.delete(usuario);
        logger.info("Usuário id={} excluído por solicitanteId={}", id, solicitante.getId());
    }

    @Transactional
    public UsuarioResponseDTO promoverAdmin(Integer id, Usuario adminSolicitante) {
        Usuario alvo = buscarEntidadePorId(id);
        alvo.setEhAdmin(true);
        Usuario atualizado = usuarioRepository.save(alvo);
        logger.info("Usuário id={} promovido a Administrador por adminId={}", id, adminSolicitante.getId());
        return toResponseDTO(atualizado);
    }

    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorId(Integer id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com ID: " + id));
    }

    private void validarPropriedadeOuAdmin(Integer alvoId, Usuario solicitante) {
        boolean ehProprio = solicitante.getId().equals(alvoId);
        boolean ehAdmin = Boolean.TRUE.equals(solicitante.getEhAdmin());
        if (!ehProprio && !ehAdmin) {
            throw new AcessoNegadoException("Você não tem permissão para alterar ou excluir esta conta.");
        }
    }

    public static UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getEmail(),
            usuario.getNome(),
            usuario.getImagemPerfil(),
            usuario.getEhAdmin()
        );
    }
}