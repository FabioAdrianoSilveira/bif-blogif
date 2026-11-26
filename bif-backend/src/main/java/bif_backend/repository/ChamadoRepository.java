package bif_backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import bif_backend.model.Assunto;
import bif_backend.model.Chamado;

public interface ChamadoRepository extends JpaRepository<Chamado, Integer> {

    @Query("""
        SELECT c FROM Chamado c
        WHERE (:isAdmin = true OR c.remetente.id = :usuarioId)
        AND (:atendido IS NULL OR c.atendido = :atendido)
        AND (:assunto IS NULL OR c.assunto = :assunto)
    """)
    Page<Chamado> buscarComFiltros(
        @Param("usuarioId") Integer usuarioId,
        @Param("isAdmin") boolean isAdmin,
        @Param("atendido") Boolean atendido,
        @Param("assunto") Assunto assunto,
        Pageable pageable
    );
}