package bif_backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bif_backend.model.Chamado;
import bif_backend.model.ChamadoRepository;
import bif_backend.model.Usuario;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioService usuarioService;

    public ChamadoService(ChamadoRepository chamadoRepository, UsuarioService usuarioService) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Chamado abrirChamado(Chamado chamado, Usuario remetente) {
        Integer remetenteId = remetente != null ? remetente.getId() : null;
        if (remetenteId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Remetente é obrigatório");
        }
        if (chamado == null || chamado.getTitulo() == null || chamado.getTitulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Título do chamado é obrigatório");
        }
        if (chamado.getConteudo() == null || chamado.getConteudo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conteúdo do chamado é obrigatório");
        }
        if (chamado.getAssunto() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assunto do chamado é obrigatório");
        }

        Usuario remetenteGerenciado = usuarioService.buscarPorId(remetenteId);

        chamado.setId(null);
        chamado.setTitulo(chamado.getTitulo().trim());
        chamado.setConteudo(chamado.getConteudo().trim());
        chamado.setRemetente(remetenteGerenciado);
        chamado.setDataDeCriacao(LocalDate.now());
        chamado.setAtendido(false);
        chamado.setRespostaAdministrador(null);

        return chamadoRepository.save(chamado);
    }

    public List<Chamado> listarMeusChamados(Usuario remetente) {
        Integer remetenteId = remetente != null ? remetente.getId() : null;
        if (remetenteId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID do remetente é obrigatório");
        }

        usuarioService.buscarPorId(remetenteId);
        return chamadoRepository.findByRemetenteIdOrderByDataDeCriacaoDesc(remetenteId);
    }

    public List<Chamado> listarTodosChamados(Usuario administrador) {
        Integer adminId = administrador != null ? administrador.getId() : null;
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador é obrigatório");
        }

        usuarioService.validarAdministrador(adminId);
        return chamadoRepository.findAllByOrderByDataDeCriacaoDesc();
    }

    @Transactional
    public Chamado responderChamado(Integer chamadoId, String respostaAdministrador, Usuario administrador) {
        Integer adminId = administrador != null ? administrador.getId() : null;
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador é obrigatório");
        }

        usuarioService.validarAdministrador(adminId);

        if (respostaAdministrador == null || respostaAdministrador.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A resposta do administrador não pode ser vazia");
        }

        Chamado chamado = chamadoRepository.findById(chamadoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Chamado não encontrado: " + chamadoId));

        chamado.setRespostaAdministrador(respostaAdministrador.trim());
        chamado.setAtendido(true);

        return chamadoRepository.save(chamado);
    }
}