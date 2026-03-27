package br.com.cinema.model;

public class Sala {

    private Integer idSala;
    private String nomeSala;
    private Integer capacidade;

    public Sala() {
    }

    public Sala(Integer idSala, String nomeSala, Integer capacidade) {
        this.idSala = idSala;
        this.nomeSala = nomeSala;
        this.capacidade = capacidade;
    }

    public Integer getIdSala() {
        return idSala;
    }

    public void setIdSala(Integer idSala) {
        this.idSala = idSala;
    }

    public String getNomeSala() {
        return nomeSala;
    }

    public void setNomeSala(String nomeSala) {
        this.nomeSala = nomeSala;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    @Override
    public String toString() {
        return "Sala{" +
                "idSala=" + idSala +
                ", nomeSala='" + nomeSala + '\'' +
                ", capacidade=" + capacidade +
                '}';
    }
}