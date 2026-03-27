package br.com.cinema.dao;


import br.com.cinema.model.Cidade;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;


public class CidadeDAO {

    private static final String TABELA = "`cidade`";
    private static final String COL_ID = "`cidadeID`";
    private static final String COL_NOMECID = "`nomeCidade`";
    private static final String COL_ESTADO = "`estado`";


    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static Cidade cidadeDoResultSet(ResultSet rs) throws SQLException {
        Cidade cidade = new Cidade();
        cidade.setCidadeID(rs.getInt(1));
        cidade.setNomeCidade(rs.getString(2));
        cidade.setEstado(rs.getString(3));
        return cidade;
    }

    public ResultadoInsercao inserir(Cidade cidade) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_NOMECID + ", " + COL_ESTADO + ") VALUES (?, ?)";

       try (Connection conn = Conexao.obterConexao();
       PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"cidadeID"})) {

           stmt.setString(1, cidade.getNomeCidade());
           stmt.setString(2, cidade.getEstado() );

           int linhas = stmt.executeUpdate();
           if (linhas == 0) {
               return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
           }

           Integer id = extrairIdGerado(stmt, conn);
           if (id != null) {
               return new ResultadoInsercao(id, null);
           }

           return new ResultadoInsercao(null,
                   "O insert foi executado, mais o JDBC não retornou o ID. Verifique se idFilme está AUTO_INCREMENT.");

       } catch (SQLException e) {
           System.out.println("Erro ao inserir cidade: " + e.getMessage());
           if (cidadeIDSemAutoIncrementOuSemPadrao(e)) {
               return inserirComProximoIdManual(cidade);
           }
           return new ResultadoInsercao(null, e.getMessage());
       }
    }

    private ResultadoInsercao inserirComProximoIdManual(Cidade cidade) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_NOMECID + ", " + COL_ESTADO + ") VALUES (?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setString(2, cidade.getNomeCidade());
                stmt.setString(3, cidade.getEstado());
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

    private static boolean cidadeIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Cidade> listarTodas() {
        String sql = "SELECT " + COL_ID + ", " + COL_NOMECID + ", " + COL_ESTADO + " FROM " + TABELA;
        List<Cidade> cidades = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                cidades.add(cidadeDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return cidades;
    }

    public Cidade buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_NOMECID + ", " + COL_ESTADO + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return cidadeDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(Cidade cidade) {
        String sql = "UPDATE " + TABELA + " SET " + COL_NOMECID + " = ?, " + COL_ESTADO + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cidade.getNomeCidade());
            stmt.setString(2, cidade.getEstado());
            stmt.setInt(3, cidade.getCidadeID());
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


