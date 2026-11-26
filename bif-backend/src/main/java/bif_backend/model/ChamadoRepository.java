package bif_backend.model;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Integer> {

    boolean existsByRemetenteId(Integer remetenteId);

    List<Chamado> findByRemetenteIdOrderByDataDeCriacaoDesc(Integer remetenteId);

    List<Chamado> findAllByOrderByDataDeCriacaoDesc();

    List<Chamado> findByAtendidoOrderByDataDeCriacaoDesc(Boolean atendido);
}