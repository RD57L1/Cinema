package br.com.cinema.model;

public class IngressoComprado {

    private Integer fkIngressoID;
    private Integer fkPrecoIngressoID;
    private Integer quantidade;

    public IngressoComprado() {
    }

    public IngressoComprado(Integer fkIngressoID, Integer fkPrecoIngressoID, Integer quantidade) {
        this.fkIngressoID = fkIngressoID;
        this.fkPrecoIngressoID = fkPrecoIngressoID;
        this.quantidade = quantidade;
    }

    public Integer getFkIngressoID() {
        return fkIngressoID;
    }

    public void setFkIngressoID(Integer fkIngressoID) {
        this.fkIngressoID = fkIngressoID;
    }

    public Integer getFkPrecoIngressoID() {
        return fkPrecoIngressoID;
    }

    public void setFkPrecoIngressoID(Integer fkPrecoIngressoID) {
        this.fkPrecoIngressoID = fkPrecoIngressoID;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public String toString() {
        return "IngressoComprado{" +
                "fkIngressoID=" + fkIngressoID +
                ", fkPrecoIngressoID=" + fkPrecoIngressoID +
                ", quantidade=" + quantidade +
                '}';
    }
}