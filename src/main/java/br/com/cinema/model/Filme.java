package br.com.cinema.model;

/**
 * Modelo de domínio (entidade) que representa um registro da tabela {@code filme} no banco de dados.
 * <p>
 * <b>Tecnologias:</b> Java SE — POJO (<i>Plain Old Java Object</i>) com encapsulamento via getters/setters;
 * não usa anotações JPA/Hibernate aqui (persistência feita manualmente com JDBC no {@code FilmeDAO}).
 * <p>
 * <b>Papel no projeto:</b> transporta dados entre a camada de visão ({@code view}), o DAO e o banco,
 * espelhando colunas como atributos Java em camelCase ({@code idFilme}, {@code titulo}, etc.).
 */
public class Filme {

    // --- Atributos (campos do filme; correspondem às colunas da tabela no MySQL) ---

    /** Chave primária numérica (idFilme); no banco pode ser AUTO_INCREMENT. */
    private Integer idFilme;

    /** Título comercial do filme (coluna Titulo). */
    private String titulo;

    /** URL do site oficial (coluna siteOficial). */
    private String siteOficial;

    /** Texto longo da sinopse (coluna Sinopse). */
    private String sinopse;

    /**
     * Construtor vazio — necessário para instanciar o objeto e preencher depois (ex.: ao ler do {@link java.sql.ResultSet}).
     */
    public Filme() {
    }

    /**
     * Construtor com todos os campos — útil para testes ou montar o objeto de uma vez.
     */
    public Filme(Integer idFilme, String titulo, String siteOficial, String sinopse) {
        this.idFilme = idFilme;
        this.titulo = titulo;
        this.siteOficial = siteOficial;
        this.sinopse = sinopse;
    }

    // --- Acessores (getters/setters): padrão JavaBeans, usados pelo JDBC e pela interface ---

    public Integer getIdFilme() {
        return idFilme;
    }

    public void setIdFilme(Integer idFilme) {
        this.idFilme = idFilme;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getSiteOficial() {
        return siteOficial;
    }

    public void setSiteOficial(String siteOficial) {
        this.siteOficial = siteOficial;
    }

    public String getSinopse() {
        return sinopse;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    /**
     * Representação textual do objeto — útil para depuração ({@code System.out.println(filme)}).
     * <p>
     * <b>Tecnologia:</b> anotação {@code @Override} garante que estamos sobrescrevendo {@link Object#toString()}.
     */
    @Override
    public String toString() {
        return "Filme{" +
                "idFilme=" + idFilme +
                ", titulo='" + titulo + '\'' +
                ", siteOficial='" + siteOficial + '\'' +
                ", sinopse='" + sinopse + '\'' +
                '}';
    }
}
