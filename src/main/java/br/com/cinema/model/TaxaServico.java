package br.com.cinema.model;

public class TaxaServico {

    private Integer taxaServicoID;
    private Double valorTaxa;

    public TaxaServico() {
    }

    public TaxaServico(Integer taxaServicoID, Double valorTaxa) {
        this.taxaServicoID = taxaServicoID;
        this.valorTaxa = valorTaxa;
    }

    public Integer getTaxaServicoID() {
        return taxaServicoID;
    }

    public void setTaxaServicoID(Integer taxaServicoID) {
        this.taxaServicoID = taxaServicoID;
    }

    public Double getValorTaxa() {
        return valorTaxa;
    }

    public void setValorTaxa(Double valorTaxa) {
        this.valorTaxa = valorTaxa;
    }

    @Override
    public String toString() {
        return "TaxaServico{" +
                "taxaServicoID=" + taxaServicoID +
                ", valorTaxa=" + valorTaxa +
                '}';
    }
}