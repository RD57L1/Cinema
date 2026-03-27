package br.com.cinema.model;

import java.time.LocalDate;

public class Programacao {

    private Integer idProgramacao;
    private Integer fkIdFilme;
    private Integer fkIdSala;
    private LocalDate periodoExibicaoInicial;
    private LocalDate periodoExibicaoFinal;

    public Programacao() {
    }

    public Programacao(Integer idProgramacao, Integer fkIdFilme, Integer fkIdSala, LocalDate periodoExibicaoInicial, LocalDate periodoExibicaoFinal) {
        this.idProgramacao = idProgramacao;
        this.fkIdFilme = fkIdFilme;
        this.fkIdSala = fkIdSala;
        this.periodoExibicaoInicial = periodoExibicaoInicial;
        this.periodoExibicaoFinal = periodoExibicaoFinal;
    }

    public Integer getIdProgramacao() {
        return idProgramacao;
    }

    public void setIdProgramacao(Integer idProgramacao) {
        this.idProgramacao = idProgramacao;
    }

    public Integer getFkIdFilme() {
        return fkIdFilme;
    }

    public void setFkIdFilme(Integer fkIdFilme) {
        this.fkIdFilme = fkIdFilme;
    }

    public Integer getFkIdSala() {
        return fkIdSala;
    }

    public void setFkIdSala(Integer fkIdSala) {
        this.fkIdSala = fkIdSala;
    }

    public LocalDate getPeriodoExibicaoInicial() {
        return periodoExibicaoInicial;
    }

    public void setPeriodoExibicaoInicial(LocalDate periodoExibicaoInicial) {
        this.periodoExibicaoInicial = periodoExibicaoInicial;
    }

    public LocalDate getPeriodoExibicaoFinal() {
        return periodoExibicaoFinal;
    }

    public void setPeriodoExibicaoFinal(LocalDate periodoExibicaoFinal) {
        this.periodoExibicaoFinal = periodoExibicaoFinal;
    }

    @Override
    public String toString() {
        return "Programacao{" +
                "idProgramacao=" + idProgramacao +
                ", fkIdFilme=" + fkIdFilme +
                ", fkIdSala=" + fkIdSala +
                '}';
    }
}