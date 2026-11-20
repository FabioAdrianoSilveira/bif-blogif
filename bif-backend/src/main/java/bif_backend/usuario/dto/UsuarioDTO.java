package bif_backend.usuario.dto;

import bif_backend.usuario.model.Usuario;

public record UsuarioDTO(Integer id, String email, String senha, String nome, String imagemPerfil, Boolean ehAdmin) {
    // Converte um objeto Usuario para um objeto UsuarioDTO e retorna o objeto convertido
    public static UsuarioDTO from(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO(usuario.getId(), usuario.getEmail(), usuario.getSenha(), usuario.getNome(), usuario.getImagemPerfil(), usuario.getEhAdmin());
    
        return dto;
    }
}
