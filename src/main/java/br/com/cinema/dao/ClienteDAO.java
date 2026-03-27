package br.com.cinema.dao;

import br.com.cinema.model.Cliente;
import br.com.cinema.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class ClienteDAO {

    private static final String TABELA = "`cliente`";
    private static final String COL_ID = "`clienteID`";
    private static final String COL_FK_USUARIO = "`fkUsuarioID`";
    private static final String COL_FK_CIDADE = "`fkCidadeID`";
    private static final String COL_ENDERECO = "`endereco`";
    private static final String COL_DATA_NASC = "`dataNascimento`";
    private static final String COL_CPF = "`cpf`";
    private static final String COL_CEP = "`cep`";
    private static final String COL_BAIRRO = "`bairro`";
    private static final String COL_RG = "`rg`";
    private static final String COL_SEXO = "`sexo`";

    public record ResultadoInsercao(Integer idGerado, String mensagemErro) {
        public boolean ok() {
            return idGerado != null;
        }
    }

    private static Cliente clienteDoResultSet(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setClienteID(rs.getInt(1));
        cliente.setFkUsuarioID(rs.getInt(2));
        cliente.setFkCidadeID(rs.getInt(3));
        cliente.setEndereco(rs.getString(4));
        cliente.setDataNascimento(rs.getObject(5, LocalDateTime.class));
        cliente.setCpf(rs.getString(6));
        cliente.setCep(rs.getString(7));
        cliente.setBairro(rs.getString(8));
        cliente.setRg(rs.getString(9));
        cliente.setSexo(rs.getString(10));
        return cliente;
    }

    public ResultadoInsercao inserir(Cliente cliente) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_FK_USUARIO + ", " + COL_FK_CIDADE + ", " + COL_ENDERECO + ", " + COL_DATA_NASC + ", " + COL_CPF + ", " + COL_CEP + ", " + COL_BAIRRO + ", " + COL_RG + ", " + COL_SEXO + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"clienteID"})) {

            stmt.setInt(1, cliente.getFkUsuarioID());
            stmt.setInt(2, cliente.getFkCidadeID());
            stmt.setString(3, cliente.getEndereco());
            stmt.setObject(4, cliente.getDataNascimento());
            stmt.setString(5, cliente.getCpf());
            stmt.setString(6, cliente.getCep());
            stmt.setString(7, cliente.getBairro());
            stmt.setString(8, cliente.getRg());
            stmt.setString(9, cliente.getSexo());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                return new ResultadoInsercao(null, "Nenhuma linha foi inserida.");
            }

            Integer id = extrairIdGerado(stmt, conn);
            if (id != null) {
                return new ResultadoInsercao(id, null);
            }

            return new ResultadoInsercao(null,
                    "O insert foi executado, mais o JDBC não retornou o ID. Verifique se clienteID está AUTO_INCREMENT.");

        } catch (SQLException e) {
            System.out.println("Erro ao inserir cliente: " + e.getMessage());
            if (clienteIDSemAutoIncrementOuSemPadrao(e)) {
                return inserirComProximoIdManual(cliente);
            }
            return new ResultadoInsercao(null, e.getMessage());
        }
    }

    private ResultadoInsercao inserirComProximoIdManual(Cliente cliente) {
        String sql = "INSERT INTO " + TABELA + " (" + COL_ID + ", " + COL_FK_USUARIO + ", " + COL_FK_CIDADE + ", " + COL_ENDERECO + ", " + COL_DATA_NASC + ", " + COL_CPF + ", " + COL_CEP + ", " + COL_BAIRRO + ", " + COL_RG + ", " + COL_SEXO + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.obterConexao()) {
            int proximoId;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + COL_ID + "), 0) + 1 FROM " + TABELA)) {
                rs.next();
                proximoId = rs.getInt(1);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, proximoId);
                stmt.setInt(2, cliente.getFkUsuarioID());
                stmt.setInt(3, cliente.getFkCidadeID());
                stmt.setString(4, cliente.getEndereco());
                stmt.setObject(5, cliente.getDataNascimento());
                stmt.setString(6, cliente.getCpf());
                stmt.setString(7, cliente.getCep());
                stmt.setString(8, cliente.getBairro());
                stmt.setString(9, cliente.getRg());
                stmt.setString(10, cliente.getSexo());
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

    private static boolean clienteIDSemAutoIncrementOuSemPadrao(SQLException e) {
        return e.getErrorCode() == 1364 || (e.getMessage() != null && e.getMessage().contains("doesn't have a default value"));
    }

    // --- MÉTODOS DE CONSULTA (CRUD) ---

    public List<Cliente> listarTodos() {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_USUARIO + ", " + COL_FK_CIDADE + ", " + COL_ENDERECO + ", " + COL_DATA_NASC + ", " + COL_CPF + ", " + COL_CEP + ", " + COL_BAIRRO + ", " + COL_RG + ", " + COL_SEXO + " FROM " + TABELA;
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(clienteDoResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return clientes;
    }

    public Cliente buscarPorId(int id) {
        String sql = "SELECT " + COL_ID + ", " + COL_FK_USUARIO + ", " + COL_FK_CIDADE + ", " + COL_ENDERECO + ", " + COL_DATA_NASC + ", " + COL_CPF + ", " + COL_CEP + ", " + COL_BAIRRO + ", " + COL_RG + ", " + COL_SEXO + " FROM " + TABELA + " WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return clienteDoResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(Cliente cliente) {
        String sql = "UPDATE " + TABELA + " SET " + COL_FK_USUARIO + " = ?, " + COL_FK_CIDADE + " = ?, " + COL_ENDERECO + " = ?, " + COL_DATA_NASC + " = ?, " + COL_CPF + " = ?, " + COL_CEP + " = ?, " + COL_BAIRRO + " = ?, " + COL_RG + " = ?, " + COL_SEXO + " = ? WHERE " + COL_ID + " = ?";

        try (Connection conn = Conexao.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cliente.getFkUsuarioID());
            stmt.setInt(2, cliente.getFkCidadeID());
            stmt.setString(3, cliente.getEndereco());
            stmt.setObject(4, cliente.getDataNascimento());
            stmt.setString(5, cliente.getCpf());
            stmt.setString(6, cliente.getCep());
            stmt.setString(7, cliente.getBairro());
            stmt.setString(8, cliente.getRg());
            stmt.setString(9, cliente.getSexo());
            stmt.setInt(10, cliente.getClienteID());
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
