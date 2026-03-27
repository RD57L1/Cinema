package br.com.cinema.model;

public class Cidade {

    private Integer cidadeID;
    private String nomeCidade;
    private String estado;

    public Cidade() {
    }

    public Cidade(Integer cidadeID, String nomeCidade, String estado) {
        this.cidadeID = cidadeID;
        this.nomeCidade = nomeCidade;
        this.estado = estado;
    }

    public Integer getCidadeID() {
        return cidadeID;
    }

    public void setCidadeID(Integer cidadeID) {
        this.cidadeID = cidadeID;
    }

    public String getNomeCidade() {
        return nomeCidade;
    }

    public void setNomeCidade(String nomeCidade) {
        this.nomeCidade = nomeCidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Cidade{" +
                "cidadeID=" + cidadeID +
                ", nomeCidade='" + nomeCidade + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}