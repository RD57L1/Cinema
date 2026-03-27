package br.com.cinema.dao;

import br.com.cinema.model.Programacao;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class ProgramacaoDAO {

    private static final String TABELA = "`programacao`";
    private static final String COL_ID = "`idProgramacao`";
    private static final String COL_FK_FILME = "`fkIdFilme`";
    private static final String COL_FK_SALA = "`fkIdSala`";
    private static final String COL_DATA_INICIAL = "`periodoExibicaoInicial`";
    private static final String COL_DATA_FINAL = "`periodoExibicaoFinal`";

    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static Programacao programacaoDoResultSet(ResultSet rs) throws SQLException {
        Programacao prog = new Programacao();
        prog.setIdProgramacao(rs.getInt(1));
        prog.setFkIdFilme(rs.getInt(2));
        prog.setFkIdSala(rs.getInt(3));
        prog.setPeriodoExibicaoInicial(rs.getObject(4, LocalDate.class));
        prog.setPeriodoExibicaoFinal(rs.getObject(5, LocalDate.class));
        return prog;
    }

    public ResultadoInsercao inserir(Programacao programacao) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_FK_FILME + ", " + COL_FK_SALA + ", " + COL_DATA_INICIAL + ", " + COL_DATA_FINAL + ") VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"idProgramacao"})) {

            stmt.setInt(1, programacao.getFkIdFilme());
            stmt.setInt(2, programacao.getFkIdSala());
            stmt.setObject(3, programacao.getPeriodoExibicaoInicial());
            stmt.setObject(4, programacao.getPeriodoExibicaoFinal());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mais o JDBC não retornou o ID. Verifique se idProgramacao está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir programação: " + e.getMessage());
            if (programacaoIDSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(programacao);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    private ResultadoInsercao inserirComProximoIdManual(Programacao programacao) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_FK_FILME + ", " + COL_FK_SALA + ", " + COL_DATA_INICIAL + ", " + COL_DATA_FINAL + ") VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setInt(2, programacao.getFkIdFilme());
                stmt.setInt(3, programacao.getFkIdSala());
                stmt.setObject(4, programacao.getPeriodoExibicaoInicial());
                stmt.setObject(5, programacao.getPeriodoExibicaoFinal());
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

    private static boolean programacaoIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Programacao> listarTodas() {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_FILME + ", " + COL_FK_SALA + ", " + COL_DATA_INICIAL + ", " + COL_DATA_FINAL + " FROM " + TABELA;
        List<Programacao> programacoes = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                programacoes.add(programacaoDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return programacoes;
    }

    public Programacao buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_FILME + ", " + COL_FK_SALA + ", " + COL_DATA_INICIAL + ", " + COL_DATA_FINAL + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return programacaoDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public List<Programacao> buscarPorFilme(int idFilme) {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_FILME + ", " + COL_FK_SALA + ", " + COL_DATA_INICIAL + ", " + COL_DATA_FINAL + " FROM " + TABELA + " WHERE " + COL_FK_FILME + " = ?";
        List<Programacao> programacoes = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idFilme);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    programacoes.add(programacaoDoResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por filme: " + e.getMessage());
        }
        return programacoes;
    }

    public boolean atualizar(Programacao programacao) {
        String sql = "UPDATE " + TABELA + " SET " + COL_FK_FILME + " = ?, " + COL_FK_SALA + " = ?, " + COL_DATA_INICIAL + " = ?, " + COL_DATA_FINAL + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, programacao.getFkIdFilme());
            stmt.setInt(2, programacao.getFkIdSala());
            stmt.setObject(3, programacao.getPeriodoExibicaoInicial());
            stmt.setObject(4, programacao.getPeriodoExibicaoFinal());
            stmt.setInt(5, programacao.getIdProgramacao());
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
