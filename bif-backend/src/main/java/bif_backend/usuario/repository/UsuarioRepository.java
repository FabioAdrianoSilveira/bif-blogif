package bif_backend.usuario.repository;

import org.springframework.data.repository.CrudRepository;

import bif_backend.usuario.model.Usuario;

/* 
    Interface responsável por gerar automaticamente operações SQL

    EXPLICAÇÃO
    Crud repository recebe 2 atributos, a entidade que ele vai gerenciar e o tipo da PRIMARY KEY dessa entidade
    CrudRepository<Entidade, KeyType>

    Esse tipo de interface roda operações SQL automaticamente através de chamadas de métodos padrão, por exemplo:
    save(class) -> INSERT / UPDATE
    findById(id) -> SELECT ... WHERE id = ?
    findAll() -> SELECT * FROM class
    deleteById(id) -> DELETE FROM class WHERE id = ?
*/

public interface UsuarioRepository extends CrudRepository<Usuario, Integer> {
    
}
