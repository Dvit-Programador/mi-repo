package dataBase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Conexion {
    
    public static final String URL = "jdbc:mysql://localhost:3306/crud_tabla";
    public static final String USER = "root";
    public static final String CLAVE = "root";
    
    public Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, CLAVE);
            System.out.println("La conexión fue exitosa");
        } catch (Exception e) {
            try {
                Connection conexionBase = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/", USER, CLAVE);
                try (Statement stmt = conexionBase.createStatement()) {
                    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS crud_tabla");
                }
                conexionBase.close();

                con = DriverManager.getConnection(URL, USER, CLAVE);
                if (con != null) {
                    System.out.println("La base de datos crud_tabla fue creada y la conexión fue exitosa");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        return con;
    }
}
