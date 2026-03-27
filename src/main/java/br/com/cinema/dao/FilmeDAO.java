package br.com.cinema.dao;

import br.com.cinema.model.Filme;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Camada de acesso a dados (DAO — <i>Data Access Object</i>) para a entidade {@link Filme}.
 * <p>
 * <b>Tecnologias:</b>
 * <ul>
 *   <li><b>JDBC</b> — {@link Connection}, {@link PreparedStatement}, {@link ResultSet}, {@link Statement};</li>
 *   <li><b>SQL</b> — comandos {@code INSERT}, {@code SELECT}, {@code UPDATE}, {@code DELETE} no MySQL;</li>
 *   <li><b>MySQL</b> — chaves geradas ({@code AUTO_INCREMENT}), {@code LAST_INSERT_ID()}, códigos de erro (ex.: 1364);</li>
 *   <li><b>Java SE</b> — {@code try-with-resources} fecha conexões automaticamente; {@code record} (Java 16+) para o resultado do insert.</li>
 * </ul>
 * <p>
 * <b>Padrão de projeto:</b> isola todo SQL da interface; a {@code view} só chama métodos desta classe.
 */
public class FilmeDAO {

    // --- Constantes: nomes reais da tabela/colunas no MySQL (diagrama ER). Backticks (`) protegem identificadores mistos. ---

    /** Nome da tabela no banco. */
    private static final String TABELA = "`filme`";
    /** Coluna da chave primária. */
    private static final String COL_ID = "`idFilme`";
    private static final String COL_TITULO = "`Titulo`";
    private static final String COL_SITE = "`siteOficial`";
    private static final String COL_SINOPSE = "`Sinopse`";

    /**
     * Registro imutável com o resultado do {@code INSERT}: id gerado ou mensagem de erro SQL.
     * <p>
     * <b>Tecnologia:</b> {@code record} (Java moderno) — gera construtor, getters e {@code equals/hashCode} automaticamente.
     */
    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        /** @return {@code true} se o filme foi inserido e o id retornado com sucesso */
        public boolean ok() {
            return idGerado != null;
        }
    }

    /**
     * Converte uma linha do {@link ResultSet} em objeto {@link Filme}.
     * <p>
     * Usa índices de coluna (1..4) na ordem do {@code SELECT} para não depender do nome exato retornado pelo driver.
     */
    private static Filme filmeDoResultSet(ResultSet rs) throws SQLException {
        Filme filme = new Filme();
        filme.setIdFilme(rs.getInt(1));
        filme.setTitulo(rs.getString(2));
        filme.setSiteOficial(rs.getString(3));
        filme.setSinopse(rs.getString(4));
        return filme;
    }

    /**
     * Insere um novo filme no banco.
     * <p>
     * Fluxo principal: {@code INSERT} sem {@code idFilme} (o MySQL preenche com {@code AUTO_INCREMENT}) e leitura da
     * chave gerada via {@link PreparedStatement#getGeneratedKeys()} ou {@code LAST_INSERT_ID()}.
     * <p>
     * Fluxo alternativo: se a tabela <b>não</b> tiver {@code AUTO_INCREMENT}, o MySQL erro 1364 dispara
     * {@link #inserirComProximoIdManual(Filme)} com {@code MAX(idFilme)+1}.
     */
    public ResultadoInsercao inserir(Filme filme) {
        // Monta INSERT só nas colunas de dados (sem PK), usando placeholders ? contra injeção SQL.
        String sql = "INSERT INTO " + TABELA + " (" + COL_TITULO + ", " + COL_SITE + ", " + COL_SINOPSE + ") VALUES (?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"idFilme"})) {

            // Liga cada ? ao valor vindo do objeto Filme (PreparedStatement escapa caracteres especiais).
            stmt.setString(1, filme.getTitulo());
            stmt.setString(2, filme.getSiteOficial());
            stmt.setString(3, filme.getSinopse());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mas o JDBC não retornou o ID. Verifique se idFilme está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir filme: " + e.getMessage());
            // Se o erro for "campo idFilme sem valor padrão", tenta estratégia compatível com tabela antiga.
            if (idFilmeSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(filme);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    /**
     * Detecta erro típico quando {@code idFilme} é NOT NULL mas não tem {@code AUTO_INCREMENT} nem DEFAULT.
     * <p>
     * <b>MySQL:</b> código SQLState 1364 ou mensagem em inglês do servidor.
     */
    private static boolean idFilmeSemAutoIncrementOuSemPadrao(SQLException e) {
        if (e.getErrorCode() == 1364) {
            return true;
        }
        String m = e.getMessage();
        return m != null && m.contains("doesn't have a default value");
    }

    /**
     * Insert alternativo: calcula o próximo {@code idFilme} com {@code MAX(id)+1} e grava todas as colunas.
     * <p>
     * <b>Atenção didática:</b> em produção prefira {@code AUTO_INCREMENT}; este caminho evita falha em bancos legados.
     */
    private ResultadoInsercao inserirComProximoIdManual(Filme filme) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_TITULO + ", " + COL_SITE + ", " + COL_SINOPSE
                + ") VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            // Subconsulta agregada: próximo inteiro livre na sequência atual da tabela.
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setString(2, filme.getTitulo());
                stmt.setString(3, filme.getSiteOficial());
                stmt.setString(4, filme.getSinopse());
                if (stmt.executeUpdate() > 0) {
                    return new ResultadoInsercao(proximoId, null);
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao inserir filme (ID manual): " + e.getMessage());
            return new ResultadoInsercao(null, e.getMessage());
        }

        return new ResultadoInsercao(null, "Não foi possível inserir o filme.");
    }

    /**
     * Obtém o id gerado após {@code INSERT}: primeiro {@code getGeneratedKeys()}, depois {@code LAST_INSERT_ID()} na mesma sessão.
     */
    private static Integer extrairIdGerado(PreparedStatement stmt, Connection conn) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT LAST_INSERT_ID()")) {
            if (rs.next()) {
                long id = rs.getLong(1);
                if (id > 0) {
                    return (int) id;
                }
            }
        }
        return null;
    }

    /**
     * Lista todos os registros da tabela, ordenados por {@code idFilme}.
     * <p>
     * <b>SQL:</b> {@code SELECT ... ORDER BY}; percorre o {@link ResultSet} com {@code while (rs.next())}.
     */
    public List<Filme> listarTodos() {
        String sql = "SELECT " + COL_ID + ", " + COL_TITULO + ", " + COL_SITE + ", " + COL_SINOPSE
                + " FROM " + TABELA + " ORDER BY " + COL_ID;
        List<Filme> filmes = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                filmes.add(filmeDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar filmes: " + e.getMessage());
        }

        return filmes;
    }

    /**
     * Busca um único filme pela chave primária — {@code WHERE idFilme = ?}.
     */
    public Filme buscarPorId(int idFilme) {
        String sql = "SELECT " + COL_ID + ", " + COL_TITULO + ", " + COL_SITE + ", " + COL_SINOPSE
                + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFilme);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return filmeDoResultSet(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar filme: " + e.getMessage());
        }

        return null;
    }

    /**
     * Atualiza título, site e sinopse do registro cujo {@code idFilme} coincide.
     * <p>
     * <b>SQL:</b> {@code UPDATE ... SET ... WHERE idFilme 4= ?}
     *
     * @return {@code true} se pelo menos uma linha foi modificada
     */
    public boolean atualizar(Filme filme) {
        String sql = "UPDATE " + TABELA + " SET " + COL_TITULO + " = ?, " + COL_SITE + " = ?, " + COL_SINOPSE + " = ? WHERE "
                + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, filme.getTitulo());
            stmt.setString(2, filme.getSiteOficial());
            stmt.setString(3, filme.getSinopse());
            stmt.setInt(4, filme.getIdFilme());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar filme: " + e.getMessage());
            return false;
        }
    }

    /**
     * Remove o registro com o {@code idFilme} informado.
     * <p>
     * <b>SQL:</b> {@code DELETE FROM ... WHERE idFilme = ?}
     */
    public boolean excluir(int idFilme) {
        String sql = "DELETE FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFilme);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao excluir filme: " + e.getMessage());
            return false;
        }
    }
}
