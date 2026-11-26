package bif_backend.service;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bif_backend.dto.TagDTO.TagRequestDTO;
import bif_backend.dto.TagDTO.TagResponseDTO;
import bif_backend.exception.ConflitoDeDadosException;
import bif_backend.exception.RecursoNaoEncontradoException;
import bif_backend.model.Tag;
import bif_backend.repository.TagRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private static final Logger logger = LogManager.getLogger(TagService.class);

    private final TagRepository tagRepository;

    @Transactional(readOnly = true)
    public List<TagResponseDTO> listarTodas() {
        return tagRepository.findAll(Sort.by(Sort.Direction.ASC, "nome")).stream()
            .map(TagService::toResponseDTO)
            .toList();
    }

    @Transactional
    public TagResponseDTO criar(TagRequestDTO dto) {
        if (tagRepository.existsByNomeIgnoreCase(dto.nome().trim())) {
            throw new ConflitoDeDadosException("Já existe uma tag cadastrada com o nome: " + dto.nome());
        }

        Tag salva = tagRepository.save(Tag.builder().nome(dto.nome().trim()).build());
        logger.info("Tag criada: id={}, nome={}", salva.getId(), salva.getNome());
        return toResponseDTO(salva);
    }

    @Transactional
    public TagResponseDTO atualizar(Integer id, TagRequestDTO dto) {
        Tag tag = buscarEntidadePorId(id);
        String nomeNormalizado = dto.nome().trim();

        if (tagRepository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, id)) {
            throw new ConflitoDeDadosException("Já existe outra tag com o nome: " + nomeNormalizado);
        }

        tag.setNome(nomeNormalizado);
        Tag atualizada = tagRepository.save(tag);
        logger.info("Tag atualizada: id={}, nome={}", id, nomeNormalizado);
        return toResponseDTO(atualizada);
    }

    @Transactional
    public void excluir(Integer id) {
        Tag tag = buscarEntidadePorId(id);
        tagRepository.delete(tag);
        logger.info("Tag excluída: id={}", id);
    }

    @Transactional(readOnly = true)
    public Tag buscarEntidadePorId(Integer id) {
        return tagRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Tag não encontrada com ID: " + id));
    }

    public static TagResponseDTO toResponseDTO(Tag tag) {
        return new TagResponseDTO(tag.getId(), tag.getNome());
    }
}