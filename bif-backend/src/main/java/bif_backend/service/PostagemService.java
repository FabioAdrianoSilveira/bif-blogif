package bif_backend.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bif_backend.model.Postagem;
import bif_backend.model.PostagemRepository;
import bif_backend.model.Tag;
import bif_backend.model.TagRepository;
import bif_backend.model.Usuario;

@Service
public class PostagemService {

    private final PostagemRepository postagemRepository;
    private final TagRepository tagRepository;
    private final UsuarioService usuarioService;

    public PostagemService(
            PostagemRepository postagemRepository,
            TagRepository tagRepository,
            UsuarioService usuarioService
    ) {
        this.postagemRepository = postagemRepository;
        this.tagRepository = tagRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Postagem criarPostagem(Postagem postagem, Usuario autor) {
        Integer autorId = autor != null ? autor.getId() : null;
        if (autorId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor é obrigatório");
        }
        if (postagem == null || postagem.getTitulo() == null || postagem.getTitulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Título é obrigatório");
        }
        if (postagem.getConteudo() == null || postagem.getConteudo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conteúdo é obrigatório");
        }

        Usuario autorGerenciado = usuarioService.buscarPorId(autorId);
        List<Tag> tagsGerenciadas = resolverTags(postagem.getTags());

        postagem.setId(null);
        postagem.setTitulo(postagem.getTitulo().trim());
        postagem.setConteudo(postagem.getConteudo().trim());
        postagem.setDataDePublicacao(LocalDate.now());
        postagem.setPublico(postagem.getPublico() != null ? postagem.getPublico() : true);
        postagem.setAutor(autorGerenciado);
        postagem.setTags(tagsGerenciadas);
        postagem.setComentarios(new ArrayList<>());

        return postagemRepository.save(postagem);
    }

    @Transactional
    public Postagem editarPostagem(Integer id, Postagem dados, Usuario solicitante) {
        Integer solicitanteId = solicitante != null ? solicitante.getId() : null;
        if (solicitanteId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário solicitante é obrigatório");
        }

        Usuario usuarioSolicitante = usuarioService.buscarPorId(solicitanteId);
        Postagem existente = buscarPorId(id);

        boolean ehAutor = existente.getAutor() != null
                && existente.getAutor().getId().equals(usuarioSolicitante.getId());
        if (!ehAutor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Apenas o autor pode editar esta postagem");
        }

        if (dados.getTitulo() != null) {
            if (dados.getTitulo().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Título não pode estar em branco");
            }
            existente.setTitulo(dados.getTitulo().trim());
        }

        if (dados.getConteudo() != null) {
            if (dados.getConteudo().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conteúdo não pode estar em branco");
            }
            existente.setConteudo(dados.getConteudo().trim());
        }

        if (dados.getCapaUrl() != null) {
            existente.setCapaUrl(dados.getCapaUrl().trim());
        }

        if (dados.getPublico() != null) {
            existente.setPublico(dados.getPublico());
        }

        if (dados.getTags() != null) {
            existente.setTags(resolverTags(dados.getTags()));
        }

        return postagemRepository.save(existente);
    }

    @Transactional
    public void excluirPostagem(Integer id, Usuario solicitante) {
        Integer solicitanteId = solicitante != null ? solicitante.getId() : null;
        if (solicitanteId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário solicitante é obrigatório");
        }

        Usuario usuarioSolicitante = usuarioService.buscarPorId(solicitanteId);
        Postagem existente = buscarPorId(id);

        boolean ehAutor = existente.getAutor() != null
                && existente.getAutor().getId().equals(usuarioSolicitante.getId());
        boolean ehAdmin = Boolean.TRUE.equals(usuarioSolicitante.getAdministrador());

        if (!ehAutor && !ehAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Apenas o autor ou administrador pode excluir esta postagem");
        }

        postagemRepository.delete(existente);
    }

    public Postagem acessarPostagem(Integer id, Usuario solicitanteOpcional) {
        Postagem postagem = buscarPorId(id);
        Usuario usuario = resolverSolicitanteOpcional(solicitanteOpcional);

        if (podeVisualizar(postagem, usuario)) {
            return postagem;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Você não tem permissão para acessar esta postagem");
    }

    public List<Postagem> buscarPostagens(
            String titulo,
            Integer tagId,
            boolean ordenarPorMaisRecentes,
            Usuario solicitanteOpcional
    ) {
        Usuario usuario = resolverSolicitanteOpcional(solicitanteOpcional);

        List<Postagem> base = ordenarPorMaisRecentes
                ? postagemRepository.findAllByOrderByDataDePublicacaoDesc()
                : postagemRepository.findAllByOrderByDataDePublicacaoAsc();

        Comparator<Postagem> comparator = ordenarPorMaisRecentes
                ? Comparator.comparing(Postagem::getDataDePublicacao).reversed()
                        .thenComparing(Postagem::getId, Comparator.nullsLast(Comparator.reverseOrder()))
                : Comparator.comparing(Postagem::getDataDePublicacao)
                        .thenComparing(Postagem::getId, Comparator.nullsLast(Comparator.naturalOrder()));

        return base.stream()
                .filter(p -> podeVisualizar(p, usuario))
                .filter(p -> {
                    if (titulo == null || titulo.isBlank()) {
                        return true;
                    }
                    return p.getTitulo() != null
                            && p.getTitulo().toLowerCase().contains(titulo.trim().toLowerCase());
                })
                .filter(p -> {
                    if (tagId == null) {
                        return true;
                    }
                    return p.getTags() != null
                            && p.getTags().stream().anyMatch(t -> tagId.equals(t.getId()));
                })
                .sorted(comparator)
                .toList();
    }

    @Transactional
    public Postagem moderarPostagem(Integer id, Usuario administrador) {
        Integer adminId = administrador != null ? administrador.getId() : null;
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador é obrigatório");
        }

        usuarioService.validarAdministrador(adminId);
        Postagem postagem = buscarPorId(id);
        postagem.setPublico(false);

        return postagemRepository.save(postagem);
    }

    public Postagem buscarPorId(Integer id) {
        return postagemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Postagem não encontrada: " + id));
    }

    private Usuario resolverSolicitanteOpcional(Usuario solicitanteOpcional) {
        Integer id = solicitanteOpcional != null ? solicitanteOpcional.getId() : null;
        if (id == null) {
            return null;
        }
        return usuarioService.buscarPorId(id);
    }

    private boolean podeVisualizar(Postagem postagem, Usuario usuario) {
        if (Boolean.TRUE.equals(postagem.getPublico())) {
            return true;
        }
        if (usuario == null) {
            return false;
        }
        if (Boolean.TRUE.equals(usuario.getAdministrador())) {
            return true;
        }
        return postagem.getAutor() != null
                && postagem.getAutor().getId().equals(usuario.getId());
    }

    private List<Tag> resolverTags(List<Tag> tagsRecebidas) {
        if (tagsRecebidas == null || tagsRecebidas.isEmpty()) {
            return new ArrayList<>();
        }

        List<Tag> resolvidas = new ArrayList<>();
        for (Tag tag : tagsRecebidas) {
            if (tag == null) {
                continue;
            }
            if (tag.getId() != null) {
                Tag encontrada = tagRepository.findById(tag.getId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Tag não encontrada: " + tag.getId()));
                if (resolvidas.stream().noneMatch(t -> t.getId().equals(encontrada.getId()))) {
                    resolvidas.add(encontrada);
                }
            } else if (tag.getNome() != null && !tag.getNome().isBlank()) {
                String nomeLimpo = tag.getNome().trim();
                Tag encontrada = tagRepository.findByNomeIgnoreCase(nomeLimpo)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Tag não encontrada: " + nomeLimpo));
                if (resolvidas.stream().noneMatch(t -> t.getId().equals(encontrada.getId()))) {
                    resolvidas.add(encontrada);
                }
            }
        }
        return resolvidas;
    }
}