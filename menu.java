import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class menu {
    private final Connection conexion;
    private final Scanner scanner;

    public menu(Connection conexion) {
        this.conexion = conexion;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        int opcion;

        do {
            System.out.println("\n==============================");
            System.out.println("       MENÚ DE ACCESO");
            System.out.println("==============================");
            System.out.println("1. Registrarse");
            System.out.println("2. Iniciar sesión");
            System.out.println("3. Salir");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> registrarUsuario();
                case 2 -> iniciarSesion();
                case 3 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opción inválida.");
            }
        } while (opcion != 3);
    }

    private void registrarUsuario() {
        System.out.println("\n--- REGISTRARSE ---");
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Correo: ");
        String correo = scanner.nextLine();
        System.out.print("Usuario: ");
        String usuario = scanner.nextLine();
        System.out.print("Contrasena: ");
        String contrasena = scanner.nextLine();

        System.out.println("Seleccione el rol:");
        System.out.println("1. Administrador");
        System.out.println("2. Editor");
        System.out.println("3. Lector");
        System.out.print("Opción: ");
        int opcionRol = leerEntero();

        String codigoRol = obtenerCodigoRol(opcionRol);
        String descripcionRol = obtenerDescripcionRol(opcionRol);

        if (codigoRol == null) {
            System.out.println("Rol inválido.");
            return;
        }

        try {
            String sqlTipoUsuario = "INSERT IGNORE INTO tipo_usuario(id_tipoUsuario, descripcion) VALUES(?, ?)";
            try (PreparedStatement psTipo = conexion.prepareStatement(sqlTipoUsuario)) {
                psTipo.setString(1, codigoRol);
                psTipo.setString(2, descripcionRol);
                psTipo.executeUpdate();
            }

            String sqlUsuario = "INSERT INTO USUARIOS(nombre, correo, usuario, contraseña, id_tipoUsuarios) VALUES(?, ?, ?, ?, ?)";
            try (PreparedStatement psUsuario = conexion.prepareStatement(sqlUsuario)) {
                psUsuario.setString(1, nombre);
                psUsuario.setString(2, correo);
                psUsuario.setString(3, usuario);
                psUsuario.setString(4, contrasena);
                psUsuario.setString(5, codigoRol);
                psUsuario.executeUpdate();
            }

            System.out.println("Usuario registrado correctamente.");
            System.out.println("Rol asignado: " + descripcionRol);
        } catch (SQLException e) {
            System.out.println("Error al registrar el usuario: " + e.getMessage());
        }
    }

    private void iniciarSesion() {
        System.out.println("\n--- INICIAR SESIÓN ---");
        System.out.print("Usuario: ");
        String usuario = scanner.nextLine();
        System.out.print("Contrasena: ");
        String contrasena = scanner.nextLine();

        String sql = "SELECT u.nombre, u.usuario, t.descripcion AS rol " +
                     "FROM USUARIOS u " +
                     "INNER JOIN tipo_usuario t ON u.id_tipoUsuarios = t.id_tipoUsuario " +
                     "WHERE u.usuario = ? AND u.contraseña = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String nombre = rs.getString("nombre");
                    String rol = rs.getString("rol");
                    System.out.println("\nBienvenido, " + nombre + ".");
                    System.out.println("Tu rol es: " + rol);
                    mostrarPermisos(rol);
                } else {
                    System.out.println("Usuario o contraseña incorrectos.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al iniciar sesión: " + e.getMessage());
        }
    }

    private void mostrarPermisos(String rol) {
        switch (rol.toLowerCase()) {
            case "administrador" ->
                System.out.println("Permisos: insertar, actualizar, eliminar y consultar.");
            case "editor" ->
                System.out.println("Permisos: insertar y consultar.");
            case "lector" ->
                System.out.println("Permisos: solo consultar.");
            default ->
                System.out.println("No se reconocieron permisos para este rol.");
        }
    }

    private int leerEntero() {
        while (true) {
            String entrada = scanner.nextLine().trim();
            if (entrada.matches("\\d+")) {
                return Integer.parseInt(entrada);
            }
            System.out.print("Ingrese un número válido: ");
        }
    }

    private String obtenerCodigoRol(int opcion) {
        return switch (opcion) {
            case 1 -> "ADM";
            case 2 -> "EDI";
            case 3 -> "LEC";
            default -> null;
        };
    }

    private String obtenerDescripcionRol(int opcion) {
        return switch (opcion) {
            case 1 -> "Administrador";
            case 2 -> "Editor";
            case 3 -> "Lector";
            default -> "Sin rol";
        };
    }
}
