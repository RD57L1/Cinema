package br.com.cinema.dao;

import br.com.cinema.model.Sala;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;

public class SalaDAO {

    private static final String TABELA = "`sala`";
    private static final String COL_ID = "`idSala`";
    private static final String COL_NOME = "`nomeSala`";
    private static final String COL_CAPACIDADE = "`capacidade`";

    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static Sala salaDoResultSet(ResultSet rs) throws SQLException {
        Sala sala = new Sala();
        sala.setIdSala(rs.getInt(1));
        sala.setNomeSala(rs.getString(2));
        sala.setCapacidade(rs.getInt(3));
        return sala;
    }

    public ResultadoInsercao inserir(Sala sala) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_NOME + ", " + COL_CAPACIDADE + ") VALUES (?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"idSala"})) {

            stmt.setString(1, sala.getNomeSala());
            stmt.setInt(2, sala.getCapacidade());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mais o JDBC não retornou o ID. Verifique se idSala está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir sala: " + e.getMessage());
            if (salaIDSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(sala);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    private ResultadoInsercao inserirComProximoIdManual(Sala sala) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_NOME + ", " + COL_CAPACIDADE + ") VALUES (?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setString(2, sala.getNomeSala());
                stmt.setInt(3, sala.getCapacidade());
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

    private static boolean salaIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Sala> listarTodas() {
        String sql = "SELECT " + COL_ID + ", " + COL_NOME + ", " + COL_CAPACIDADE + " FROM " + TABELA;
        List<Sala> salas = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                salas.add(salaDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return salas;
    }

    public Sala buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_NOME + ", " + COL_CAPACIDADE + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return salaDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(Sala sala) {
        String sql = "UPDATE " + TABELA + " SET " + COL_NOME + " = ?, " + COL_CAPACIDADE + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sala.getNomeSala());
            stmt.setInt(2, sala.getCapacidade());
            stmt.setInt(3, sala.getIdSala());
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
