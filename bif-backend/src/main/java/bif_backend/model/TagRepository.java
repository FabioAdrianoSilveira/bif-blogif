package bif_backend.model;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Integer> {

    Optional<Tag> findByNomeIgnoreCase(String nome);

    List<Tag> findAllByOrderByNomeAsc();
    
    boolean existsByNomeIgnoreCase(String nome);
}

