package br.com.cinema.dao;

import br.com.cinema.model.PrecoIngresso;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;

public class PrecoIngressoDAO {

    private static final String TABELA = "`precoingresso`";
    private static final String COL_ID = "`precoIngressoID`";
    private static final String COL_TIPO = "`tipoIngresso`";
    private static final String COL_PRECO = "`precoIngresso`";

    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static PrecoIngresso precoIngressoDoResultSet(ResultSet rs) throws SQLException {
        PrecoIngresso preco = new PrecoIngresso();
        preco.setPrecoIngressoID(rs.getInt(1));
        preco.setTipoIngresso(rs.getString(2));
        preco.setPrecoIngresso(rs.getDouble(3));
        return preco;
    }

    public ResultadoInsercao inserir(PrecoIngresso preco) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_TIPO + ", " + COL_PRECO + ") VALUES (?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"precoIngressoID"})) {

            stmt.setString(1, preco.getTipoIngresso());
            stmt.setDouble(2, preco.getPrecoIngresso());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mais o JDBC não retornou o ID. Verifique se precoIngressoID está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir preço: " + e.getMessage());
            if (precoIDSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(preco);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    private ResultadoInsercao inserirComProximoIdManual(PrecoIngresso preco) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_TIPO + ", " + COL_PRECO + ") VALUES (?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setString(2, preco.getTipoIngresso());
                stmt.setDouble(3, preco.getPrecoIngresso());
                if (stmt.executeUpdate() > 0) {
                    return new ResultadoInsercao(proximoId, null);
                }
            }
        } catch (SQLException e) {
            return new ResultadoInsercao(null, "Erro no fallback manual: " + e.getMessage());
        }
        return new ResultadoInsercao(null, "Falha na inserção manual.");
    }

    private static Integer extrairIdGerado(PreparedStatement stmt, Connection conn) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) return keys.getInt(1);
        }
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT LAST_INSERT_ID()")) {
            if (rs.next()) {
                int id = rs.getInt(1);
                if (id > 0) return id;
            }
        }
        return null;
    }

    private static boolean precoIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<PrecoIngresso> listarTodos() {
        String sql = "SELECT " + COL_ID + ", " + COL_TIPO + ", " + COL_PRECO + " FROM " + TABELA;
        List<PrecoIngresso> precos = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                precos.add(precoIngressoDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return precos;
    }

    public PrecoIngresso buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_TIPO + ", " + COL_PRECO + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return precoIngressoDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public PrecoIngresso buscarPorTipo(String tipo) {
        String sql = "SELECT " + COL_ID + ", " + COL_TIPO + ", " + COL_PRECO + " FROM " + TABELA + " WHERE " + COL_TIPO + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tipo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return precoIngressoDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por tipo: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(PrecoIngresso preco) {
        String sql = "UPDATE " + TABELA + " SET " + COL_TIPO + " = ?, " + COL_PRECO + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, preco.getTipoIngresso());
            stmt.setDouble(2, preco.getPrecoIngresso());
            stmt.setInt(3, preco.getPrecoIngressoID());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao excluir: " + e.getMessage());
            return false;
        }
    }
}
