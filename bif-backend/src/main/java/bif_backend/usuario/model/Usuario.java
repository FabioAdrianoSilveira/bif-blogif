package bif_backend.usuario.model;

import jakarta.annotation.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Uso da biblioteca Lombok para criar um construtor completo "por baixo dos panos"
@AllArgsConstructor 
// Uso da biblioteca Lombok para criar um construtor vazio "por baixo dos panos"
@NoArgsConstructor 

// Uso da biblioteca Lombok para criar Getters e Setters "por baixo dos panos"
@Getter
@Setter

@Entity // Indica ao hibernate que essa classe corresponderá a uma tabela do banco
public class Usuario {
    @Id // Indica que o atributo id será a chave primária da tabela
    @GeneratedValue(strategy = GenerationType.AUTO) // Indica que o id será gerado automaticamente pelo banco de dados
    private @Nullable  Integer id; // @Nullable indica que o valor do atributo pode ser nulo na hora de fazer um POST
    @NotBlank (message = "O uso de um e-mail válido é obrigatório")
    @Email // Valida estrutura de e-mail automaticamente
    private String email;
    @NotBlank (message = "É obrigatório definir uma senha")
    private String senha;
    @NotBlank (message = "É obrigatório definir um nome")
    private String nome;
    @NotBlank 
    private String imagemPerfil;
    @NotNull
    private Boolean ehAdmin;
}
