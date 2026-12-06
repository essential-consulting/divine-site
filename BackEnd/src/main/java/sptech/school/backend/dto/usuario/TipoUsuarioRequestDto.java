
package sptech.school.backend.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class TipoUsuarioRequestDto {

    @NotBlank
    @Pattern(regexp = "ADMIN|USUARIO")
    private String tipoUsuario;

    public TipoUsuarioRequestDto() {
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }
}
