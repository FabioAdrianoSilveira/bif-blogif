package bif_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bif_backend.model.Comentario;
import bif_backend.model.ComentarioRepository;
import bif_backend.model.Postagem;
import bif_backend.model.PostagemRepository;
import bif_backend.model.Usuario;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final PostagemRepository postagemRepository;
    private final UsuarioService usuarioService;

    public ComentarioService(
            ComentarioRepository comentarioRepository,
            PostagemRepository postagemRepository,
            UsuarioService usuarioService
    ) {
        this.comentarioRepository = comentarioRepository;
        this.postagemRepository = postagemRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Comentario adicionarComentario(Integer postagemId, Comentario comentario, Usuario autor) {
        Integer autorId = autor != null ? autor.getId() : null;
        if (autorId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor do comentário é obrigatório");
        }
        if (comentario == null || comentario.getTexto() == null || comentario.getTexto().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto do comentário é obrigatório");
        }

        Usuario autorGerenciado = usuarioService.buscarPorId(autorId);
        Postagem postagem = postagemRepository.findById(postagemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Postagem não encontrada: " + postagemId));

        comentario.setId(null);
        comentario.setTexto(comentario.getTexto().trim());
        comentario.setAutor(autorGerenciado);
        comentario.getRespostas().clear();

        Comentario salvo = comentarioRepository.save(comentario);
        postagem.adicionarComentario(salvo);
        postagemRepository.save(postagem);

        return salvo;
    }

    @Transactional
    public Comentario responderComentario(Integer comentarioPaiId, Comentario resposta, Usuario autor) {
        Integer autorId = autor != null ? autor.getId() : null;
        if (autorId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor da resposta é obrigatório");
        }
        if (resposta == null || resposta.getTexto() == null || resposta.getTexto().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto da resposta é obrigatório");
        }

        Usuario autorGerenciado = usuarioService.buscarPorId(autorId);
        Comentario comentarioPai = buscarPorId(comentarioPaiId);

        resposta.setId(null);
        resposta.setTexto(resposta.getTexto().trim());
        resposta.setAutor(autorGerenciado);
        resposta.getRespostas().clear();

        Comentario respostaSalva = comentarioRepository.save(resposta);
        comentarioPai.adicionarResposta(respostaSalva);
        comentarioRepository.save(comentarioPai);

        return respostaSalva;
    }

    @Transactional
    public Comentario editarComentario(Integer comentarioId, String novoTexto, Usuario solicitante) {
        Integer solicitanteId = solicitante != null ? solicitante.getId() : null;
        if (solicitanteId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário solicitante é obrigatório");
        }
        if (novoTexto == null || novoTexto.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto do comentário não pode ser vazio");
        }

        Usuario usuarioSolicitante = usuarioService.buscarPorId(solicitanteId);
        Comentario comentario = buscarPorId(comentarioId);

        boolean ehAutor = comentario.getAutor() != null
                && comentario.getAutor().getId().equals(usuarioSolicitante.getId());

        if (!ehAutor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Apenas o autor pode editar este comentário");
        }

        comentario.setTexto(novoTexto.trim());
        return comentarioRepository.save(comentario);
    }

    @Transactional
    public void removerComentario(Integer comentarioId, Usuario solicitante) {
        Integer solicitanteId = solicitante != null ? solicitante.getId() : null;
        if (solicitanteId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário solicitante é obrigatório");
        }

        Usuario usuarioSolicitante = usuarioService.buscarPorId(solicitanteId);
        Comentario alvo = buscarPorId(comentarioId);

        boolean ehAutor = alvo.getAutor() != null
                && alvo.getAutor().getId().equals(usuarioSolicitante.getId());
        boolean ehAdmin = Boolean.TRUE.equals(usuarioSolicitante.getAdministrador());

        if (!ehAutor && !ehAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Apenas o autor ou administrador pode remover este comentário");
        }

        for (Postagem p : postagemRepository.findAll()) {
            if (p.getComentarios().removeIf(c -> c.getId().equals(comentarioId))) {
                postagemRepository.save(p);
            }
        }
        for (Comentario pai : comentarioRepository.findAll()) {
            if (pai.getRespostas().removeIf(r -> r.getId().equals(comentarioId))) {
                comentarioRepository.save(pai);
            }
        }

        if (comentarioRepository.existsById(comentarioId)) {
            comentarioRepository.delete(alvo);
        }
    }

    public Comentario buscarPorId(Integer id) {
        return comentarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Comentário não encontrado: " + id));
    }
}