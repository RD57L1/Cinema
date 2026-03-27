package br.com.cinema.dao;

import br.com.cinema.model.Usuario;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;

public class UsuarioDAO {

    private static final String TABELA = "`usuario`";
    private static final String COL_ID = "`usuarioID`";
    private static final String COL_NOME = "`nomePessoa`";
    private static final String COL_TELEFONE = "`telefone`";
    private static final String COL_EMAIL = "`email`";
    private static final String COL_SENHA = "`senha`";
    private static final String COL_FUNCIONARIO = "`funcionario`";

    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static Usuario usuarioDoResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setUsuarioID(rs.getInt(1));
        usuario.setNomePessoa(rs.getString(2));
        usuario.setTelefone(rs.getString(3));
        usuario.setEmail(rs.getString(4));
        usuario.setSenha(rs.getString(5));
        usuario.setFuncionario(rs.getBoolean(6));
        return usuario;
    }

    public ResultadoInsercao inserir(Usuario usuario) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_NOME + ", " + COL_TELEFONE + ", " + COL_EMAIL + ", " + COL_SENHA + ", " + COL_FUNCIONARIO + ") VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"usuarioID"})) {

            stmt.setString(1, usuario.getNomePessoa());
            stmt.setString(2, usuario.getTelefone());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getSenha());
            stmt.setBoolean(5, usuario.getFuncionario() != null && usuario.getFuncionario());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mais o JDBC não retornou o ID. Verifique se usuarioID está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir usuário: " + e.getMessage());
            if (usuarioIDSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(usuario);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    private ResultadoInsercao inserirComProximoIdManual(Usuario usuario) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_NOME + ", " + COL_TELEFONE + ", " + COL_EMAIL + ", " + COL_SENHA + ", " + COL_FUNCIONARIO + ") VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setString(2, usuario.getNomePessoa());
                stmt.setString(3, usuario.getTelefone());
                stmt.setString(4, usuario.getEmail());
                stmt.setString(5, usuario.getSenha());
                stmt.setBoolean(6, usuario.getFuncionario() != null && usuario.getFuncionario());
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

    private static boolean usuarioIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Usuario> listarTodos() {
        String sql = "SELECT " + COL_ID + ", " + COL_NOME + ", " + COL_TELEFONE + ", " + COL_EMAIL + ", " + COL_SENHA + ", " + COL_FUNCIONARIO + " FROM " + TABELA;
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                usuarios.add(usuarioDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return usuarios;
    }

    public Usuario buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_NOME + ", " + COL_TELEFONE + ", " + COL_EMAIL + ", " + COL_SENHA + ", " + COL_FUNCIONARIO + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return usuarioDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT " + COL_ID + ", " + COL_NOME + ", " + COL_TELEFONE + ", " + COL_EMAIL + ", " + COL_SENHA + ", " + COL_FUNCIONARIO + " FROM " + TABELA + " WHERE " + COL_EMAIL + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return usuarioDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por email: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(Usuario usuario) {
        String sql = "UPDATE " + TABELA + " SET " + COL_NOME + " = ?, " + COL_TELEFONE + " = ?, " + COL_EMAIL + " = ?, " + COL_SENHA + " = ?, " + COL_FUNCIONARIO + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNomePessoa());
            stmt.setString(2, usuario.getTelefone());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getSenha());
            stmt.setBoolean(5, usuario.getFuncionario() != null && usuario.getFuncionario());
            stmt.setInt(6, usuario.getUsuarioID());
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