package br.com.cinema.model;

public class PrecoIngresso {

    private Integer precoIngressoID;
    private String tipoIngresso;
    private Double precoIngresso;

    public PrecoIngresso() {
    }

    public PrecoIngresso(Integer precoIngressoID, String tipoIngresso, Double precoIngresso) {
        this.precoIngressoID = precoIngressoID;
        this.tipoIngresso = tipoIngresso;
        this.precoIngresso = precoIngresso;
    }

    public Integer getPrecoIngressoID() {
        return precoIngressoID;
    }

    public void setPrecoIngressoID(Integer precoIngressoID) {
        this.precoIngressoID = precoIngressoID;
    }

    public String getTipoIngresso() {
        return tipoIngresso;
    }

    public void setTipoIngresso(String tipoIngresso) {
        this.tipoIngresso = tipoIngresso;
    }

    public Double getPrecoIngresso() {
        return precoIngresso;
    }

    public void setPrecoIngresso(Double precoIngresso) {
        this.precoIngresso = precoIngresso;
    }

    @Override
    public String toString() {
        return "PrecoIngresso{" +
                "id=" + precoIngressoID +
                ", tipo='" + tipoIngresso + '\'' +
                ", preco=" + precoIngresso +
                '}';
    }
}