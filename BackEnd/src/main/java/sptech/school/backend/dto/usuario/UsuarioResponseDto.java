package sptech.school.backend.dto.usuario;

import java.time.LocalDate;

public class UsuarioResponseDto {

    private Integer id;
    private String nome;
    private String sobrenome;
    private String telefone;
    private String email;
    private Boolean ativo;
    private LocalDate dtCadastro;
    private String tipoUsuario;
    private String tipoAcesso;
    private String cargo;

    public UsuarioResponseDto() {
    }

    public UsuarioResponseDto(
            Integer id,
            String nome,
            String sobrenome,
            String telefone,
            String email,
            Boolean ativo,
            LocalDate dtCadastro,
            String tipoUsuario,
            String tipoAcesso,
            String cargo
    ) {
        this.id = id;
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.telefone = telefone;
        this.email = email;
        this.ativo = ativo;
        this.dtCadastro = dtCadastro;
        this.tipoUsuario = tipoUsuario;
        this.tipoAcesso = tipoAcesso;
        this.cargo = cargo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public void setSobrenome(String sobrenome) {
        this.sobrenome = sobrenome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDate getDtCadastro() {
        return dtCadastro;
    }

    public void setDtCadastro(LocalDate dtCadastro) {
        this.dtCadastro = dtCadastro;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String getTipoAcesso() {
        return tipoAcesso;
    }

    public void setTipoAcesso(String tipoAcesso) {
        this.tipoAcesso = tipoAcesso;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
}
