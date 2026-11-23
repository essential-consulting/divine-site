
package sptech.school.backend.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UsuarioRequestDto {

        private String nome;
        private String sobrenome;
        private String telefone;
        private String email;
        private String senha;

        // Retirei o campo "ativo" pois ele deve ser true como padrão,
        // assim como o campo tipoUsuario que não deveria ser informado pelo próprio
        // usuário.

        public UsuarioRequestDto() {
        }

        // Validações de campos

        @NotBlank
        @Size(min = 3, max = 100)
        public String getNome() {
                return nome;
        }

        public void setNome(String nome) {
                this.nome = nome;
        }

        @NotBlank
        public String getSobrenome() {
                return sobrenome;
        }

        public void setSobrenome(String sobrenome) {
                this.sobrenome = sobrenome;
        }

        @NotBlank
        @Size(min = 11, max = 11)
        public String getTelefone() {
                return telefone;
        }

        public void setTelefone(String telefone) {
                this.telefone = telefone;
        }

        @NotBlank
        @Email
        public String getEmail() {
                return email;
        }

        public void setEmail(String email) {
                this.email = email;
        }

        public String getSenha() {
                return senha;
        }

        public void setSenha(String senha) {
                this.senha = senha;
        }
}
