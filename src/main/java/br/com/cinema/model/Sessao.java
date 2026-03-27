package br.com.cinema.model;

import java.time.LocalDateTime;

public class Sessao {

    private Integer fkIdProgramacao;
    private LocalDateTime dataHora;
    private Integer ingressosVendidos;

    public Sessao() {
    }

    public Sessao(Integer fkIdProgramacao, LocalDateTime dataHora, Integer ingressosVendidos) {
        this.fkIdProgramacao = fkIdProgramacao;
        this.dataHora = dataHora;
        this.ingressosVendidos = ingressosVendidos;
    }

    public Integer getFkIdProgramacao() {
        return fkIdProgramacao;
    }

    public void setFkIdProgramacao(Integer fkIdProgramacao) {
        this.fkIdProgramacao = fkIdProgramacao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Integer getIngressosVendidos() {
        return ingressosVendidos;
    }

    public void setIngressosVendidos(Integer ingressosVendidos) {
        this.ingressosVendidos = ingressosVendidos;
    }

    @Override
    public String toString() {
        return "Sessao{" +
                "fkIdProgramacao=" + fkIdProgramacao +
                ", dataHora=" + dataHora +
                ", ingressosVendidos=" + ingressosVendidos +
                '}';
    }
}