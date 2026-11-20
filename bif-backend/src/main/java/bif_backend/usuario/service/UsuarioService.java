package bif_backend.usuario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bif_backend.usuario.model.Usuario;
import bif_backend.usuario.repository.UsuarioRepository;

@Service 
public class UsuarioService {
    @Autowired UsuarioRepository usuarioRepository;

    // Faça uma função para cada operação que será realizada segundo a especificação de caso de uso

    // Exemplo de função para cadastrar usuário (função sem regras de negócio pois é só um exemplo)
    public Usuario save(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
}
