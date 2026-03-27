-- Criação do Database
CREATE DATABASE IF NOT EXISTS cinema;
USE cinema;


-- Criação da Tabela Usuario
CREATE TABLE Usuario (
                         usuarioID INTEGER PRIMARY KEY,
                         nomePessoa VARCHAR(50),
                         telefone CHAR(10),
                         email VARCHAR(70),
                         senha CHAR(30),   -- As senhas devem ser criptografadas, embora o tipo de dado seja CHAR(30) no diagrama.
                         Funcionario BOOL  -- Indica se o usuário é um funcionário
);


-- Criação da Tabela Cidade
CREATE TABLE Cidade (
                        cidadeID INTEGER PRIMARY KEY,
                        nomeCidade VARCHAR(50),
                        Estado CHAR(2)
);


-- Criação da Tabela Cliente
CREATE TABLE Cliente (
                         clienteID INTEGER PRIMARY KEY,
                         FK_usuarioID INTEGER,
                         FK_cidadeID INTEGER,
                         endereco VARCHAR(100),
                         dataNascimento DATETIME,
                         CPF CHAR(11),
                         CEP CHAR(8),
                         Bairro CHAR(20),
                         RG CHAR(20),
                         sexo CHAR(1),
                         FOREIGN KEY (FK_usuarioID) REFERENCES Usuario(usuarioID),
                         FOREIGN KEY (FK_cidadeID) REFERENCES Cidade(cidadeID)
);


-- Tabela filme (nomes de colunas como no diagrama / MySQL: idFilme, Titulo, siteOficial, Sinopse)
CREATE TABLE filme (
                       idFilme INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                       Titulo CHAR(100),
                       siteOficial CHAR(200),
                       Sinopse TEXT
);

-- Se aparecer "Field 'idFilme' doesn't have a default value", a coluna não está AUTO_INCREMENT:
-- ALTER TABLE filme MODIFY idFilme INT NOT NULL AUTO_INCREMENT;


-- Criação da Tabela Sala
CREATE TABLE Sala (
                      idSala INTEGER PRIMARY KEY,
                      nomeSala CHAR(20),
                      capacidade INTEGER
);


-- Criação da Tabela Programacao
CREATE TABLE Programacao (
                             idProgramacao INTEGER PRIMARY KEY,
                             FK_idFilme INTEGER,
                             FK_idSala INTEGER,
                             periodoExibicaoInicial DATE,
                             periodoExibicaoFinal DATE,
                             FOREIGN KEY (FK_idFilme) REFERENCES filme(idFilme),
                             FOREIGN KEY (FK_idSala) REFERENCES Sala(idSala)
);


-- Criação da Tabela Sessao
CREATE TABLE Sessao (
                        FK_idProgramacao INTEGER,
                        dataHora DATETIME,
                        ingressosVendidos INTEGER,
                        PRIMARY KEY (FK_idProgramacao, dataHora),
                        FOREIGN KEY (FK_idProgramacao) REFERENCES Programacao(idProgramacao)
);


-- Criação da Tabela TaxaServico
CREATE TABLE TaxaServico (
                             taxaServicoID INTEGER PRIMARY KEY,
                             valorTaxa DOUBLE
);


-- Criação da Tabela Ingresso
CREATE TABLE Ingresso (
                          ingressoID INTEGER PRIMARY KEY,
                          FK_clienteID INTEGER,
                          FK_idProgramacao INTEGER,
                          FK_dataHoraSessao DATETIME,
                          numeroProtocolo INTEGER,
                          statusIngresso CHAR(1), -- Indica o status do ingresso (Ex: C = Comprado, E = Emitido)
                          FOREIGN KEY (FK_clienteID) REFERENCES Cliente(clienteID),
                          FOREIGN KEY (FK_idProgramacao, FK_dataHoraSessao) REFERENCES Sessao(FK_idProgramacao, dataHora)
);


-- Criação da Tabela PrecoIngresso
CREATE TABLE PrecoIngresso (
                               precoIngressoID INTEGER PRIMARY KEY,
                               tipoIngresso CHAR(1), -- Ex: I = Inteira, M = Meia, S = Sênior, O = Menor de 12 anos
                               precoIngresso DOUBLE
);


-- Criação da Tabela IngressoComprado (Detalhes dos ingressos em uma compra)
CREATE TABLE IngressoComprado (
                                  FK_ingressoID INTEGER,
                                  FK_precoIngressoID INTEGER,
                                  quantidade INT,
                                  PRIMARY KEY (FK_ingressoID, FK_precoIngressoID),
                                  FOREIGN KEY (FK_ingressoID) REFERENCES Ingresso(ingressoID),
                                  FOREIGN KEY (FK_precoIngressoID) REFERENCES PrecoIngresso(precoIngressoID)
);