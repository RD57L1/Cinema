package br.com.cinema.dao;

import br.com.cinema.model.Sessao;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class SessaoDAO {

    private static final String TABELA = "`sessao`";
    private static final String COL_FK_PROGRAMACAO = "`fkIdProgramacao`";
    private static final String COL_DATA_HORA = "`dataHora`";
    private static final String COL_INGRESSOS_VENDIDOS = "`ingressosVendidos`";

    public record ResultadoInsercao(String mensagemErro) {
        public boolean ok() {
            return mensagemErro == null;
        }
    }

    private static Sessao sessaoDoResultSet(ResultSet rs) throws SQLException {
        Sessao sessao = new Sessao();
        sessao.setFkIdProgramacao(rs.getInt(1));
        sessao.setDataHora(rs.getObject(2, LocalDateTime.class));
        sessao.setIngressosVendidos(rs.getInt(3));
        return sessao;
    }

    public ResultadoInsercao inserir(Sessao sessao) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_FK_PROGRAMACAO + ", " + COL_DATA_HORA + ", " + COL_INGRESSOS_VENDIDOS + ") VALUES (?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sessao.getFkIdProgramacao());
            stmt.setObject(2, sessao.getDataHora());
            stmt.setInt(3, sessao.getIngressosVendidos() != null ? sessao.getIngressosVendidos() : 0);

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao("Nenhuma linha foi inserida.");
            }

            return new ResultadoInsercao(null);

        } catch (SQLException e) {
            System.out.println("Erro ao inserir sessão: " + e.getMessage());
            return new ResultadoInsercao(e.getMessage());
        }
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Sessao> listarTodas() {
        String sql = "SELECT " + COL_FK_PROGRAMACAO + ", " + COL_DATA_HORA + ", " + COL_INGRESSOS_VENDIDOS + " FROM " + TABELA;
        List<Sessao> sessoes = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                sessoes.add(sessaoDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return sessoes;
    }

    public Sessao buscarPorIdProgramacao(int idProgramacao, LocalDateTime dataHora) {
        String sql = "SELECT " + COL_FK_PROGRAMACAO + ", " + COL_DATA_HORA + ", " + COL_INGRESSOS_VENDIDOS + " FROM " + TABELA + " WHERE " + COL_FK_PROGRAMACAO + " = ? AND " + COL_DATA_HORA + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProgramacao);
            stmt.setObject(2, dataHora);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return sessaoDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public List<Sessao> buscarPorProgramacao(int idProgramacao) {
        String sql = "SELECT " + COL_FK_PROGRAMACAO + ", " + COL_DATA_HORA + ", " + COL_INGRESSOS_VENDIDOS + " FROM " + TABELA + " WHERE " + COL_FK_PROGRAMACAO + " = ? ORDER BY " + COL_DATA_HORA;
        List<Sessao> sessoes = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProgramacao);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sessoes.add(sessaoDoResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por programação: " + e.getMessage());
        }
        return sessoes;
    }

    public boolean atualizar(Sessao sessao) {
        String sql = "UPDATE " + TABELA + " SET " + COL_INGRESSOS_VENDIDOS + " = ? WHERE " + COL_FK_PROGRAMACAO + " = ? AND " + COL_DATA_HORA + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessao.getIngressosVendidos() != null ? sessao.getIngressosVendidos() : 0);
            stmt.setInt(2, sessao.getFkIdProgramacao());
            stmt.setObject(3, sessao.getDataHora());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int idProgramacao, LocalDateTime dataHora) {
        String sql = "DELETE FROM " + TABELA + " WHERE " + COL_FK_PROGRAMACAO + " = ? AND " + COL_DATA_HORA + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProgramacao);
            stmt.setObject(2, dataHora);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao excluir: " + e.getMessage());
            return false;
        }
    }
}
