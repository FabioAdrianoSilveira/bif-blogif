package bif_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import bif_backend.model.Comentario;

import java.util.List;

public interface ComentarioRepository extends JpaRepository<Comentario, Integer> {
    List<Comentario> findByPostagemIdAndComentarioPaiIsNullOrderByIdAsc(Integer postagemId);
}