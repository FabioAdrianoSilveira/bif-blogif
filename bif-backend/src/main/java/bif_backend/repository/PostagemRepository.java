package bif_backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import bif_backend.model.Postagem;

public interface PostagemRepository extends JpaRepository<Postagem, Integer> {

    @Query("""
                SELECT DISTINCT p FROM Postagem p
                LEFT JOIN p.tags t
                WHERE (
                    :isAdmin = true
                    OR p.publico = true
                    OR (:usuarioId IS NOT NULL AND p.autor.id = :usuarioId)
                )
                AND (CAST(:titulo AS text) IS NULL OR LOWER(p.titulo) LIKE LOWER(CONCAT('%', CAST(:titulo AS text), '%')))
                AND (CAST(:tag AS text) IS NULL OR LOWER(t.nome) = LOWER(CAST(:tag AS text)))
            """)
    Page<Postagem> buscarComVisibilidadeEFiltros(
            @Param("usuarioId") Integer usuarioId,
            @Param("isAdmin") boolean isAdmin,
            @Param("titulo") String titulo,
            @Param("tag") String tag,
            Pageable pageable);
}