package bif_backend.service;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bif_backend.dto.ComentarioDTO.ComentarioRequestDTO;
import bif_backend.dto.ComentarioDTO.ComentarioResponseDTO;
import bif_backend.exception.AcessoNegadoException;
import bif_backend.exception.RecursoNaoEncontradoException;
import bif_backend.exception.RegraDeNegocioException;
import bif_backend.model.Comentario;
import bif_backend.model.Postagem;
import bif_backend.model.Usuario;
import bif_backend.repository.ComentarioRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComentarioService {

    private static final Logger logger = LogManager.getLogger(ComentarioService.class);

    private final ComentarioRepository comentarioRepository;
    private final PostagemService postagemService;

    @Transactional
    public ComentarioResponseDTO criar(Integer postagemId, ComentarioRequestDTO dto, Usuario autor) {
        Postagem postagem = postagemService.buscarEntidadeVisivel(postagemId, autor);

        Comentario comentarioPai = null;
        if (dto.comentarioPaiId() != null) {
            comentarioPai = buscarEntidadePorId(dto.comentarioPaiId());
            if (!comentarioPai.getPostagem().getId().equals(postagem.getId())) {
                throw new RegraDeNegocioException("O comentário respondido não pertence a esta postagem.");
            }
        }

        Comentario novo = Comentario.builder()
            .texto(dto.texto())
            .autor(autor)
            .postagem(postagem)
            .comentarioPai(comentarioPai)
            .build();

        Comentario salvo = comentarioRepository.save(novo);
        logger.info("Comentário id={} criado na postagemId={} por autorId={}", salvo.getId(), postagemId, autor.getId());
        return toResponseDTO(salvo);
    }

    @Transactional
    public ComentarioResponseDTO atualizar(Integer postagemId, Integer comentarioId, ComentarioRequestDTO dto, Usuario solicitante) {
        Comentario comentario = buscarComentarioDaPostagem(postagemId, comentarioId);
        validarPropriedadeOuAdmin(comentario, solicitante);

        comentario.setTexto(dto.texto());
        Comentario atualizado = comentarioRepository.save(comentario);
        logger.info("Comentário id={} editado por solicitanteId={}", comentarioId, solicitante.getId());
        return toResponseDTO(atualizado);
    }

    @Transactional
    public void excluir(Integer postagemId, Integer comentarioId, Usuario solicitante) {
        Comentario comentario = buscarComentarioDaPostagem(postagemId, comentarioId);
        validarPropriedadeOuAdmin(comentario, solicitante);

        comentarioRepository.delete(comentario);
        logger.info("Comentário id={} excluído por solicitanteId={}", comentarioId, solicitante.getId());
    }

    private Comentario buscarComentarioDaPostagem(Integer postagemId, Integer comentarioId) {
        Comentario comentario = buscarEntidadePorId(comentarioId);
        if (!comentario.getPostagem().getId().equals(postagemId)) {
            throw new RecursoNaoEncontradoException("Comentário não encontrado nesta postagem.");
        }
        return comentario;
    }

    private Comentario buscarEntidadePorId(Integer id) {
        return comentarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Comentário não encontrado com ID: " + id));
    }

    private void validarPropriedadeOuAdmin(Comentario comentario, Usuario solicitante) {
        boolean ehAdmin = Boolean.TRUE.equals(solicitante.getEhAdmin());
        boolean ehAutor = comentario.getAutor().getId().equals(solicitante.getId());
        if (!ehAdmin && !ehAutor) {
            throw new AcessoNegadoException("Apenas o autor do comentário ou um administrador pode modificá-lo.");
        }
    }

    public static ComentarioResponseDTO toResponseDTO(Comentario comentario) {
        List<ComentarioResponseDTO> respostasDTO = comentario.getRespostas() == null
            ? List.of()
            : comentario.getRespostas().stream().map(ComentarioService::toResponseDTO).toList();

        return new ComentarioResponseDTO(
            comentario.getId(),
            comentario.getTexto(),
            UsuarioService.toResponseDTO(comentario.getAutor()),
            respostasDTO
        );
    }
}