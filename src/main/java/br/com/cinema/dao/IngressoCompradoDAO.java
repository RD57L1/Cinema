package br.com.cinema.dao;

import br.com.cinema.model.IngressoComprado;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class IngressoCompradoDAO {

    private static final String TABELA = "`ingressocomprado`";
    private static final String COL_FK_INGRESSO = "`fkIngressoID`";
    private static final String COL_FK_PRECO = "`fkPrecoIngressoID`";
    private static final String COL_QUANTIDADE = "`quantidade`";

    public record ResultadoInsercao(String mensagemErro) {
        public boolean ok() {
            return mensagemErro == null;
        }
    }

    private static IngressoComprado ingressoCompradoDoResultSet(ResultSet rs) throws SQLException {
        IngressoComprado ic = new IngressoComprado();
        ic.setFkIngressoID(rs.getInt(1));
        ic.setFkPrecoIngressoID(rs.getInt(2));
        ic.setQuantidade(rs.getInt(3));
        return ic;
    }

    public ResultadoInsercao inserir(IngressoComprado ingressoComprado) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_FK_INGRESSO + ", " + COL_FK_PRECO + ", " + COL_QUANTIDADE + ") VALUES (?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ingressoComprado.getFkIngressoID());
            stmt.setInt(2, ingressoComprado.getFkPrecoIngressoID());
            stmt.setInt(3, ingressoComprado.getQuantidade());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao("Nenhuma linha foi inserida.");
            }

            return new ResultadoInsercao(null);

        } catch (SQLException e) {
            System.out.println("Erro ao inserir ingresso comprado: " + e.getMessage());
            return new ResultadoInsercao(e.getMessage());
        }
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<IngressoComprado> listarTodos() {
        String sql = "SELECT " + COL_FK_INGRESSO + ", " + COL_FK_PRECO + ", " + COL_QUANTIDADE + " FROM " + TABELA;
        List<IngressoComprado> ingressos = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ingressos.add(ingressoCompradoDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return ingressos;
    }

    public List<IngressoComprado> buscarPorIngresso(int idIngresso) {
        String sql = "SELECT " + COL_FK_INGRESSO + ", " + COL_FK_PRECO + ", " + COL_QUANTIDADE + " FROM " + TABELA + " WHERE " + COL_FK_INGRESSO + " = ?";
        List<IngressoComprado> ingressos = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idIngresso);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ingressos.add(ingressoCompradoDoResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar por ingresso: " + e.getMessage());
        }
        return ingressos;
    }

    public IngressoComprado buscarPorIngressoEPreco(int idIngresso, int idPreco) {
        String sql = "SELECT " + COL_FK_INGRESSO + ", " + COL_FK_PRECO + ", " + COL_QUANTIDADE + " FROM " + TABELA + " WHERE " + COL_FK_INGRESSO + " = ? AND " + COL_FK_PRECO + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idIngresso);
            stmt.setInt(2, idPreco);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return ingressoCompradoDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(IngressoComprado ingressoComprado) {
        String sql = "UPDATE " + TABELA + " SET " + COL_QUANTIDADE + " = ? WHERE " + COL_FK_INGRESSO + " = ? AND " + COL_FK_PRECO + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ingressoComprado.getQuantidade());
            stmt.setInt(2, ingressoComprado.getFkIngressoID());
            stmt.setInt(3, ingressoComprado.getFkPrecoIngressoID());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean excluir(int idIngresso, int idPreco) {
        String sql = "DELETE FROM " + TABELA + " WHERE " + COL_FK_INGRESSO + " = ? AND " + COL_FK_PRECO + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idIngresso);
            stmt.setInt(2, idPreco);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao excluir: " + e.getMessage());
            return false;
        }
    }
}
