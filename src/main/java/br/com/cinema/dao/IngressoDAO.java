package br.com.cinema.dao;

import br.com.cinema.model.Ingresso;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class IngressoDAO {

    private static final String TABELA = "`ingresso`";
    private static final String COL_ID = "`ingressoID`";
    private static final String COL_FK_CLIENTE = "`fkClienteID`";
    private static final String COL_FK_PROGRAMACAO = "`fkIdProgramacao`";
    private static final String COL_FK_DATA_HORA = "`fkDataHoraSessao`";
    private static final String COL_NUMERO_PROTOCOLO = "`numeroProtocolo`";
    private static final String COL_STATUS = "`statusIngresso`";

    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static Ingresso ingressoDoResultSet(ResultSet rs) throws SQLException {
        Ingresso ingresso = new Ingresso();
        ingresso.setIngressoID(rs.getInt(1));
        ingresso.setFkClienteID(rs.getInt(2));
        ingresso.setFkIdProgramacao(rs.getInt(3));
        ingresso.setFkDataHoraSessao(rs.getObject(4, LocalDateTime.class));
        ingresso.setNumeroProtocolo(rs.getInt(5));
        ingresso.setStatusIngresso(rs.getString(6));
        return ingresso;
    }

    public ResultadoInsercao inserir(Ingresso ingresso) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_FK_CLIENTE + ", " + COL_FK_PROGRAMACAO + ", " + COL_FK_DATA_HORA + ", " + COL_NUMERO_PROTOCOLO + ", " + COL_STATUS + ") VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"ingressoID"})) {

            stmt.setInt(1, ingresso.getFkClienteID());
            stmt.setInt(2, ingresso.getFkIdProgramacao());
            stmt.setObject(3, ingresso.getFkDataHoraSessao());
            stmt.setInt(4, ingresso.getNumeroProtocolo());
            stmt.setString(5, ingresso.getStatusIngresso());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mais o JDBC não retornou o ID. Verifique se ingressoID está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir ingresso: " + e.getMessage());
            if (ingressoIDSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(ingresso);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    private ResultadoInsercao inserirComProximoIdManual(Ingresso ingresso) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_FK_CLIENTE + ", " + COL_FK_PROGRAMACAO + ", " + COL_FK_DATA_HORA + ", " + COL_NUMERO_PROTOCOLO + ", " + COL_STATUS + ") VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setInt(2, ingresso.getFkClienteID());
                stmt.setInt(3, ingresso.getFkIdProgramacao());
                stmt.setObject(4, ingresso.getFkDataHoraSessao());
                stmt.setInt(5, ingresso.getNumeroProtocolo());
                stmt.setString(6, ingresso.getStatusIngresso());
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

    private static boolean ingressoIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Ingresso> listarTodos() {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_CLIENTE + ", " + COL_FK_PROGRAMACAO + ", " + COL_FK_DATA_HORA + ", " + COL_NUMERO_PROTOCOLO + ", " + COL_STATUS + " FROM " + TABELA;
        List<Ingresso> ingressos = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ingressos.add(ingressoDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return ingressos;
    }

    public Ingresso buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_CLIENTE + ", " + COL_FK_PROGRAMACAO + ", " + COL_FK_DATA_HORA + ", " + COL_NUMERO_PROTOCOLO + ", " + COL_STATUS + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return ingressoDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public List<Ingresso> buscarPorCliente(int idCliente) {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_CLIENTE + ", " + COL_FK_PROGRAMACAO + ", " + COL_FK_DATA_HORA + ", " + COL_NUMERO_PROTOCOLO + ", " + COL_STATUS + " FROM " + TABELA + " WHERE " + COL_FK_CLIENTE + " = ?";
        List<Ingresso> ingressos = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ingressos.add(ingressoDoResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por cliente: " + e.getMessage());
        }
        return ingressos;
    }

    public List<Ingresso> buscarPorProtocolo(int numeroProtocolo) {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_CLIENTE + ", " + COL_FK_PROGRAMACAO + ", " + COL_FK_DATA_HORA + ", " + COL_NUMERO_PROTOCOLO + ", " + COL_STATUS + " FROM " + TABELA + " WHERE " + COL_NUMERO_PROTOCOLO + " = ?";
        List<Ingresso> ingressos = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, numeroProtocolo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ingressos.add(ingressoDoResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por protocolo: " + e.getMessage());
        }
        return ingressos;
    }

    public boolean atualizar(Ingresso ingresso) {
        String sql = "UPDATE " + TABELA + " SET " + COL_FK_CLIENTE + " = ?, " + COL_FK_PROGRAMACAO + " = ?, " + COL_FK_DATA_HORA + " = ?, " + COL_NUMERO_PROTOCOLO + " = ?, " + COL_STATUS + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ingresso.getFkClienteID());
            stmt.setInt(2, ingresso.getFkIdProgramacao());
            stmt.setObject(3, ingresso.getFkDataHoraSessao());
            stmt.setInt(4, ingresso.getNumeroProtocolo());
            stmt.setString(5, ingresso.getStatusIngresso());
            stmt.setInt(6, ingresso.getIngressoID());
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
