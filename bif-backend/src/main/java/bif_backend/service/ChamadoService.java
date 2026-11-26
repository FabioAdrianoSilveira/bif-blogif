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

import bif_backend.dto.ChamadoDTO.ChamadoRequestDTO;
import bif_backend.dto.ChamadoDTO.ChamadoResponseDTO;
import bif_backend.dto.ChamadoDTO.ChamadoRespostaRequestDTO;
import bif_backend.exception.AcessoNegadoException;
import bif_backend.exception.RecursoNaoEncontradoException;
import bif_backend.model.Assunto;
import bif_backend.model.Chamado;
import bif_backend.model.Usuario;
import bif_backend.repository.ChamadoRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ChamadoService {

    private static final Logger logger = LogManager.getLogger(ChamadoService.class);

    private final ChamadoRepository chamadoRepository;

    @Transactional(readOnly = true)
    public Page<ChamadoResponseDTO> listarChamados(
        Boolean atendido,
        Assunto assunto,
        int page,
        int size,
        Usuario solicitante
    ) {
        boolean isAdmin = Boolean.TRUE.equals(solicitante.getEhAdmin());
        Pageable pageable = PageRequest.of(
            Math.max(page, 0),
            Math.min(Math.max(size, 1), 50),
            Sort.by(Sort.Order.asc("atendido"), Sort.Order.desc("dataDeCriacao"), Sort.Order.desc("id"))
        );

        return chamadoRepository.buscarComFiltros(solicitante.getId(), isAdmin, atendido, assunto, pageable)
            .map(ChamadoService::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ChamadoResponseDTO buscarPorId(Integer id, Usuario solicitante) {
        Chamado chamado = buscarEntidadePorId(id);
        boolean isAdmin = Boolean.TRUE.equals(solicitante.getEhAdmin());
        boolean isRemetente = chamado.getRemetente().getId().equals(solicitante.getId());

        if (!isAdmin && !isRemetente) {
            throw new AcessoNegadoException("Você não possui permissão para visualizar este chamado.");
        }
        return toResponseDTO(chamado);
    }

    @Transactional
    public ChamadoResponseDTO abrirChamado(ChamadoRequestDTO dto, Usuario remetente) {
        Chamado novo = Chamado.builder()
            .titulo(dto.titulo())
            .conteudo(dto.conteudo())
            .dataDeCriacao(LocalDate.now())
            .atendido(false)
            .assunto(dto.assunto())
            .remetente(remetente)
            .build();

        Chamado salvo = chamadoRepository.save(novo);
        logger.info("Chamado id={} aberto por remetenteId={} com assunto={}", salvo.getId(), remetente.getId(), salvo.getAssunto());
        return toResponseDTO(salvo);
    }

    @Transactional
    public ChamadoResponseDTO responderChamado(Integer id, ChamadoRespostaRequestDTO dto, Usuario admin) {
        Chamado chamado = buscarEntidadePorId(id);
        chamado.setRespostaAdministrador(dto.respostaAdministrador());
        chamado.setAtendido(true);

        Chamado atualizado = chamadoRepository.save(chamado);
        logger.info("Chamado id={} respondido e marcado como atendido por adminId={}", id, admin.getId());
        return toResponseDTO(atualizado);
    }

    private Chamado buscarEntidadePorId(Integer id) {
        return chamadoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado com ID: " + id));
    }

    public static ChamadoResponseDTO toResponseDTO(Chamado chamado) {
        return new ChamadoResponseDTO(
            chamado.getId(),
            chamado.getTitulo(),
            chamado.getConteudo(),
            chamado.getDataDeCriacao(),
            chamado.getAtendido(),
            chamado.getRespostaAdministrador(),
            chamado.getAssunto(),
            UsuarioService.toResponseDTO(chamado.getRemetente())
        );
    }
}