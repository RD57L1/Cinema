package br.com.cinema.model;

import java.time.LocalDateTime;

public class Cliente {

    private Integer clienteID;
    private Integer fkUsuarioID;
    private Integer fkCidadeID;
    private String endereco;
    private LocalDateTime dataNascimento;
    private String cpf;
    private String cep;
    private String bairro;
    private String rg;
    private String sexo;

    public Cliente() {
    }

    public Cliente(Integer clienteID, Integer fkUsuarioID, Integer fkCidadeID, String endereco, LocalDateTime dataNascimento, String cpf, String cep, String bairro, String rg, String sexo) {
        this.clienteID = clienteID;
        this.fkUsuarioID = fkUsuarioID;
        this.fkCidadeID = fkCidadeID;
        this.endereco = endereco;
        this.dataNascimento = dataNascimento;
        this.cpf = cpf;
        this.cep = cep;
        this.bairro = bairro;
        this.rg = rg;
        this.sexo = sexo;
    }

    public Integer getClienteID() {
        return clienteID;
    }

    public void setClienteID(Integer clienteID) {
        this.clienteID = clienteID;
    }

    public Integer getFkUsuarioID() {
        return fkUsuarioID;
    }

    public void setFkUsuarioID(Integer fkUsuarioID) {
        this.fkUsuarioID = fkUsuarioID;
    }

    public Integer getFkCidadeID() {
        return fkCidadeID;
    }

    public void setFkCidadeID(Integer fkCidadeID) {
        this.fkCidadeID = fkCidadeID;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public LocalDateTime getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDateTime dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "clienteID=" + clienteID +
                ", cpf='" + cpf + '\'' +
                ", endereco='" + endereco + '\'' +
                '}';
    }
}