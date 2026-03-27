package br.com.cinema.model;

public class Usuario {

    private Integer usuarioID;
    private String nomePessoa;
    private String telefone;
    private String email;
    private String senha;
    private Boolean funcionario;

    public Usuario() {
    }

    public Usuario(Integer usuarioID, String nomePessoa, String telefone, String email, String senha, Boolean funcionario) {
        this.usuarioID = usuarioID;
        this.nomePessoa = nomePessoa;
        this.telefone = telefone;
        this.email = email;
        this.senha = senha;
        this.funcionario = funcionario;
    }

    public Integer getUsuarioID() {
        return usuarioID;
    }

    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }

    public String getNomePessoa() {
        return nomePessoa;
    }

    public void setNomePessoa(String nomePessoa) {
        this.nomePessoa = nomePessoa;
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

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Boolean getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Boolean funcionario) {
        this.funcionario = funcionario;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "usuarioID=" + usuarioID +
                ", nomePessoa='" + nomePessoa + '\'' +
                ", email='" + email + '\'' +
                ", funcionario=" + funcionario +
                '}';
    }
}