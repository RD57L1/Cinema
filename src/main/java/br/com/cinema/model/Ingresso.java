package br.com.cinema.model;

import java.time.LocalDateTime;

public class Ingresso {

    private Integer ingressoID;
    private Integer fkClienteID;
    private Integer fkIdProgramacao;
    private LocalDateTime fkDataHoraSessao;
    private Integer numeroProtocolo;
    private String statusIngresso;

    public Ingresso() {
    }

    public Ingresso(Integer ingressoID, Integer fkClienteID, Integer fkIdProgramacao, LocalDateTime fkDataHoraSessao, Integer numeroProtocolo, String statusIngresso) {
        this.ingressoID = ingressoID;
        this.fkClienteID = fkClienteID;
        this.fkIdProgramacao = fkIdProgramacao;
        this.fkDataHoraSessao = fkDataHoraSessao;
        this.numeroProtocolo = numeroProtocolo;
        this.statusIngresso = statusIngresso;
    }

    public Integer getIngressoID() {
        return ingressoID;
    }

    public void setIngressoID(Integer ingressoID) {
        this.ingressoID = ingressoID;
    }

    public Integer getFkClienteID() {
        return fkClienteID;
    }

    public void setFkClienteID(Integer fkClienteID) {
        this.fkClienteID = fkClienteID;
    }

    public Integer getFkIdProgramacao() {
        return fkIdProgramacao;
    }

    public void setFkIdProgramacao(Integer fkIdProgramacao) {
        this.fkIdProgramacao = fkIdProgramacao;
    }

    public LocalDateTime getFkDataHoraSessao() {
        return fkDataHoraSessao;
    }

    public void setFkDataHoraSessao(LocalDateTime fkDataHoraSessao) {
        this.fkDataHoraSessao = fkDataHoraSessao;
    }

    public Integer getNumeroProtocolo() {
        return numeroProtocolo;
    }

    public void setNumeroProtocolo(Integer numeroProtocolo) {
        this.numeroProtocolo = numeroProtocolo;
    }

    public String getStatusIngresso() {
        return statusIngresso;
    }

    public void setStatusIngresso(String statusIngresso) {
        this.statusIngresso = statusIngresso;
    }

    @Override
    public String toString() {
        return "Ingresso{" +
                "ingressoID=" + ingressoID +
                ", protocolo=" + numeroProtocolo +
                ", status='" + statusIngresso + '\'' +
                '}';
    }
}