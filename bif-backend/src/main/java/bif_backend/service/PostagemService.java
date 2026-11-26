package bif_backend.service;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bif_backend.dto.PostagemDTO.PostagemDetalheResponseDTO;
import bif_backend.dto.PostagemDTO.PostagemRequestDTO;
import bif_backend.dto.PostagemDTO.PostagemResumoResponseDTO;
import bif_backend.exception.AcessoNegadoException;
import bif_backend.exception.RecursoNaoEncontradoException;
import bif_backend.model.Postagem;
import bif_backend.model.Tag;
import bif_backend.model.Usuario;
import bif_backend.repository.ComentarioRepository;
import bif_backend.repository.PostagemRepository;
import bif_backend.repository.TagRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostagemService {

    private static final Logger logger = LogManager.getLogger(PostagemService.class);

    private final PostagemRepository postagemRepository;
    private final TagRepository tagRepository;
    private final ComentarioRepository comentarioRepository;

    @Transactional(readOnly = true)
    public Page<PostagemResumoResponseDTO> buscarPostagens(
        String titulo,
        String tag,
        String sortParam,
        int page,
        int size,
        Usuario solicitante
    ) {
        Integer usuarioId = solicitante != null ? solicitante.getId() : null;
        boolean isAdmin = solicitante != null && Boolean.TRUE.equals(solicitante.getEhAdmin());

        Sort sort = resolverOrdenacao(sortParam);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);

        String tituloFiltro = (titulo != null && !titulo.isBlank()) ? titulo.trim() : null;
        String tagFiltro = (tag != null && !tag.isBlank()) ? tag.trim() : null;

        return postagemRepository.buscarComVisibilidadeEFiltros(usuarioId, isAdmin, tituloFiltro, tagFiltro, pageable)
            .map(this::toResumoDTO);
    }

    @Transactional(readOnly = true)
    public PostagemDetalheResponseDTO acessarPostagem(Integer id, Usuario solicitante) {
        Postagem postagem = buscarEntidadeVisivel(id, solicitante);
        return toDetalheDTO(postagem);
    }

    @Transactional
    public PostagemDetalheResponseDTO criar(PostagemRequestDTO dto, Usuario autor) {
        List<Tag> tags = resolverTags(dto.tagIds());

        Postagem postagem = Postagem.builder()
            .capaUrl(dto.capaUrl())
            .titulo(dto.titulo())
            .conteudo(dto.conteudo())
            .dataDePublicacao(LocalDate.now())
            .publico(dto.publico())
            .autor(autor)
            .tags(tags)
            .build();

        Postagem salva = postagemRepository.save(postagem);
        logger.info("Postagem criada: id={}, autorId={}, publico={}", salva.getId(), autor.getId(), salva.getPublico());
        return toDetalheDTO(salva);
    }

    @Transactional
    public PostagemDetalheResponseDTO atualizar(Integer id, PostagemRequestDTO dto, Usuario solicitante) {
        Postagem postagem = buscarEntidadePorId(id);
        validarPropriedadeOuAdmin(postagem, solicitante);

        postagem.setCapaUrl(dto.capaUrl());
        postagem.setTitulo(dto.titulo());
        postagem.setConteudo(dto.conteudo());
        postagem.setPublico(dto.publico());
        postagem.setTags(resolverTags(dto.tagIds()));

        Postagem atualizada = postagemRepository.save(postagem);
        logger.info("Postagem id={} atualizada por solicitanteId={}", id, solicitante.getId());
        return toDetalheDTO(atualizada);
    }

    @Transactional
    public void excluir(Integer id, Usuario solicitante) {
        Postagem postagem = buscarEntidadePorId(id);
        validarPropriedadeOuAdmin(postagem, solicitante);

        postagemRepository.delete(postagem);
        logger.info("Postagem id={} excluída por solicitanteId={}", id, solicitante.getId());
    }

    @Transactional(readOnly = true)
    public Postagem buscarEntidadeVisivel(Integer id, Usuario solicitante) {
        Postagem postagem = buscarEntidadePorId(id);
        if (Boolean.TRUE.equals(postagem.getPublico())) {
            return postagem;
        }
        if (solicitante != null) {
            boolean ehAdmin = Boolean.TRUE.equals(solicitante.getEhAdmin());
            boolean ehAutor = postagem.getAutor().getId().equals(solicitante.getId());
            if (ehAdmin || ehAutor) {
                return postagem;
            }
        }
        throw new RecursoNaoEncontradoException("Postagem não encontrada com ID: " + id);
    }

    @Transactional(readOnly = true)
    public Postagem buscarEntidadePorId(Integer id) {
        return postagemRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Postagem não encontrada com ID: " + id));
    }

    private void validarPropriedadeOuAdmin(Postagem postagem, Usuario solicitante) {
        boolean ehAdmin = Boolean.TRUE.equals(solicitante.getEhAdmin());
        boolean ehAutor = postagem.getAutor().getId().equals(solicitante.getId());
        if (!ehAdmin && !ehAutor) {
            throw new AcessoNegadoException("Apenas o autor ou um administrador pode alterar ou excluir esta postagem.");
        }
    }

    private List<Tag> resolverTags(List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Tag> encontradas = tagRepository.findAllById(tagIds);
        if (encontradas.size() != tagIds.stream().distinct().count()) {
            throw new RecursoNaoEncontradoException("Uma ou mais tags informadas não foram encontradas.");
        }
        return encontradas;
    }

    private Sort resolverOrdenacao(String sortParam) {
        if (sortParam == null || sortParam.isBlank() || sortParam.equals("-dataDePublicacao")) {
            return Sort.by(Sort.Order.desc("dataDePublicacao"), Sort.Order.desc("id"));
        }
        if (sortParam.equals("+dataDePublicacao") || sortParam.equals("dataDePublicacao")) {
            return Sort.by(Sort.Order.asc("dataDePublicacao"), Sort.Order.asc("id"));
        }
        return Sort.by(Sort.Order.desc("dataDePublicacao"), Sort.Order.desc("id"));
    }

    private PostagemResumoResponseDTO toResumoDTO(Postagem postagem) {
        return new PostagemResumoResponseDTO(
            postagem.getId(),
            postagem.getCapaUrl(),
            postagem.getTitulo(),
            postagem.getDataDePublicacao(),
            postagem.getPublico(),
            UsuarioService.toResponseDTO(postagem.getAutor()),
            postagem.getTags().stream().map(TagService::toResponseDTO).toList()
        );
    }

    private PostagemDetalheResponseDTO toDetalheDTO(Postagem postagem) {
        var comentariosRaiz = comentarioRepository
            .findByPostagemIdAndComentarioPaiIsNullOrderByIdAsc(postagem.getId())
            .stream()
            .map(ComentarioService::toResponseDTO)
            .toList();

        return new PostagemDetalheResponseDTO(
            postagem.getId(),
            postagem.getCapaUrl(),
            postagem.getTitulo(),
            postagem.getConteudo(),
            postagem.getDataDePublicacao(),
            postagem.getPublico(),
            UsuarioService.toResponseDTO(postagem.getAutor()),
            postagem.getTags().stream().map(TagService::toResponseDTO).toList(),
            comentariosRaiz
        );
    }
}