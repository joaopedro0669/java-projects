package poov.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import poov.dao.exception.AcessoBancoException;

public class ConexaoFactory {
    private static final String URL = "jdbc:postgresql://localhost:5432/poov";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "12345";

    private ConexaoFactory(){
    }

    public static Connection getConexao() {
        try{
            return DriverManager.getConnection(URL, USUARIO, SENHA);
        }
        catch (SQLException ex){
            throw new AcessoBancoException("Falha ao conectar no banco.", ex);
        }
    }
}
