import dataBase.Conexion;
import java.sql.Connection;

public class Main {

    public static void main(String[] args) {
        Conexion conexion = new Conexion();
        Connection con = conexion.getConexion();

        if (con != null) {
            System.out.println("Conexión establecida correctamente");
            menu menuPrincipal = new menu(con);
            menuPrincipal.iniciar();
        } else {
            System.out.println("No se pudo establecer la conexión");
        }
    }
}
