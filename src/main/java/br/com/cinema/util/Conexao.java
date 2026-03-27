package br.com.cinema.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    // Adicionei o parâmetro allowPublicKeyRetrieval=true após o useSSL=false
    private static final String URL = "jdbc:mysql://localhost:3306/cinema?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String usuario = "root";
    private static final String senha = "ouq0b03$"; // Verifique se esta senha está correta no seu MySQL Workbench

    public static Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(URL, usuario, senha);
    }
}