package bif_backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bif_backend.model.Tag;
import bif_backend.model.TagRepository;
import bif_backend.model.Usuario;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final UsuarioService usuarioService;

    public TagService(TagRepository tagRepository, UsuarioService usuarioService) {
        this.tagRepository = tagRepository;
        this.usuarioService = usuarioService;
    }

    public List<Tag> listarTags() {
        return tagRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public Tag cadastrarTag(Tag tag, Usuario administrador) {
        Integer adminId = administrador != null ? administrador.getId() : null;
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador é obrigatório");
        }
        usuarioService.validarAdministrador(adminId);

        if (tag == null || tag.getNome() == null || tag.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome da tag é obrigatório");
        }

        String nomeLimpo = tag.getNome().trim();
        if (tagRepository.existsByNomeIgnoreCase(nomeLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma tag com esse nome");
        }

        tag.setId(null);
        tag.setNome(nomeLimpo);
        return tagRepository.save(tag);
    }

    @Transactional
    public Tag editarTag(Integer id, Tag dados, Usuario administrador) {
        Integer adminId = administrador != null ? administrador.getId() : null;
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador é obrigatório");
        }
        usuarioService.validarAdministrador(adminId);

        if (dados == null || dados.getNome() == null || dados.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome da tag é obrigatório");
        }

        Tag existente = buscarPorId(id);
        String novoNome = dados.getNome().trim();

        if (!novoNome.equalsIgnoreCase(existente.getNome())
                && tagRepository.existsByNomeIgnoreCase(novoNome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma tag com esse nome");
        }

        existente.setNome(novoNome);
        return tagRepository.save(existente);
    }

    @Transactional
    public void excluirTag(Integer id, Usuario administrador) {
        Integer adminId = administrador != null ? administrador.getId() : null;
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador é obrigatório");
        }
        usuarioService.validarAdministrador(adminId);

        Tag existente = buscarPorId(id);
        tagRepository.delete(existente);
    }

    public Tag buscarPorId(Integer id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tag não encontrada: " + id));
    }
}