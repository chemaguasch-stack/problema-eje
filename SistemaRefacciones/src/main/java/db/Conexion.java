package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = "jdbc:postgresql://localhost:5432/bd_refacciones";
    private static final String USUARIO = "postgres";
    private static final String PASSWORD = "1234";

    public static Connection getConexion() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver"); // ← Agrega esta línea
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver PostgreSQL no encontrado", e);
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}